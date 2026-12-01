package org.example.miniwaf.proxy;

import io.netty.bootstrap.Bootstrap;
import io.netty.buffer.Unpooled;
import io.netty.channel.*;
import io.netty.channel.socket.SocketChannel;
import io.netty.channel.socket.nio.NioSocketChannel;
import io.netty.handler.codec.http.*;
import io.netty.handler.ssl.SslContext;
import io.netty.handler.ssl.SslContextBuilder;
import io.netty.util.CharsetUtil;
import org.example.miniwaf.service.impl.WafLogRecordService;
import org.example.miniwaf.service.impl.WafRuleService;
import org.example.miniwaf.service.impl.WafUserService;
import org.example.miniwaf.util.SpringContextUtil;
import org.example.miniwaf.waf.WafChecker;
import org.example.miniwaf.model.entity.WafLog;
import org.example.miniwaf.model.entity.WafRule;
import org.example.miniwaf.model.dto.ProxyConfig;
import org.example.miniwaf.util.LogAttrKeys;
import org.example.miniwaf.waf.WafIpChecker;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.net.ssl.SSLException;
import java.io.File;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.SocketAddress;
import java.util.*;


public class ReverseProxyHandler extends SimpleChannelInboundHandler<FullHttpRequest> {
    private static final Logger logger = LoggerFactory.getLogger(ReverseProxyHandler.class);
    private final ProxyConfig proxyConfig;
    private SslContext backendSslContext;
    private static final Set<String> IGNORE_EXTENSIONS = new HashSet<>(Arrays.asList(
            ".js", ".css", ".png", ".jpg", ".jpeg", ".gif", ".ico", ".svg", ".woff", ".woff2", ".ttf", ".eot", ".otf", ".map"
    ));

    /**
     * 判断是否静态资源（仅对路径部分判断，query 携带的 .js/.png 等不参与），
     * 防止 /a.php?x=.js 这类构造跳过全部规则检测；
     * 路径倒数第二段起不允许带扩展名，防止 /a.php/xx.js 路径信息型绕过。
     */
    private boolean isStaticResource(String uri) {
        if (uri == null || uri.isEmpty()) return false;
        String path = uri;
        int q = path.indexOf('?');
        if (q != -1) path = path.substring(0, q);
        int h = path.indexOf('#');
        if (h != -1) path = path.substring(0, h);

        int lastSlash = path.lastIndexOf('/');
        int lastDot = path.lastIndexOf('.');
        // 后缀必须位于最后一段路径的末尾
        if (lastDot <= lastSlash) return false;

        // 最后一段之前不允许出现扩展名（如 /upload/a.php/xx.js 不豁免）
        String prefix = path.substring(0, lastSlash + 1);
        for (String seg : prefix.split("/")) {
            if (seg.indexOf('.') != -1) return false;
        }

        String ext = path.substring(lastDot).toLowerCase(Locale.ROOT);
        return IGNORE_EXTENSIONS.contains(ext);
    }




    public ReverseProxyHandler(ProxyConfig proxyConfig) {
        this.proxyConfig = proxyConfig;

        if (proxyConfig.isHttps()) {
            try {
                // 加载管理员配置的后端信任证书
                File trustCertFile = new File(System.getProperty("user.dir"),proxyConfig.getBackendTrustCertPath());

                backendSslContext = SslContextBuilder.forClient()
                        .trustManager(trustCertFile)
                        .build();

//                System.out.println("Using backend trust certificate: " + proxyConfig.getBackendTrustCertPath());
            } catch (SSLException e) {
                throw new RuntimeException("Failed to create backend SSL context", e);
            }
        }
    }

