package org.example.miniwaf.waf;

import io.netty.handler.codec.http.FullHttpRequest;
import org.example.miniwaf.model.dto.RequestContext;
import org.example.miniwaf.model.entity.WafRule;
import org.example.miniwaf.util.SmartDecoder;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.regex.Pattern;

@Component
public class WafChecker {
//    private List<WafRule> rules=new ArrayList<>();

//    public WafChecker(int site_id) {
//        rules= RuleServiceImpl.getWafCheckRules(site_id);
//        // SQL注入规则
//        WafRule rule1 = new WafRule();
//        rule1.setRuleId(1001);
//        rule1.setFieldType("args");
//        rule1.setMatchType("regex");
//        rule1.setPattern("(?i)(?:union\\s+select|select\\s+.*\\s+from|sleep\\s*\\(|benchmark\\s*\\()");
//        rule1.setAction("block");
//        rule1.setDangerLevel(4);
//        rule1.setAttackType(1); // SQL注入
//        rule1.setEnabled(true);
//        rules.add(rule1);
//
//        WafRule rule2 = new WafRule();
//        rule2.setRuleId(1002);
//        rule2.setFieldType("request_body");
//        rule2.setMatchType("contains");
//        rule2.setPattern("(?i)(?:'[\\s\\S]+or[\\s\\S]+'1'='1|[\\s\\S]+or[\\s\\S]+\\d=\\d|and[\\s\\S]+\\d=\\d|or[\\s\\S]+sleep|and[\\s\\S]+sleep)");
//        rule2.setAction("block");
//        rule2.setDangerLevel(4);
//        rule2.setAttackType(1); // SQL注入
//        rule2.setEnabled(true);
//        rules.add(rule2);
//
//// XSS规则
//        WafRule rule3 = new WafRule();
//        rule3.setRuleId(2001);
//        rule3.setFieldType("args");
//        rule3.setMatchType("regex");
//        rule3.setPattern("(?i)<script>|javascript:|onerror\\s*=");
//        rule3.setAction("block");
//        rule3.setDangerLevel(3);
//        rule3.setAttackType(2); // XSS
//        rule3.setEnabled(true);
//        rules.add(rule3);
//
//        WafRule rule4 = new WafRule();
//        rule4.setRuleId(2002);
//        rule4.setFieldType("request_body");
//        rule4.setMatchType("contains");
//        rule4.setPattern("alert(");
//        rule4.setAction("block");
//        rule4.setDangerLevel(3);
//        rule4.setAttackType(2); // XSS
//        rule4.setEnabled(true);
//        rules.add(rule4);
//
//// 文件包含规则
//        WafRule rule5 = new WafRule();
//        rule5.setRuleId(3001);
//        rule5.setFieldType("uri");
//        rule5.setMatchType("regex");
//        rule5.setPattern("\\.\\./|/etc/passwd");
//        rule5.setAction("block");
//        rule5.setDangerLevel(4);
//        rule5.setAttackType(3); // LFI
//        rule5.setEnabled(true);
//        rules.add(rule5);
//
//        WafRule rule6 = new WafRule();
//        rule6.setRuleId(3002);
//        rule6.setFieldType("args");
//        rule6.setMatchType("contains");
//        rule6.setPattern("http://");
//        rule6.setAction("log");
//        rule6.setDangerLevel(2);
//        rule6.setAttackType(4); // RFI
//        rule6.setEnabled(true);
//        rules.add(rule6);
//
//// 命令注入规则
//        WafRule rule7 = new WafRule();
//        rule7.setRuleId(4001);
//        rule7.setFieldType("args");
//        rule7.setMatchType("regex");
//        rule7.setPattern("(?i);\\s*(?:ls|dir|rm|del|cat|echo|whoami|netstat)\\s");
//        rule7.setAction("block");
//        rule7.setDangerLevel(4);
//        rule7.setAttackType(5); // 命令注入
//        rule7.setEnabled(true);
//        rules.add(rule7);
//
//        WafRule rule8 = new WafRule();
//        rule8.setRuleId(4002);
//        rule8.setFieldType("request_body");
//        rule8.setMatchType("regex");
//        rule8.setPattern("\\|\\s*\\/bin\\/sh");
//        rule8.setAction("block");
//        rule8.setDangerLevel(4);
//        rule8.setAttackType(5); // 命令注入
//        rule8.setEnabled(true);
//        rules.add(rule8);
//
//// 路径遍历规则
//        WafRule rule9 = new WafRule();
//        rule9.setRuleId(5001);
//        rule9.setFieldType("uri");
//        rule9.setMatchType("regex");
//        rule9.setPattern("(?:/|\\\\)\\.\\.(?:/|\\\\)");
//        rule9.setAction("block");
//        rule9.setDangerLevel(2);
//        rule9.setAttackType(7); // 路径遍历
//        rule9.setEnabled(true);
//        rules.add(rule9);
//
//        WafRule rule10 = new WafRule();
//        rule10.setRuleId(5002);
//        rule10.setFieldType("args");
//        rule10.setMatchType("contains");
//        rule10.setPattern("..\\");
//        rule10.setAction("block");
//        rule10.setDangerLevel(2);
//        rule10.setAttackType(7); // 路径遍历
//        rule10.setEnabled(true);
//        rules.add(rule10);
//
//// 常见Web攻击规则
//        WafRule rule11 = new WafRule();
//        rule11.setRuleId(6001);
//        rule11.setFieldType("header");
//        rule11.setMatchType("regex");
//        rule11.setPattern("(?i)(User-Agent):\\s*(sqlmap|nmap|nikto|w3af)\\s");
//        rule11.setAction("block");
//        rule11.setDangerLevel(7);
//        rule11.setAttackType(6); // 常见Web攻击
//        rule11.setEnabled(true);
//        rules.add(rule11);
//
//        WafRule rule12 = new WafRule();
//        rule12.setRuleId(6002);
//        rule12.setFieldType("uri");
//        rule12.setMatchType("regex");
//        rule12.setPattern("/\\.git/|\\.env$|\\.bak$");
//        rule12.setAction("block");
//        rule12.setDangerLevel(2);
//        rule12.setAttackType(6); // 常见Web攻击
//        rule12.setEnabled(true);
//        rules.add(rule12);
//
//// 特殊头部检查规则
//        WafRule rule13 = new WafRule();
//        rule13.setRuleId(7001);
//        rule13.setFieldType("header");
//        rule13.setMatchType("regex");
//        rule13.setPattern("(X-Forwarded-For):\\s(?:localhost|127\\.0\\.0\\.1)");
//        rule13.setAction("log");
//        rule13.setDangerLevel(2);
//        rule13.setAttackType(6); // 常见Web攻击
//        rule13.setEnabled(true);
//        rules.add(rule13);
//
//        WafRule rule14 = new WafRule();
//        rule14.setRuleId(7002);
//        rule14.setFieldType("header");
//        rule14.setMatchType("regex");
//        rule14.setPattern("(?i)Referfer:\\s(evil.com)");
//        rule14.setAction("block");
//        rule14.setDangerLevel(2);
//        rule14.setAttackType(6); // 常见Web攻击
//        rule14.setEnabled(true);
//        rules.add(rule14);
//
//// Cookie检查规则
//        WafRule rule15 = new WafRule();
//        rule15.setRuleId(8001);
//        rule15.setFieldType("request_cookies");
//        rule15.setMatchType("regex");
//        rule15.setPattern("(?i)<script>|javascript:");
//        rule15.setAction("block");
//        rule15.setDangerLevel(3);
//        rule15.setAttackType(2); // XSS
//        rule15.setEnabled(true);
//        rules.add(rule15);
//
//        WafRule rule16 = new WafRule();
//        rule16.setRuleId(8002);
//        rule16.setFieldType("request_cookies");
//        rule16.setMatchType("equals");
//        rule16.setPattern("admin=true");
//        rule16.setAction("log");
//        rule16.setDangerLevel(4);
//        rule16.setAttackType(6); // 常见Web攻击
//        rule16.setEnabled(true);
//        rules.add(rule16);
//
//// POST参数检查
//        WafRule rule17 = new WafRule();
//        rule17.setRuleId(9001);
//        rule17.setFieldType("args_post");
//        rule17.setMatchType("regex");
//        rule17.setPattern("(?i)<\\?php|eval|phpinfo\\(|base64_decode");
//        rule17.setAction("block");
//        rule17.setDangerLevel(4);
//        rule17.setAttackType(5); // 命令注入
//        rule17.setEnabled(true);
//        rules.add(rule17);
//
//// GET参数检查
//        WafRule rule18 = new WafRule();
//        rule18.setRuleId(9002);
//        rule18.setFieldType("args_get");
//        rule18.setMatchType("regex");
//        rule18.setPattern("\\$\\{.*\\}");
//        rule18.setAction("block");
//        rule18.setDangerLevel(4);
//        rule18.setAttackType(6); // 常见Web攻击
//        rule18.setEnabled(true);
//        rules.add(rule18);
//
//// 综合规则
//        WafRule rule19 = new WafRule();
//        rule19.setRuleId(10001);
//        rule19.setFieldType("request_body");
//        rule19.setMatchType("regex");
//        rule19.setPattern("(?:<\\?xml|<!ENTITY)");
//        rule19.setAction("block");
//        rule19.setDangerLevel(3);
//        rule19.setAttackType(6); // 常见Web攻击
//        rule19.setEnabled(true);
//        rules.add(rule19);
//
//        WafRule rule20 = new WafRule();
//        rule20.setRuleId(10002);
//        rule20.setFieldType("request_useragent");
//        rule20.setMatchType("equals");
//        rule20.setPattern("User_Agent: ");
//        rule20.setAction("log");
//        rule20.setDangerLevel(3);
//        rule20.setAttackType(6); // 常见Web攻击
//        rule20.setEnabled(true);
//        rules.add(rule20);
//    }

