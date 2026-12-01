package org.example.miniwaf.model.entity;

import lombok.Data;

@Data
public class WafCcTracker {
    private Long id;
    private Integer siteId;
    private String ip;
    private Integer requestCount;
    private Long windowStart;
    private Long lastRequest;
    private Long blockedUntil;

    public WafCcTracker() {}

    public WafCcTracker(Integer siteId, String ip, Integer requestCount, Long windowStart, Long lastRequest, Long blockedUntil) {
        this.siteId = siteId;
        this.ip = ip;
        this.requestCount = requestCount;
        this.windowStart= windowStart;
        this.lastRequest = lastRequest;
        this.blockedUntil = blockedUntil;
    }
}
