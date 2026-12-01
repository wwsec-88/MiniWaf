package org.example.miniwaf.proxy;

import io.netty.channel.ChannelFuture;
import lombok.Data;
import org.example.miniwaf.model.dto.ProxyConfig;

@Data
public class ProxyServerHolder {
    private final int siteId;
    private final ReverseProxyServer reverseProxyServer;
    private final ProxyConfig proxyConfig;

    public ProxyServerHolder(int siteId, ProxyConfig proxyConfig){
        this.siteId = siteId;
        this.proxyConfig = proxyConfig;
        this.reverseProxyServer=new ReverseProxyServer(proxyConfig);
    }
    public void start() throws InterruptedException {
        reverseProxyServer.startup();
    }

    /**
     * 更新站点防护等级
     * @参数1: 等级 0关闭防护 1低防护等级 2中防护等级 3高防护等级
     */
    public void updateProxyConfigLevel(int level) {
        proxyConfig.setProtectLevel(level);
    }

    /**
     * 停止代理：先关闭 Channel，再优雅释放 EventLoopGroup
     */
    public void stop() throws InterruptedException {
        reverseProxyServer.shutdown();
    }
}