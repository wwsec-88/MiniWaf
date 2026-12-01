package org.example.miniwaf.util;

/**
 * 分页参数统一解析与钳制：
 * - 兼容数字/字符串类型的 JSON 参数（避免 ClassCastException -> 500）
 * - 限制 page >= 1、size 在 [1, max] 之间，防止负数/超大值打爆数据库
 */
public final class PageUtil {

    public static final int DEFAULT_SIZE = 10;
    public static final int MAX_SIZE = 500;
    public static final int MAX_PAGE = 100000;

    private PageUtil() {
    }

    /** Object(String/Number) -> int，解析失败返回默认值 */
    public static int toInt(Object raw, int def) {
        if (raw == null) return def;
        if (raw instanceof Number) return ((Number) raw).intValue();
        try {
            return Integer.parseInt(raw.toString().trim());
        } catch (Exception e) {
            return def;
        }
    }

    public static int clamp(int v, int min, int max) {
        return Math.max(min, Math.min(max, v));
    }

    /** 每页条数：默认 10，上限 500 */
    public static int clampSize(Object raw) {
        return clamp(toInt(raw, DEFAULT_SIZE), 1, MAX_SIZE);
    }

    /** 每页条数：自定义默认值与上限 */
    public static int clampSize(Object raw, int def, int max) {
        return clamp(toInt(raw, def), 1, max);
    }

    /** 页码：最小 1 */
    public static int clampPage(Object raw) {
        return clamp(toInt(raw, 1), 1, MAX_PAGE);
    }
}