    @Override
    protected void channelRead0(ChannelHandlerContext ctx, FullHttpRequest request) {

        FullHttpRequest copiedRequest = request.copy();// 用 copy 做 WAF 检测，防止读内容导致转发失败

        // 2. WAF 检测
        try{
            // 从 socket 地址结构取 IP/端口（支持 IPv6，防止按冒号切分把 IPv6 切成 "2001"）
            String sourceIp;
            String sourcePort;
            SocketAddress remote = ctx.channel().remoteAddress();
            if (remote instanceof InetSocketAddress) {
                InetSocketAddress isa = (InetSocketAddress) remote;
                InetAddress addr = isa.getAddress();
                sourceIp = addr != null ? normalizeIp(addr) : isa.getHostString();
                sourcePort = String.valueOf(isa.getPort());
            } else {
                String remoteAddress = String.valueOf(remote);
                if (remoteAddress.startsWith("/")) {
                    remoteAddress = remoteAddress.substring(1);
                }
                int colonIndex = remoteAddress.lastIndexOf(':');
                if (colonIndex != -1) {
                    sourceIp = remoteAddress.substring(0, colonIndex);
                    sourcePort = remoteAddress.substring(colonIndex + 1);
                } else {
                    sourceIp = remoteAddress;
                    sourcePort = null;
                }
            }

            WafIpChecker wafIpChecker=SpringContextUtil.getBean(WafIpChecker.class);
            //黑白名单防护
            if(wafIpChecker.isBlocked(sourceIp,proxyConfig.getSiteId())){
                sendBlockResponse(ctx,"您已被管理员拉黑请速速离开",403);
                return;
            }
            if(wafIpChecker.isWhitelisted(sourceIp,proxyConfig.getSiteId())){
                forwardRequest(ctx, request);
                return;
            }

            //cc攻击防护
            if(proxyConfig.isCcProtectEnable()){
                if(wafIpChecker.isCcAttack(proxyConfig.getSiteId(),sourceIp,proxyConfig.getCcThreshold(),proxyConfig.getCcWindow())){
                    sendBlockResponse(ctx,"请求过快请稍后再试",403);
                    return;
                }
            }



            // 判断是否跳过WAF
            String uri = request.uri();
            boolean skipWaf = isStaticResource(uri);



            boolean blocked = false;
            List<WafRule> triggered = new ArrayList<>();



            if (!skipWaf) {
                // 进行WAF检测
                int siteId=proxyConfig.getSiteId();
                List<WafRule> rules= SpringContextUtil.getBean(WafRuleService.class).getWafCheckRules(siteId);
                WafChecker wafChecker = new WafChecker();
                triggered = wafChecker.checkRequest(copiedRequest,rules);

                // 根据站点保护等级修改规则动作
                for (int i = 0; i < triggered.size(); i++) {
                    if(isRuleWithinProtectLevel(triggered.get(i).getDangerLevel(), proxyConfig.getProtectLevel())) {
                        triggered.get(i).setAction("log");
                    }
                }

                // 是否拦截
                blocked = triggered.stream()
                        .anyMatch(rule -> "block".equalsIgnoreCase(rule.getAction())) && proxyConfig.getProtectLevel()>0;

                // 记录日志
                if (!triggered.isEmpty()) {

                    // 1. 绑定日志上下文到客户端 Channel
                    //创建日志对象

                    WafLog wafLog = new WafLog(request, sourceIp ,sourcePort);
                    //命中规则记录：优先记录真正触发 block 的规则，避免被后续 log 规则覆盖
                    WafRule tagRule = null;
                    for (WafRule r : triggered) {
                        if ("block".equalsIgnoreCase(r.getAction())) { tagRule = r; break; }
                    }
                    if (tagRule == null) {
                        tagRule = triggered.get(triggered.size() - 1);
                    }
                    wafLog.setSiteId(proxyConfig.getSiteId());
                    wafLog.setAction(tagRule.getAction());
                    wafLog.setRuleId(tagRule.getRuleId());
                    wafLog.setAttackType(tagRule.getAttackType());
                    wafLog.setDangerLevel(tagRule.getDangerLevel());
                    wafLog.setLogTime(System.currentTimeMillis());
                    //传递日志记录
                    ctx.channel().attr(LogAttrKeys.WAF_LOG).set(wafLog);
                }

                if (blocked) {
                    WafLog log =ctx.channel().attr(LogAttrKeys.WAF_LOG).get();
                    log.setResponseBody("无响应，请求被拦截");
                    sendBlockResponse(ctx,"您存在攻击行为已被拦截",403);
                    // 写入日志 MySQL；日志链路失败不能影响拦截响应
                    try {
                        WafLogRecordService wafLogRecordService = SpringContextUtil.getBean(WafLogRecordService.class);
                        wafLogRecordService.recordLog(log);
                    } catch (Exception ex) {
                        logger.warn("攻击日志记录失败（不影响拦截）: {}", ex.toString());
                    }
                    return;
                }
            }
        }finally {
            copiedRequest.release();
        }
        // 修改请求头，设置正确的Host
        request.headers().set(HttpHeaderNames.HOST, proxyConfig.getTargetIp());

        // 转发请求
        forwardRequest(ctx, request);

    }

    /** 归一化 IP 文本：去掉 IPv6 scope（%eth0），IPv4-mapped IPv6 转回 IPv4 点分形式 */
    private static String normalizeIp(InetAddress addr) {
        String host = addr.getHostAddress();
        int scope = host.indexOf('%');
        if (scope != -1) {
            host = host.substring(0, scope);
        }
        String lower = host.toLowerCase(Locale.ROOT);
        if (lower.startsWith("::ffff:")) {
            host = host.substring(7);
        } else if (lower.startsWith("0:0:0:0:0:ffff:")) {
            host = host.substring(15);
        }
        return host;
    }

