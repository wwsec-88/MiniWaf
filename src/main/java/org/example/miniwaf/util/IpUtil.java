package org.example.miniwaf.util;

import java.net.InetAddress;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * IP地址工具类
 * 支持单个IP、IP段、CIDR格式的匹配
 */
public class IpUtil {
    
    private static final Pattern IP_PATTERN = Pattern.compile(
        "^((25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)\\.){3}(25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)$"
    );
    
    private static final Pattern CIDR_PATTERN = Pattern.compile(
        "^((25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)\\.){3}(25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)/([0-9]|[1-2][0-9]|3[0-2])$"
    );
    
    private static final Pattern IP_RANGE_PATTERN = Pattern.compile(
        "^((25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)\\.){3}(25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)-((25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)\\.){3}(25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)$"
    );
    
    /**
     * 验证IP地址格式是否正确
     */
    public static boolean isValidIp(String ip) {
        return IP_PATTERN.matcher(ip).matches();
    }
    
    /**
     * 验证CIDR格式是否正确
     */
    public static boolean isValidCidr(String cidr) {
        return CIDR_PATTERN.matcher(cidr).matches();
    }
    
    /**
     * 验证IP范围格式是否正确
     */
    public static boolean isValidIpRange(String ipRange) {
        return IP_RANGE_PATTERN.matcher(ipRange).matches();
    }
    
    /**
     * 检查IP是否匹配规则
     * 支持单个IP、CIDR、IP范围
     */
    public static boolean isIpMatch(String clientIp, String rule) {
        if (clientIp == null || rule == null) {
            return false;
        }
        
        rule = rule.trim();
        clientIp = clientIp.trim();
        
        // 完全匹配
        if (clientIp.equals(rule)) {
            return true;
        }
        
        // CIDR匹配
        if (rule.contains("/")) {
            return isIpInCidr(clientIp, rule);
        }
        
        // IP范围匹配
        if (rule.contains("-")) {
            return isIpInRange(clientIp, rule);
        }
        
        // 通配符匹配
        if (rule.contains("*")) {
            return isIpMatchWildcard(clientIp, rule);
        }
        
        return false;
    }
    
    /**
     * 检查IP是否在CIDR范围内
     */
    public static boolean isIpInCidr(String ip, String cidr) {
        try {
            String[] parts = cidr.split("/");
            if (parts.length != 2) {
                return false;
            }
            
            InetAddress targetAddr = InetAddress.getByName(ip);
            InetAddress networkAddr = InetAddress.getByName(parts[0]);
            int prefixLength = Integer.parseInt(parts[1]);
            
            byte[] targetBytes = targetAddr.getAddress();
            byte[] networkBytes = networkAddr.getAddress();
            
            if (targetBytes.length != networkBytes.length) {
                return false;
            }
            
            int bytesToCheck = prefixLength / 8;
            int bitsToCheck = prefixLength % 8;
            
            // 检查完整字节
            for (int i = 0; i < bytesToCheck; i++) {
                if (targetBytes[i] != networkBytes[i]) {
                    return false;
                }
            }
            
            // 检查剩余位
            if (bitsToCheck > 0 && bytesToCheck < targetBytes.length) {
                int mask = 0xFF << (8 - bitsToCheck);
                return (targetBytes[bytesToCheck] & mask) == (networkBytes[bytesToCheck] & mask);
            }
            
            return true;
        } catch (Exception e) {
            return false;
        }
    }
    
    /**
     * 检查IP是否在范围内
     */
    public static boolean isIpInRange(String ip, String range) {
        try {
            String[] parts = range.split("-");
            if (parts.length != 2) {
                return false;
            }
            
            long ipLong = ipToLong(ip);
            long startLong = ipToLong(parts[0].trim());
            long endLong = ipToLong(parts[1].trim());
            
            return ipLong >= startLong && ipLong <= endLong;
        } catch (Exception e) {
            return false;
        }
    }
    
    /**
     * 通配符匹配
     */
    public static boolean isIpMatchWildcard(String ip, String pattern) {
        String[] ipParts = ip.split("\\.");
        String[] patternParts = pattern.split("\\.");
        
        if (ipParts.length != 4 || patternParts.length != 4) {
            return false;
        }
        
        for (int i = 0; i < 4; i++) {
            if (!"*".equals(patternParts[i]) && !ipParts[i].equals(patternParts[i])) {
                return false;
            }
        }
        
        return true;
    }
    