    /** fieldType 别名 → allFields 实际键名（兼容文档/示例中的 header、request_useragent 等写法） */
    private static final Map<String, String> FIELD_ALIASES = new HashMap<>();
    static {
        FIELD_ALIASES.put("header", "request_headers");
        FIELD_ALIASES.put("headers", "request_headers");
        FIELD_ALIASES.put("request_header", "request_headers");
        FIELD_ALIASES.put("cookie", "request_cookies");
        FIELD_ALIASES.put("cookies", "request_cookies");
        FIELD_ALIASES.put("request_useragent", "user_agent");
        FIELD_ALIASES.put("useragent", "user_agent");
        FIELD_ALIASES.put("ua", "user_agent");
        FIELD_ALIASES.put("url", "uri");
        FIELD_ALIASES.put("path", "uri");
        FIELD_ALIASES.put("filename", "request_filename");
        FIELD_ALIASES.put("file_name", "request_filename");
        FIELD_ALIASES.put("body", "request_body");
        FIELD_ALIASES.put("post_body", "request_body");
        FIELD_ALIASES.put("method", "http_method");
    }

    /** 正则编译缓存，避免每请求重复编译 */
    private static final java.util.concurrent.ConcurrentMap<String, Pattern> PATTERN_CACHE =
            new java.util.concurrent.ConcurrentHashMap<>();

