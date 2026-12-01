package org.example.miniwaf.controller;

import org.example.miniwaf.model.dto.ApiResponse;
import org.example.miniwaf.model.entity.WafSite;
import org.example.miniwaf.service.impl.WafService;
import org.example.miniwaf.util.IpUtil;
import org.example.miniwaf.util.NetworkUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


@RestController
@RequestMapping("/api/waf")
public class WafController {
    private final WafService wafService;
    @Value("${waf.crt_part:uploads/certs/}")
    private String UPLOAD_DIR;

    public WafController(WafService wafService) {
        this.wafService = wafService;
    }

    @PostMapping("/create")
    public ApiResponse<WafSite> createSite(@RequestBody WafSite wafSite) {
        // 参数校验：包装类型字段缺失时返回 400，而不是 NPE -> 500
        if (wafSite.getLocalPort() == null || wafSite.getTargetIp() == null || wafSite.getTargetIp().trim().isEmpty()
                || wafSite.getTargetPort() == null) {
            return ApiResponse.error("targetIp / targetPort / localPort 不能为空");
        }
        int port = wafSite.getLocalPort();
        int targetPort = wafSite.getTargetPort();

        // 端口范围校验
        if (port < 1 || port > 65535) {
            return ApiResponse.error("Port out of range: " + port);
        }
        if (targetPort < 1 || targetPort > 65535) {
            return ApiResponse.error("Target port out of range: " + targetPort);
        }

        // 端口占用检测
        if (!NetworkUtil.isPortAvailable(port)) {
            return ApiResponse.error("Port is already in use: " + port);
        }

        // HTTPS 配置检查（https 未传时默认 false）
        if (Boolean.TRUE.equals(wafSite.getHttps())) {
            if (wafSite.getBackendTrustCertPath() == null || wafSite.getBackendTrustCertPath().isEmpty()) {
                return ApiResponse.error("Path is required for HTTPS");
            }
        }
        // CC 参数缺省补默认值，防止后续拆箱 NPE / 防护失效
        if (wafSite.getCcThreshold() == null) {
            wafSite.setCcThreshold(100);
        }
        if (wafSite.getCcWindow() == null) {
            wafSite.setCcWindow(60);
        }
        return wafService.createWaf(wafSite);
    }

    @GetMapping("/start") //启动Waf
    public ApiResponse<WafSite> startWaf(@RequestParam int siteId) {
        WafSite wafSite = wafService.startWaf(siteId);
        if (wafSite == null) {
            return ApiResponse.error("启动失败：站点不存在、已在运行或端口被占用");
        }
        return ApiResponse.success(wafSite);
    }

    @GetMapping("/stop")  //停止Waf
    public ApiResponse<String> stopWaf(@RequestParam int siteId) {
        boolean flag = wafService.stopWaf(siteId);
        if (flag) {
            return ApiResponse.success(siteId+" stop success");
        }
        else {
            return ApiResponse.error(siteId+" stop failed");
        }
    }

    @GetMapping("/update/level")  //更新站点防护等级
    public ApiResponse updateSiteLevel(@RequestParam int siteId, @RequestParam int level) {
        // 防护等级合法范围 0~3
        if (level < 0 || level > 3) {
            return ApiResponse.error("level 必须是 0~3");
        }
        if (wafService.updateSiteLevel(siteId, level)){
            return ApiResponse.success("更新成功");
        }
        return ApiResponse.error("更新失败");
    }

    @PostMapping("/update/site")  //更新站点信息
    public ApiResponse updateSite(@RequestBody WafSite wafSite) {
        if (wafSite == null || wafSite.getSiteId() == null) {
            return ApiResponse.error("siteId 不能为空");
        }
        if (wafService.updateSite(wafSite)){
            return ApiResponse.success("更新成功");
        }
        return ApiResponse.error("更新失败（站点不存在或正在运行）");
    }

    @GetMapping("/get")
    public ApiResponse<WafSite> getWafLists(@RequestParam int siteId) {
        WafSite wafSite = wafService.getWafById(siteId);
        return ApiResponse.success(wafSite);
    }

    @GetMapping("/lists")
    public ApiResponse<List<WafSite>> getWafLists() {
        List<WafSite> wafSiteList = wafService.getWafLists();
        return ApiResponse.success(wafSiteList);
    }

// 证书上传已迁移到 CertController (/api/cert/upload)


//    @PostMapping("/sites")
//    public List<ProxyConfig> sites() {
//        List<ProxyConfig> result = new ArrayList<>();
//        for (ProxyServerHolder holder : servers.values()) {
//            result.add(holder.getProxyConfig());
//        }
//        return result;
//    }

}
