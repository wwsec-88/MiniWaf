package org.example.miniwaf.service.manager;

import org.example.miniwaf.proxy.ProxyServerHolder;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class WafSiteStatusManager {

    private static final Map<Integer, ProxyServerHolder> proxyServerMap = new ConcurrentHashMap<>();

    public boolean isRunning(int siteId) {
        ProxyServerHolder holder = proxyServerMap.get(siteId);
        return holder != null && holder.getReverseProxyServer() != null
                && holder.getReverseProxyServer().getChannelFuture() != null
                && holder.getReverseProxyServer().getChannelFuture().channel().isActive();
    }

    public Map<Integer, ProxyServerHolder> getProxyServerMap() {
        return proxyServerMap;
    }

    public Integer[] getRunningSiteIds() {
        return proxyServerMap.keySet().toArray(new Integer[0]);
    }

    public void addSite(int siteId, ProxyServerHolder holder) {
        proxyServerMap.put(siteId, holder);
    }

    public void removeSite(int siteId) {
        proxyServerMap.remove(siteId);
    }
}