    public List<WafRule> checkRequest(FullHttpRequest request, List<WafRule> rules) {
        List<WafRule> triggered = new ArrayList<>();
        RequestContext ctx = new RequestContext(request);

        for (WafRule rule : rules) {
            // enabled 为 null 视为启用；仅显式 false 时跳过
            if (rule == null || Boolean.FALSE.equals(rule.getEnabled())) continue;

            // 脏数据防护：字段缺失的规则直接跳过，不能让 NPE 中断整个检测
            if (rule.getFieldType() == null || rule.getMatchType() == null || rule.getPattern() == null) {
                continue;
            }

            String fieldType = rule.getFieldType().toLowerCase(Locale.ROOT);
            fieldType = FIELD_ALIASES.getOrDefault(fieldType, fieldType);

            // 针对 args_get / args_post / args 逐个参数检测（参数名与参数值都检测）
            if (fieldType.equals("args_get")) {
                if (checkParamMap(ctx.getParams, rule, triggered)) break;
                continue;
            } else if (fieldType.equals("args_post")) {
                if (checkParamMap(ctx.postParams, rule, triggered)) break;
                continue;
            } else if (fieldType.equals("args")) {
                if (checkParamMap(ctx.allParams, rule, triggered)) break;
                continue;
            }

            String matchTarget = ctx.allFields.get(fieldType);
            if (matchTarget == null) continue;

            if (matchDecoded(matchTarget, rule)) {
                triggered.add(new WafRule(rule));
                if ("block".equalsIgnoreCase(rule.getAction())) {
                    break;
                }
            }
        }
        return triggered;
    }

    /**
     * 针对 args_get/args_post/args 逐个参数检测：参数名与参数值均参与匹配，
     * 防止载荷藏在参数名中绕过
     */
    private boolean checkParamMap(Map<String, List<String>> paramMap, WafRule rule,  List<WafRule> triggered) {
        for (Map.Entry<String, List<String>> entry : paramMap.entrySet()) {
            if (matchDecoded(entry.getKey(), rule)) {
                triggered.add(new WafRule(rule));
                if ("block".equalsIgnoreCase(rule.getAction())) {
                    return true;
                }
            }
            for (String v : entry.getValue()) {
                if (matchDecoded(v, rule)) {
                    triggered.add(new WafRule(rule));
                    if ("block".equalsIgnoreCase(rule.getAction())) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    /**
     * 对单个字段值进行多层解码检测
     */
    private boolean matchDecoded(String input, WafRule rule) {
        SmartDecoder.DecodedResult decoded = SmartDecoder.decode(input, true);
        return match(rule.getMatchType(), decoded.original, rule.getPattern())
                || match(rule.getMatchType(), decoded.urlDecoded, rule.getPattern())
                || (decoded.base64Decoded != null && match(rule.getMatchType(), decoded.base64Decoded, rule.getPattern()));
    }

    /**
     * 字符串匹配方法（contains/equals 与 regex 统一忽略大小写，防止大小写绕过）
     */
    private boolean match(String matchType, String input, String pattern) {
        if (input == null || matchType == null || pattern == null) return false;
        switch (matchType.toLowerCase(Locale.ROOT)) {
            case "contains":
                return input.toLowerCase(Locale.ROOT).contains(pattern.toLowerCase(Locale.ROOT));
            case "equals":
                return input.equalsIgnoreCase(pattern);
            case "regex":
                try {
                    return compile(pattern).matcher(input).find();
                } catch (Exception e) {
                    return false;
                }
            default:
                return false;
        }
    }

    private static Pattern compile(String pattern) {
        if (PATTERN_CACHE.size() > 1024) {
            PATTERN_CACHE.clear();
        }
        return PATTERN_CACHE.computeIfAbsent(pattern,
                p -> Pattern.compile(p, Pattern.CASE_INSENSITIVE));
    }
}
