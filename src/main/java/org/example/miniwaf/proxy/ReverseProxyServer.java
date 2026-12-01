package org.example.miniwaf.proxy;

import io.netty.bootstrap.ServerBootstrap;
import io.netty.channel.*;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.nio.NioServerSocketChannel;
import io.netty.handler.codec.http.*;
import io.netty.handler.ssl.SslContext;
import io.netty.handler.ssl.SslContextBuilder;
import io.netty.handler.ssl.SslProvider;
import io.netty.handler.ssl.util.SelfSignedCertificate;
import org.example.miniwaf.config.StartConfig;
import org.example.miniwaf.model.dto.ProxyConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class ReverseProxyServer {
    private static final Logger logger = LoggerFactory.getLogger(ReverseProxyServer.class);
    private final ProxyConfig proxyConfig;
    private SslContext sslContext;
    private EventLoopGroup bossGroup;
    private EventLoopGroup workerGroup;
    private ChannelFuture channelFuture;
    private String backendCertPath;
    private String backendKeyPath;


    public ReverseProxyServer(ProxyConfig proxyConfig) {
        this.proxyConfig = proxyConfig;

        if (proxyConfig.isHttps()) {
            try {
                try (InputStream input = getClass().getClassLoader().getResourceAsStream("application.properties")) {
                    if (input != null) {
                        Properties prop = new Properties();
                        prop.load(input);
                        this.backendCertPath = prop.getProperty("waf.backend-cert-path");
                        this.backendKeyPath = prop.getProperty("waf.backend-key-path");
                    } else {
                        logger.warn("未找到 application.properties，HTTPS 站点将使用自签名证书");
                    }
                } catch (IOException ex) {
                    logger.warn("读取 application.properties 失败: {}", ex.toString());
                }
                if (backendCertPath != null && backendKeyPath != null
                        && !backendCertPath.trim().isEmpty() && !backendKeyPath.trim().isEmpty()) {
                    File certFile = new File(System.getProperty("user.dir"), backendCertPath);
                    File keyFile = new File(System.getProperty("user.dir"), backendKeyPath);
                    if (certFile.exists() && keyFile.exists()) {
                        sslContext = SslContextBuilder.forServer(certFile, keyFile).build();
                        logger.info("Using provided certificate");
                    } else {
                        // 配置了证书路径但文件缺失：明确报错，不再静默降级
                        throw new RuntimeException("证书或私钥文件不存在: cert=" + certFile.getPath() + ", key=" + keyFile.getPath());
                    }
                } else {
                    // 未配置证书路径：生成自签名证书
                    SelfSignedCertificate ssc = new SelfSignedCertificate();
                    sslContext = SslContextBuilder.forServer(ssc.certificate(), ssc.privateKey()).build();
                    logger.info("Using self-signed certificate");
                }
            } catch (RuntimeException e) {
                throw e;
            } catch (Exception e) {
                throw new RuntimeException("Failed to create SSL context", e);
            }
        }
    }

    public void startup() throws InterruptedException {
        bossGroup   = new NioEventLoopGroup(1);
        workerGroup = new NioEventLoopGroup();

        ServerBootstrap b = new ServerBootstrap();
        b.group(bossGroup, workerGroup)
                .channel(NioServerSocketChannel.class)
                .childHandler(new ChannelInitializer<Channel>() {
                    @Override
                    protected void initChannel(Channel ch) {
                        ChannelPipeline p = ch.pipeline();
                        if (proxyConfig.isHttps()) {
                            p.addLast(sslContext.newHandler(ch.alloc()));
                        }
                        p.addLast(new HttpServerCodec());
                        p.addLast(new HttpObjectAggregator(10 * 1024 * 1024));
                        p.addLast(new ReverseProxyHandler(proxyConfig));
                    }
                })
                .option(ChannelOption.SO_BACKLOG, 128)
                .childOption(ChannelOption.SO_KEEPALIVE, true);

        // 这里只做 bind().sync()，不再 sync closeFuture()
        channelFuture = b.bind(proxyConfig.getLocalPort()).sync();
        logger.info("Reverse proxy started on port " +
                proxyConfig.getLocalPort() +
                (proxyConfig.isHttps() ? " (HTTPS)" : " (HTTP)"));
    }

    // 用来关闭
    public void shutdown() throws InterruptedException {
        if (channelFuture != null) {
            channelFuture.channel().close().sync();
        }
        if (workerGroup != null) {
            workerGroup.shutdownGracefully().sync();
        }
        if (bossGroup != null) {
            bossGroup.shutdownGracefully().sync();
        }
        logger.info("Stopped proxy on port " + proxyConfig.getLocalPort());
    }

    public ChannelFuture getChannelFuture() {
        return channelFuture;
    }

}