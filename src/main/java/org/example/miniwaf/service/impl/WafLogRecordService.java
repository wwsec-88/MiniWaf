package org.example.miniwaf.service.impl;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import org.example.miniwaf.model.entity.WafLog;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * WAF日志记录服务
 * 负责将WAF检测结果记录到数据库
 */
@Service
public class WafLogRecordService {
    private static final org.slf4j.Logger logger = org.slf4j.LoggerFactory.getLogger(WafLogRecordService.class);
    private final WafLogService wafLogService;

    public WafLogRecordService(WafLogService wafLogService) {
        this.wafLogService = wafLogService;
    }

    @Async("taskExecutor")
    public void recordLog(WafLog wafLog) {
        try{
            if(wafLog!=null && (wafLog.getSourceCity()==null || wafLog.getSourceCity().isEmpty())){
                String city = resolveCityByIp(wafLog.getSourceIp());
                if(city!=null && !city.isEmpty()) wafLog.setSourceCity(city);
                if(city==null || city.isEmpty()) wafLog.setSourceCity("未知");
            }
        }catch(Exception ignore){}
        wafLogService.saveLog(wafLog);
    }


    private String resolveCityByIp(String ip) {
        if (ip == null || ip.isEmpty()) return null;
        try {
            // 拼接请求的 URL
            String api = "https://whois.pconline.com.cn/ipJson.jsp?ip=" + URLEncoder.encode(ip, "UTF-8") + "&json=true";

            // 创建 HttpURLConnection
            HttpURLConnection conn = (HttpURLConnection) new URL(api).openConnection();
            conn.setConnectTimeout(1500);
            conn.setReadTimeout(1500);
            conn.setRequestMethod("GET");
            conn.addRequestProperty("Accept", "application/json, text/javascript, */*; q=0.01");

            // 处理响应，使用 GBK 编码
            try (BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream(), "GBK"))) {
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = br.readLine()) != null) {
                    sb.append(line);
                }
                String text = sb.toString();

                // 输出调试信息
//                System.out.println("Response: " + text);

                // 使用 Fastjson 解析 JSON
                JSONObject jsonObject = JSON.parseObject(text);
//                System.out.println("Parsed JSON: " + jsonObject);

                // 获取 city 和 pro 字段
                if (jsonObject != null) {
                    String city = jsonObject.getString("city");
                    String pro = jsonObject.getString("pro");

                    // 返回城市或省份
                    if (city != null && !city.isEmpty()) {
                        return city;
                    }
                    if (pro != null && !pro.isEmpty()) {
                        return pro;
                    }
                }
            }
        } catch (Exception e) {
            logger.warn("IP 归属地查询失败: {}", e.toString());
        }
        return null;
    }


    private static String getText(JsonNode n, String k){
        try{ JsonNode v = n.get(k); return v!=null ? v.asText() : null; }catch(Exception e){ return null; }
    }
}
