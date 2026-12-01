package org.example.miniwaf.controller;

import org.example.miniwaf.model.dto.ApiResponse;
import org.example.miniwaf.model.entity.WafUser;
import org.example.miniwaf.service.impl.WafUserService;
import org.example.miniwaf.util.JwtUtil;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * 认证控制器
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final StringRedisTemplate redisTemplate;
    private final WafUserService userService;
    private final JwtUtil jwtUtil;
    // 单账号（账号+IP 维度）最大登录失败次数
    private static final int MAX_FAILED_ATTEMPTS = 5;
    private static final int LOCK_TIME = 60 * 30; // 锁定时间，单位秒，30分钟
    // 单 IP 维度最大失败次数（防止批量试用户名/撞库）
    private static final int IP_MAX_FAILED_ATTEMPTS = 20;
    private static final int IP_LOCK_TIME = 60 * 15; // IP 锁定 15 分钟

    public AuthController(WafUserService userService, JwtUtil jwtUtil, StringRedisTemplate redisTemplate) {
        this.userService = userService;
        this.jwtUtil = jwtUtil;
        this.redisTemplate = redisTemplate;
    }

    @PostMapping("/login")
    public ApiResponse<Map<String, Object>> login(@RequestBody WafUser loginUser, HttpServletRequest request) {

        if (loginUser.getUsername() == null || loginUser.getPassword() == null) {
            return ApiResponse.error(400, "用户名或密码不能为空");
        }
        if (loginUser.getUsername().isEmpty() || loginUser.getPassword().isEmpty()) {
            return ApiResponse.error(400, "用户名或密码不能为空");
        }
        // 限制输入长度，防止 Redis key 膨胀与异常输入
        if (loginUser.getUsername().length() > 64 || loginUser.getPassword().length() > 128) {
            return ApiResponse.error(400, "用户名或密码格式不正确");
        }

        String clientIp = request.getRemoteAddr() == null ? "unknown" : request.getRemoteAddr();
        // 账号+IP 维度计数：防止对单账号暴力破解，且攻击者无法从自己 IP 锁死他人账号
        String pairKey = sha256Hex(loginUser.getUsername() + "|" + clientIp);
        String failedAttemptsKey = "login:failed:" + pairKey;
        String lockStatusKey = "login:locked:" + pairKey;
        // IP 维度计数：防止同一 IP 批量撞库/枚举用户名
        String ipFailedKey = "login:ip:failed:" + clientIp;
        String ipLockKey = "login:ip:locked:" + clientIp;

        // 检查 IP 是否被锁定
        if (isLocked(ipLockKey)) {
            long lockSeconds = remainingLockSeconds(ipLockKey, IP_LOCK_TIME);
            return ApiResponse.error(401, "登录请求过于频繁，当前 IP 已被临时锁定",
                    buildLoginLimitInfo(null, true, lockSeconds));
        }

        // 检查账号（账号+IP）是否被锁定
        if (isLocked(lockStatusKey)) {
            long lockSeconds = remainingLockSeconds(lockStatusKey, LOCK_TIME);
            return ApiResponse.error(401, "登录失败次数过多，账号已被临时锁定",
                    buildLoginLimitInfo(null, true, lockSeconds));
        }

        // 登录处理
        WafUser user = userService.login(loginUser.getUsername(), loginUser.getPassword());
        if (user != null) {
            // 登录成功，重置失败次数
            redisTemplate.delete(failedAttemptsKey);
            redisTemplate.delete(ipFailedKey);

            // 返回登录信息
            Map<String, Object> result = new HashMap<>();
            result.put("userId", user.getUserId());
            result.put("username", user.getUsername());
            result.put("role", user.getRole());
            result.put("roles", new String[]{user.getRole()});
            result.put("email", user.getEmail());

            // 生成JWT token
            String token = jwtUtil.generateToken(user.getUsername(), user.getRole(), user.getUserId());
            result.put("token", token);

            return ApiResponse.success("登录成功", result);
        } else {
            // 登录失败，账号+IP 维度计数
            Long failedAttempts = redisTemplate.opsForValue().increment(failedAttemptsKey, 1);
            if (failedAttempts == null) {
                failedAttempts = 1L;
            }
            if (failedAttempts == 1) {
                redisTemplate.expire(failedAttemptsKey, LOCK_TIME, TimeUnit.SECONDS);
            }

            // IP 维度计数
            Long ipFailed = redisTemplate.opsForValue().increment(ipFailedKey, 1);
            if (ipFailed != null && ipFailed == 1) {
                redisTemplate.expire(ipFailedKey, IP_LOCK_TIME, TimeUnit.SECONDS);
            }

            // 失败次数超过最大限制，锁定账号（账号+IP）
            if (failedAttempts >= MAX_FAILED_ATTEMPTS) {
                redisTemplate.opsForValue().set(lockStatusKey, "true", LOCK_TIME, TimeUnit.SECONDS);
                redisTemplate.opsForValue().set(failedAttemptsKey, "0", LOCK_TIME, TimeUnit.SECONDS);
                Map<String, Object> info = buildLoginLimitInfo(failedAttempts, true, (long) LOCK_TIME);
                return ApiResponse.error(401, "登录失败次数过多，账号已被锁定", info);
            }

            // IP 失败次数超限，锁定 IP
            if (ipFailed != null && ipFailed >= IP_MAX_FAILED_ATTEMPTS) {
                redisTemplate.opsForValue().set(ipLockKey, "true", IP_LOCK_TIME, TimeUnit.SECONDS);
                Map<String, Object> info = buildLoginLimitInfo(ipFailed, true, (long) IP_LOCK_TIME);
                return ApiResponse.error(401, "登录请求过于频繁，当前 IP 已被临时锁定", info);
            }

            // 登录失败，统一错误文案，不回显用户名/失败进度
            long remaining = Math.max(0, MAX_FAILED_ATTEMPTS - failedAttempts);
            Map<String, Object> info = buildLoginLimitInfo(failedAttempts, false, null);
            return ApiResponse.error(401, "用户名或密码错误", info);
        }
    }

    private boolean isLocked(String lockKey) {
        String lockedStatus = redisTemplate.opsForValue().get(lockKey);
        return lockedStatus != null && "true".equals(lockedStatus);
    }

    private long remainingLockSeconds(String lockKey, int defaultSeconds) {
        Long ttl = redisTemplate.getExpire(lockKey, TimeUnit.SECONDS);
        return (ttl != null && ttl > 0) ? ttl : defaultSeconds;
    }

    private Map<String, Object> buildLoginLimitInfo(Long failedAttempts, boolean locked, Long lockSeconds) {
        Map<String, Object> info = new HashMap<>();
        long fa = failedAttempts == null ? 0L : failedAttempts;
        info.put("failedAttempts", fa);
        info.put("maxFailedAttempts", MAX_FAILED_ATTEMPTS);
        info.put("remainingAttempts", Math.max(0, MAX_FAILED_ATTEMPTS - fa));
        info.put("locked", locked);
        if (lockSeconds != null && lockSeconds > 0) {
            info.put("lockSeconds", lockSeconds);
        }
        return info;
    }

    /** SHA-256 摘要用作 Redis key，避免用户输入直接拼进 key（防注入/超长） */
    private String sha256Hex(String input) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(input.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : hash) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (Exception e) {
            // SHA-256 必然存在；兜底用 hashCode 保证登录链路可用
            return Integer.toHexString(input.hashCode());
        }
    }

    /**
     * 刷新token：查库校验账号仍有效，并按库中当前角色签发（降权/禁用立即生效）
     */
    @PostMapping("/refresh")
    public ApiResponse<Map<String, Object>> refreshToken(HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return ApiResponse.error(401, "Missing or invalid authorization header");
        }

        String token = authHeader.substring(7);

        try {
            if (!jwtUtil.validateToken(token)) {
                return ApiResponse.error(401, "Token refresh failed");
            }
            Integer userId = jwtUtil.getUserIdFromToken(token);
            WafUser user = (userId == null) ? null : userService.findById(userId);
            if (user == null || !"active".equalsIgnoreCase(String.valueOf(user.getStatus()))) {
                return ApiResponse.error(401, "账号不存在或已被禁用");
            }
            String newToken = jwtUtil.generateToken(user.getUsername(), user.getRole(), user.getUserId());
            Map<String, Object> result = new HashMap<>();
            result.put("token", newToken);
            return ApiResponse.success(result);
        } catch (Exception e) {
            // 不回显异常细节
            return ApiResponse.error(401, "Token refresh failed");
        }
    }
}
