package org.example.miniwaf.filter;

import org.example.miniwaf.model.entity.SysMenu;
import org.example.miniwaf.model.entity.WafUser;
import org.example.miniwaf.service.impl.RbacService;
import org.example.miniwaf.service.impl.WafUserService;
import org.example.miniwaf.util.JwtUtil;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

/**
 * JWT认证与授权过滤器（拦截 /api/**，排除显式放行路径）
 *
 * 安全要点：
 * 1. 路径经容器规范化（解码、去路径参数 ;xxx、归一化 ..），防止 /api;/xxx、/api%3b/xxx、/a/../api/xxx 绕过；
 * 2. 每请求实时校验用户存在且 active（禁用/删除/降权立即生效）；
 * 3. 非 admin 默认拒绝，仅放行自助接口，其余需 RBAC F 菜单按路径段精确授权。
 */
@Component
@Order(1)  // 控制过滤器顺序，数字越小越先执行
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;
    private final RbacService rbacService;
    private final WafUserService userService;

    // 不需要认证的路径（精确匹配）
    private static final List<String> EXCLUDED_PATHS = Arrays.asList(
            "/api/auth/login"
    );

    // 未命中 RBAC 权限时，普通用户可访问的自助接口白名单（默认拒绝其余接口）
    private static final List<String> USER_FALLBACK_ALLOWED = Arrays.asList(
            "/api/auth/refresh",
            "/api/rbac/routes",
            "/api/rbac/perms",
            "/api/user/me",
            "/api/user/change-password",
            "/api/rule/counts"
    );

    public JwtAuthenticationFilter(JwtUtil jwtUtil, RbacService rbacService, WafUserService userService) {
        this.jwtUtil = jwtUtil;
        this.rbacService = rbacService;
        this.userService = userService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        String path = resolvePath(request);

        // 只拦需要认证的 /api/**，其他请求直接放行
        if (!path.startsWith("/api/") || isExcludedPath(path)) {
            filterChain.doFilter(request, response);
            return;
        }

        String authHeader = request.getHeader("Authorization");
        String token = null;

        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            token = authHeader.substring(7);
        }

        if (token == null) {
            sendResponse(response, "Missing authentication token", 401);
            return;
        }

        try {
            if (!jwtUtil.validateToken(token)) {
                sendResponse(response, "Invalid or expired token", 401);
                return;
            }

            Integer userId = jwtUtil.getUserIdFromToken(token);

            // 实时校验账号状态与角色：被禁用/删除/降权的 token 立即失效
            WafUser user = (userId == null) ? null : userService.findById(userId);
            if (user == null || !"active".equalsIgnoreCase(String.valueOf(user.getStatus()))) {
                sendResponse(response, "账号不存在或已被禁用", 401);
                return;
            }

            String username = user.getUsername();
            String role = user.getRole();
            String[] roles = role == null ? new String[]{} : new String[]{role};

            request.setAttribute("username", username);
            request.setAttribute("role", role);
            request.setAttribute("roles", roles);
            request.setAttribute("userId", user.getUserId());

            // RBAC 权限校验：非 admin 用户按角色-菜单(F, path 为 API 前缀) 控制
            if (role == null || !"admin".equalsIgnoreCase(role)) {
                boolean allowed = false;
                try {
                    List<SysMenu> userMenus = rbacService.getUserMenus(user.getUserId());
                    for (SysMenu m : userMenus) {
                        if (m == null) continue;
                        if (!Objects.equals(m.getStatus(), 1)) continue;
                        if (!"F".equals(m.getMenuType())) continue;
                        String p = normalizeMenuPath(m.getPath());
                        if (p != null && !p.isEmpty() && pathMatches(path, p)) {
                            allowed = true;
                            break;
                        }
                    }
                } catch (Exception ignore) { /* fallback below */ }

                // 默认拒绝：未命中 F 权限时仅放行自助接口
                if (!allowed && !isUserFallbackAllowed(path)) {
                    sendResponse(response, "无访问权限", 403);
                    return;
                }
            }

        } catch (Exception e) {
            // 不回显异常细节，避免泄露 JWT 解析内部信息
            sendResponse(response, "Token validation failed", 401);
            return;
        }

        filterChain.doFilter(request, response);
    }

    /**
     * 获取容器规范化后的请求路径：
     * servletPath/pathInfo 由容器解码、去除路径参数(;xxx)并归一化 . 与 ..，
     * 与 Spring MVC 路由匹配所用路径一致。
     */
    private String resolvePath(HttpServletRequest request) {
        String p = request.getServletPath();
        if (request.getPathInfo() != null) {
            p = p + request.getPathInfo();
        }
        if (p == null || p.isEmpty()) {
            String uri = request.getRequestURI();
            String context = request.getContextPath();
            if (context != null && !context.isEmpty() && uri.startsWith(context)) {
                uri = uri.substring(context.length());
            }
            p = uri;
        }
        return p;
    }

    /** 路径段边界匹配：/api/user 只授权 /api/user 与 /api/user/**，不匹配 /api/userx */
    private boolean pathMatches(String path, String menuPath) {
        return path.equals(menuPath) || path.startsWith(menuPath + "/");
    }

    private String normalizeMenuPath(String p) {
        if (p == null) return null;
        p = p.trim();
        while (p.length() > 1 && p.endsWith("/")) {
            p = p.substring(0, p.length() - 1);
        }
        return p;
    }

    private boolean isExcludedPath(String path) {
        return EXCLUDED_PATHS.contains(path);
    }

    private boolean isUserFallbackAllowed(String path) {
        for (String allow : USER_FALLBACK_ALLOWED) {
            if (path.equals(allow) || path.startsWith(allow + "/")) {
                return true;
            }
        }
        return false;
    }

    private void sendResponse(HttpServletResponse response, String message, Integer code) throws IOException {
        response.setStatus(code);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write(String.format(
                "{\"code\":%d,\"message\":\"%s\",\"data\":null}", code, escapeJson(message)
        ));
    }

    private String escapeJson(String s) {
        if (s == null) return "";
        StringBuilder sb = new StringBuilder();
        for (char c : s.toCharArray()) {
            switch (c) {
                case '"': sb.append("\\\""); break;
                case '\\': sb.append("\\\\"); break;
                case '\n': sb.append("\\n"); break;
                case '\r': sb.append("\\r"); break;
                case '\t': sb.append("\\t"); break;
                default:
                    if (c < 0x20) {
                        sb.append(String.format("\\u%04x", (int) c));
                    } else {
                        sb.append(c);
                    }
            }
        }
        return sb.toString();
    }
}
