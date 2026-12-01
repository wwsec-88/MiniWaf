package org.example.miniwaf.proxy;

import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelFutureListener;
import io.netty.channel.SimpleChannelInboundHandler;
import io.netty.handler.codec.http.FullHttpResponse;
import io.netty.handler.codec.http.HttpHeaderNames;
import io.netty.handler.codec.http.HttpResponseStatus;
import io.netty.util.CharsetUtil;
import org.example.miniwaf.model.entity.WafLog;
import org.example.miniwaf.service.impl.WafLogRecordService;
import org.example.miniwaf.util.LogAttrKeys;
import org.example.miniwaf.util.SmartDecoder;
import org.example.miniwaf.util.SpringContextUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class TargetServerHandler extends SimpleChannelInboundHandler<FullHttpResponse> {
    private static final Logger logger = LoggerFactory.getLogger(TargetServerHandler.class);
    private final ChannelHandlerContext clientCtx;

    public TargetServerHandler(ChannelHandlerContext clientCtx) {
        this.clientCtx = clientCtx;
    }

    @Override
    protected void channelRead0(ChannelHandlerContext ctx, FullHttpResponse response) {

        // 从 clientCtx 拿出之前设置的请求 ID
//        String requestId = clientCtx.channel().attr(LogAttrKeys.REQUEST_ID).get();
//        if (requestId == null) requestId = "UNKNOWN";
//
//        System.out.println("[" + requestId + "] Response: " + response.status());

        WafLog log = clientCtx.channel().attr(LogAttrKeys.WAF_LOG).get();
        if (log!=null){
            log.setResponseHeader(SmartDecoder.getRawHeaders(response.headers()));
            // 获取响应体内容（防止过长）
            String contentEncoding = response.headers().get(HttpHeaderNames.CONTENT_ENCODING);
            String body;
            if (contentEncoding != null && contentEncoding.equalsIgnoreCase("gzip")) {
                body = SmartDecoder.decompressGzip(response.content());
            } else {
                body = response.content().toString(CharsetUtil.UTF_8);
            }
            int maxLen = 1000;  // 最多记录 1000 字符
            if (body.length() > maxLen) {
                body = body.substring(0, maxLen) + "...(truncated)";
            }

            log.setResponseBody(body);
            log.setResponseStatus(response.status().code());

            // 写入日志 MySQL；日志链路（线程池满/DB 故障）失败不能影响响应转发
            try {
                WafLogRecordService wafLogRecordService = SpringContextUtil.getBean(WafLogRecordService.class);
                wafLogRecordService.recordLog(log);
            } catch (Exception ex) {
                logger.warn("攻击日志记录失败（不影响响应转发）: {}", ex.toString());
            }
        }


        // 将目标服务器的响应返回给客户端
        clientCtx.writeAndFlush(response.retain()).addListener(ChannelFutureListener.CLOSE);
    }

    @Override
    public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) {
        logger.warn("目标服务器响应异常: {}", cause.toString());
        ReverseProxyHandler.sendErrorResponse(clientCtx, HttpResponseStatus.BAD_GATEWAY);
        ctx.close();
    }

}