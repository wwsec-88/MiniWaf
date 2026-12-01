package org.example.miniwaf.model.entity;

import lombok.Data;

@Data
//public class WafSite {
//    private int siteId;
//    private String targetIp;   //上游服务器ip
//    private int targetPort;   //上游服务器端口
//    private int localPort;   // 本地监听端口
//    private boolean https;   //反向代理是否开启https
//    private String backendTrustCertPath;  //ssl证书路径
//    private int protectLevel;          // 防护等级 0:只代理不检测 1:低防护等级 2:中防护等级 3:高防护等级
//    private boolean ccProtectEnable;   //是否开启cc防护
//    private int ccThreshold;          //cc防护阈值
//    private int ccWindow;             //cc防护窗口时间
//    private boolean status;     //是否启动站点
//    private long createdAt;       //创建时间
//    private long updatedAt;        //更新时间
//}

public class WafSite {
    private Integer siteId;

    private String targetIp;                // 上游服务器 IP
    private Integer targetPort;             // 上游服务器端口
    private Integer localPort;              // 本地监听端口

    private Boolean https;                  // 反向代理是否开启 HTTPS
    private String backendTrustCertPath;    // SSL 证书路径

    private Integer protectLevel;           // 防护等级 0:只代理不检测 1:低防护等级 2:中防护等级 3:高防护等级
    private Boolean ccProtectEnable;        // 是否开启 CC 防护
    private Integer ccThreshold;            // CC 防护阈值
    private Integer ccWindow;               // CC 防护窗口时间（秒）

    private Boolean status;            // 是否启动站点

    private Long createdAt;                 // 创建时间（时间戳）
    private Long updatedAt;                 // 更新时间（时间戳）
}