    /**
     * IP地址转换为长整型
     */
    public static long ipToLong(String ip) {
        String[] parts = ip.split("\\.");
        if (parts.length != 4) {
            throw new IllegalArgumentException("Invalid IP address: " + ip);
        }
        
        long result = 0;
        for (int i = 0; i < 4; i++) {
            int part = Integer.parseInt(parts[i]);
            if (part < 0 || part > 255) {
                throw new IllegalArgumentException("Invalid IP address: " + ip);
            }
            result = (result << 8) + part;
        }
        
        return result;
    }
    
    /**
     * 长整型转换为IP地址
     */
    public static String longToIp(long ip) {
        return ((ip >> 24) & 0xFF) + "." +
               ((ip >> 16) & 0xFF) + "." +
               ((ip >> 8) & 0xFF) + "." +
               (ip & 0xFF);
    }
    
    /**
     * 获取网络地址
     */
    public static String getNetworkAddress(String ip, int prefixLength) {
        try {
            long ipLong = ipToLong(ip);
            long mask = 0xFFFFFFFFL << (32 - prefixLength);
            long networkLong = ipLong & mask;
            return longToIp(networkLong);
        } catch (Exception e) {
            return null;
        }
    }
    
    /**
     * 检查是否为内网IP
     */
    public static boolean isPrivateIp(String ip) {
        try {
            long ipLong = ipToLong(ip);
            
            // 10.0.0.0/8
            if (ipLong >= ipToLong("10.0.0.0") && ipLong <= ipToLong("10.255.255.255")) {
                return true;
            }
            
            // 172.16.0.0/12
            if (ipLong >= ipToLong("172.16.0.0") && ipLong <= ipToLong("172.31.255.255")) {
                return true;
            }
            
            // 192.168.0.0/16
            if (ipLong >= ipToLong("192.168.0.0") && ipLong <= ipToLong("192.168.255.255")) {
                return true;
            }
            
            // 127.0.0.0/8 (localhost)
            if (ipLong >= ipToLong("127.0.0.0") && ipLong <= ipToLong("127.255.255.255")) {
                return true;
            }
            
            return false;
        } catch (Exception e) {
            return false;
        }
    }
    /**
     * 将CIDR表示法转换为IP地址列表。
     * 限制展开规模（hostBits <= 16，即最多 65536 个 IP），
     * 防止 0.0.0.0/0、10.0.0.0/8 等宽网段展开导致 OOM/打爆 Redis。
     *
     * @param cidr CIDR格式的字符串，例如"192.168.1.0/24"
     * @return 包含所有IP地址的列表
     * @throws IllegalArgumentException 网段过宽或格式非法
     */
    public static List<String> expandCidrToIpList(String cidr) {
        List<String> result = new ArrayList<>();
        String[] parts = cidr.split("/");
        String baseIp = parts[0];
        int prefixLength = Integer.parseInt(parts[1]);

        if (prefixLength < 0 || prefixLength > 32) {
            throw new IllegalArgumentException("非法 CIDR 前缀长度: " + prefixLength);
        }

        long base = ipToLong(baseIp);
        int hostBits = 32 - prefixLength;
        if (hostBits > 16) {
            throw new IllegalArgumentException("网段过大（最多展开 65536 个 IP，需前缀长度 >= 16）: " + cidr);
        }
        long count = 1L << hostBits;

        for (long i = 0; i < count; i++) {
            result.add(longToIp(base + i));
        }
        return result;
    }

    /**
     * IP 区间展开，限制最多 65536 个 IP。
     *
     * @throws IllegalArgumentException 区间过大或格式非法
     */
    public static List<String> expandIpRangeToList(String range) {
        List<String> result = new ArrayList<>();
        String[] parts = range.split("-");
        long start = ipToLong(parts[0].trim());
        long end = ipToLong(parts[1].trim());

        if (end < start) {
            throw new IllegalArgumentException("IP 区间结束地址小于起始地址: " + range);
        }
        if (end - start + 1 > 65536) {
            throw new IllegalArgumentException("IP 区间过大（最多展开 65536 个 IP）: " + range);
        }
        for (long i = start; i <= end; i++) {
            result.add(longToIp(i));
        }
        return result;
    }

}