    private void forwardRequest(ChannelHandlerContext ctx, FullHttpRequest request) {
        FullHttpRequest toRelease = null;
        try {
            // 复制或保留引用，防止 writeAndFlush 或失败处理时重复释放
            final FullHttpRequest copiedRequest = request.retainedDuplicate();  // 或者 request.retain()
            toRelease = copiedRequest;

            Bootstrap bootstrap = new Bootstrap();
            bootstrap.group(ctx.channel().eventLoop())
                    .channel(NioSocketChannel.class)
                    .handler(new ChannelInitializer<SocketChannel>() {
                        @Override
                        protected void initChannel(SocketChannel ch) {
                            ChannelPipeline pipeline = ch.pipeline();

                            if (proxyConfig.isHttps() && backendSslContext != null) {
                                pipeline.addLast(backendSslContext.newHandler(ch.alloc(),
                                        proxyConfig.getTargetIp(), proxyConfig.getTargetPort()));
                            }

                            pipeline.addLast(new HttpClientCodec());
                            pipeline.addLast(new HttpObjectAggregator(10 * 1024 * 1024));
                            pipeline.addLast(new TargetServerHandler(ctx));
                        }
                    });

            bootstrap.connect(proxyConfig.getTargetIp(), proxyConfig.getTargetPort())
                    .addListener((ChannelFutureListener) future -> {
                        if (future.isSuccess()) {
                            future.channel().writeAndFlush(copiedRequest)
                                    .addListener(f -> {
                                        if (!f.isSuccess()) {
                                            copiedRequest.release();  // 确保失败时释放一次
                                        }
                                    });
                        } else {
                            copiedRequest.release();  // 连接失败时释放
                            sendErrorResponse(ctx, HttpResponseStatus.BAD_GATEWAY);
                        }
                    });

        } catch (Exception e) {
            // 只释放本次 retained 的副本；原 request 由 SimpleChannelInboundHandler 自动释放
            if (toRelease != null && toRelease.refCnt() > 0) {
                toRelease.release();
            }
            throw new RuntimeException(e);
        }
    }



    @Override
    public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) {
        logger.warn("代理通道异常: {}", cause.toString());
        ctx.close();
    }

    // 发送错误响应
    public static void sendErrorResponse(ChannelHandlerContext ctx, HttpResponseStatus status) {
        FullHttpResponse response = new DefaultFullHttpResponse(
                HttpVersion.HTTP_1_1,
                status,
                Unpooled.copiedBuffer("Proxy error: " + status + "\r\n", CharsetUtil.UTF_8));
        response.headers().set(HttpHeaderNames.CONTENT_TYPE, "text/plain; charset=UTF-8");
        ctx.writeAndFlush(response).addListener(ChannelFutureListener.CLOSE);
    }

    // 发送拦截响应
    private void sendBlockResponse(ChannelHandlerContext ctx, String message, int statusCode) {
        try {
            String responseBody = "<!DOCTYPE html>\n" +
                    "<html>\n" +
                    "<head>\n" +
                    "    <meta charset=\"UTF-8\">\n" +
                    "    <title>访问被拦截</title>\n" +
                    "    <style>\n" +
                    "        body { font-family: Arial, sans-serif; text-align: center; padding: 50px; }\n" +
                    "        .container { max-width: 600px; margin: 0 auto; }\n" +
                    "        .error-code { font-size: 72px; color: #e74c3c; margin-bottom: 20px; }\n" +
                    "        .error-message { font-size: 24px; color: #333; margin-bottom: 30px; }\n" +
                    "        .description { font-size: 16px; color: #666; }\n" +
                    "    </style>\n" +
                    "</head>\n" +
                    "<body>\n" +
                    "    <div class=\"container\">\n" +
                    "        <div class=\"error-code\">" + statusCode + "</div>\n" +
                    "        <div class=\"error-message\">" + message + "</div>\n" +
                    "        <div class=\"description\">您的请求被WAF安全防护系统拦截</div>\n" +
                    "    </div>\n" +
                    "</body>\n" +
                    "</html>";

            FullHttpResponse response = new DefaultFullHttpResponse(
                    HttpVersion.HTTP_1_1,
                    HttpResponseStatus.valueOf(statusCode),
                    Unpooled.copiedBuffer(responseBody, CharsetUtil.UTF_8)
            );

            response.headers().set(HttpHeaderNames.CONTENT_TYPE, "text/html; charset=UTF-8");
            response.headers().set(HttpHeaderNames.CONTENT_LENGTH, response.content().readableBytes());
            response.headers().set(HttpHeaderNames.CONNECTION, HttpHeaderValues.CLOSE);

            ctx.writeAndFlush(response).addListener(ChannelFutureListener.CLOSE);
        } catch (Exception e) {
            sendErrorResponse(ctx, HttpResponseStatus.INTERNAL_SERVER_ERROR);
            ctx.close();
        }
    }

    private boolean isRuleWithinProtectLevel(int ruleDangerLevel, int siteProtectLevel) {
        switch (siteProtectLevel) {
            //规则 1低 2中 3高 4严重
            case 3: return false; // 高：全部检测
            case 2: return ruleDangerLevel < 2; // 中：中、高、严重
            case 1: return ruleDangerLevel < 3; // 低：高、严重
            case 0: return true;                // 不检测
            default: return false;
        }
    }
}