package org.example.miniwaf.util;

import io.netty.buffer.ByteBuf;
import io.netty.handler.codec.http.HttpHeaders;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;
import java.util.zip.GZIPInputStream;

public class SmartDecoder {

    private static final int MAX_URL_DECODE_DEPTH = 3;
    private static final Pattern BASE64_PATTERN = Pattern.compile("^[A-Za-z0-9+/=\\r\\n]+$");

    /**
     * 自动解码（URL 解码 + 可选 Base64 解码）
     *
     * @param input     原始字符串
     * @param tryBase64 是否尝试 base64 解码
     * @return 解码结果对象，包含多种版本
     */
    public static DecodedResult decode(String input, boolean tryBase64) {
        DecodedResult result = new DecodedResult();
        result.original = input;

        result.urlDecoded = recursiveUrlDecode(input, MAX_URL_DECODE_DEPTH);
        result.base64Decoded = tryBase64 && isBase64(result.urlDecoded)
                ? base64Decode(result.urlDecoded)
                : null;

        return result;
    }

    /**
     * 多重 URL 解码（最多 maxDepth 次）。
     * 使用宽容解码：合法 %XX 正常解码，非法转义（如 %zz、孤立 %）保留原样，
     * 避免单个畸形转义导致整个解码结果被置空而绕过检测。
     */
    private static String recursiveUrlDecode(String input, int maxDepth) {
        String decoded = input;
        for (int i = 0; i < maxDepth; i++) {
            String temp = lenientUrlDecode(decoded);
            if (temp.equals(decoded)) break;
            decoded = temp;
        }
        return decoded;
    }

    private static boolean isHex(byte b) {
        return (b >= '0' && b <= '9') || (b >= 'a' && b <= 'f') || (b >= 'A' && b <= 'F');
    }

    /**
     * 宽容 URL 解码：逐个解码合法 %XX 字节序列（支持多字节 UTF-8），
     * '+' 按 query 惯例转空格；非法转义原样保留。永不抛异常。
     */
    private static String lenientUrlDecode(String input) {
        byte[] in = input.getBytes(StandardCharsets.UTF_8);
        java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream(in.length);
        for (int i = 0; i < in.length; i++) {
            byte b = in[i];
            if (b == '%' && i + 2 < in.length && isHex(in[i + 1]) && isHex(in[i + 2])) {
                int high = Character.digit(in[i + 1], 16);
                int low = Character.digit(in[i + 2], 16);
                out.write((high << 4) | low);
                i += 2;
            } else if (b == '+') {
                out.write(' ');
            } else {
                out.write(b);
            }
        }
        return new String(out.toByteArray(), StandardCharsets.UTF_8);
    }

    /**
     * 判断字符串是否可能是合法 Base64
     */
    private static boolean isBase64(String input) {
        if (input == null || input.length() % 4 != 0) return false;
        if (!BASE64_PATTERN.matcher(input).matches()) return false;
        try {
            byte[] decoded = Base64.getDecoder().decode(input);
            new String(decoded, StandardCharsets.UTF_8); // 检验是否能转为 UTF-8
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Base64 解码，返回字符串
     */
    private static String base64Decode(String input) {
        try {
            byte[] decodedBytes = Base64.getDecoder().decode(input);
            return new String(decodedBytes, StandardCharsets.UTF_8);
        } catch (IllegalArgumentException e) {
            return null; // 非法 Base64，不处理
        }
    }

    /**
     * 解码结果类
     */
    public static class DecodedResult {
        public String original;
        public String urlDecoded;
        public String base64Decoded;

        @Override
        public String toString() {
            return "Original: " + original + "\n" +
                    "URL Decoded: " + urlDecoded + "\n" +
                    "Base64 Decoded: " + (base64Decoded != null ? base64Decoded : "N/A");
        }
    }
    /**
     * 数据包头部格式化
     */
    public static String getRawHeaders(HttpHeaders headers) {
        StringBuilder sb = new StringBuilder();
        headers.forEach(entry -> {
            sb.append(entry.getKey()).append(": ").append(entry.getValue()).append("\n");
        });
        return sb.toString();
    }

    /**
     * 响应内容解压缩 gzip。
     * 解压输出限制在 MAX_DECOMPRESSED_BYTES 以内（防压缩炸弹打爆内存），
     * 超出部分截断；流使用 try-with-resources 保证关闭。
     */
    private static final int MAX_DECOMPRESSED_BYTES = 256 * 1024;

    public static String decompressGzip(ByteBuf byteBuf) {
        try {
            byte[] compressed = new byte[byteBuf.readableBytes()];
            byteBuf.getBytes(byteBuf.readerIndex(), compressed); // 不修改读指针
            StringBuilder out = new StringBuilder();
            try (GZIPInputStream gzipInputStream = new GZIPInputStream(new ByteArrayInputStream(compressed))) {
                byte[] buf = new byte[8192];
                int n;
                int total = 0;
                while ((n = gzipInputStream.read(buf)) != -1) {
                    int remain = MAX_DECOMPRESSED_BYTES - total;
                    if (remain <= 0) {
                        out.append("...(decompressed truncated)");
                        break;
                    }
                    int take = Math.min(n, remain);
                    out.append(new String(buf, 0, take, StandardCharsets.UTF_8));
                    total += take;
                }
            }
            return out.toString();
        } catch (Exception e) {
            return "[Failed to decompress gzip: " + e.getMessage() + "]";
        }
    }

    /**
     * 检查给定正则表达式语法是否正确
     * @param regex 要检测的正则表达式字符串
     * @return 返回true表示语法正确，false表示语法错误
     */
    public static boolean isValidRegex(String regex) {
        if (regex == null) {
            return false;
        }
        try {
            Pattern.compile(regex);
            return true;
        } catch (PatternSyntaxException e) {
            // 如果用日志框架，可以改成 logger.error(...)
            System.err.println("正则语法错误: " + e.getDescription());
            System.err.println("错误位置: " + e.getIndex());
            System.err.println("错误的表达式: " + e.getPattern());
            return false;
        }
    }
}
