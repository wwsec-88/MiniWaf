package org.example.miniwaf.model.dto;

import lombok.Data;
import org.example.miniwaf.model.entity.WafSite;


@Data
public class ProxyConfig {
    private int siteId;
    private String targetIp;   //上游服务器ip
    private int targetPort;   //上游服务器端口
    private int localPort;   // 本地监听端口
    private boolean https;   //反向代理是否开启https
    private String backendTrustCertPath;  //ssl证书路径
    private int protectLevel;          // 防护等级 0:只代理不检测 1:低防护等级 2:中防护等级 3:高防护等级
    private boolean ccProtectEnable;   //是否开启cc防护
    private int ccThreshold;          //cc防护阈值
    private int ccWindow;             //cc防护窗口时间

    public ProxyConfig(){}

    public ProxyConfig(WafSite wafSite) {
        this.siteId = wafSite.getSiteId();
        this.targetIp = wafSite.getTargetIp();
        this.targetPort = wafSite.getTargetPort();
        this.localPort = wafSite.getLocalPort();
        this.https = wafSite.getHttps();
        this.backendTrustCertPath = wafSite.getBackendTrustCertPath();
        this.protectLevel = wafSite.getProtectLevel();
        this.ccProtectEnable = wafSite.getCcProtectEnable();
        this.ccThreshold = wafSite.getCcThreshold();
        this.ccWindow = wafSite.getCcWindow();
    }

    public ProxyConfig(int siteId, String targetIp, int targetPort, int localPort, String backendTrustCertPath, int protectLevel) {
        this.siteId = siteId;
        this.targetIp = targetIp;
        this.targetPort = targetPort;
        this.localPort = localPort;
        this.https = true;
        this.backendTrustCertPath = backendTrustCertPath;
        this.protectLevel = protectLevel;
    }
    public ProxyConfig(int siteId, String targetIp, int targetPort, int localPort, int protectLevel) {
        this.siteId = siteId;
        this.targetIp = targetIp;
        this.targetPort = targetPort;
        this.localPort = localPort;
        this.https = false;
        this.protectLevel = protectLevel;
    }


    @Override
    public String toString() {
        return "ProxyConfig [target_ip=" + targetIp + ", target_port=" + targetPort+ ", local_port=" + localPort+ ", https=" + https + ", PATH=" + backendTrustCertPath + "拦截是否开启" + protectLevel +"]\n";
    }
}

