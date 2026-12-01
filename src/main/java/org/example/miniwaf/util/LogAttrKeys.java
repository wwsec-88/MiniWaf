package org.example.miniwaf.util;

import io.netty.util.AttributeKey;
import org.example.miniwaf.model.entity.WafLog;

public class LogAttrKeys {
    public static final AttributeKey<String> REQUEST_ID = AttributeKey.valueOf("request_id");
    public static final AttributeKey<WafLog> WAF_LOG = AttributeKey.valueOf("waf_log");
}