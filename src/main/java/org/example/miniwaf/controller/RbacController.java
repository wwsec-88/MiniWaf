package org.example.miniwaf.controller;

import org.example.miniwaf.model.dto.ApiResponse;
import org.example.miniwaf.model.entity.SysMenu;
import org.example.miniwaf.model.entity.SysRole;
import org.example.miniwaf.service.impl.RbacService;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/rbac")
public class RbacController {
    private final RbacService rbacService;

    public RbacController(RbacService rbacService) {
        this.rbacService = rbacService;
    }

    // ------- 路由与权限（给前端） -------
    @GetMapping("/routes")
    public ApiResponse<List<Map<String, Object>>> routes(@RequestAttribute(value = "userId", required = false) Integer userId) {
        if (userId == null) { return ApiResponse.error(401, "未授权"); }
        List<Map<String, Object>> routes = rbacService.getUserRoutes(userId);
        return ApiResponse.success(routes);
    }

    @GetMapping("/perms")
    public ApiResponse<Set<String>> perms(@RequestAttribute(value = "userId", required = false) Integer userId) {
        if (userId == null) { return ApiResponse.error(401, "未授权"); }
        return ApiResponse.success(rbacService.getUserPerms(userId));
    }

    // ------- 角色管理 -------
    @GetMapping("/roles")
    public ApiResponse<List<SysRole>> roles(@RequestAttribute(value = "role", required = false) String role) {
        if (!"admin".equalsIgnoreCase(String.valueOf(role))) return ApiResponse.error(403, "无权限");
        return ApiResponse.success(rbacService.listRoles());
    }

    @PostMapping("/role/save")
    public ApiResponse<String> saveRole(@RequestAttribute(value = "role", required = false) String userRole,
                                        @RequestBody SysRole role) {
        if (!"admin".equalsIgnoreCase(String.valueOf(userRole))) return ApiResponse.error(403, "无权限");
        boolean ok = rbacService.saveRole(role);
        return ok ? ApiResponse.success("保存成功") : ApiResponse.error("保存失败");
    }

    @GetMapping("/role/delete")
    public ApiResponse<String> delRole(@RequestAttribute(value = "role", required = false) String userRole,
                                       @RequestParam Integer roleId) {
        if (!"admin".equalsIgnoreCase(String.valueOf(userRole))) return ApiResponse.error(403, "无权限");
        return rbacService.deleteRole(roleId) ? ApiResponse.success("删除成功") : ApiResponse.error("删除失败");
    }

    @GetMapping("/role/menus")
    public ApiResponse<List<Integer>> roleMenus(@RequestAttribute(value = "role", required = false) String userRole,
                                                @RequestParam Integer roleId) {
        if (!"admin".equalsIgnoreCase(String.valueOf(userRole))) return ApiResponse.error(403, "无权限");
        return ApiResponse.success(rbacService.getMenuIdsByRole(roleId));
    }

    @PostMapping("/role/set-menus")
    public ApiResponse<String> setRoleMenus(@RequestAttribute(value = "role", required = false) String userRole,
                                            @RequestBody Map<String, Object> req) {
        if (!"admin".equalsIgnoreCase(String.valueOf(userRole))) return ApiResponse.error(403, "无权限");
        Integer roleId = (Integer) req.get("roleId");
        @SuppressWarnings("unchecked")
        List<Integer> menuIds = (List<Integer>) req.getOrDefault("menuIds", Collections.emptyList());
        boolean ok = rbacService.setMenusForRole(roleId, menuIds);
        return ok ? ApiResponse.success("保存成功") : ApiResponse.error("保存失败");
    }

    // ------- 菜单管理 -------
    @GetMapping("/menus")
    public ApiResponse<List<SysMenu>> menus(@RequestAttribute(value = "role", required = false) String userRole,
                                            @RequestParam(value = "type", required = false) String type) {
        if (!"admin".equalsIgnoreCase(String.valueOf(userRole))) return ApiResponse.error(403, "无权限");
        List<SysMenu> list = rbacService.listMenus();
        if (type != null && !type.isEmpty()) {
            final String t = type.trim().toUpperCase();
            list = list.stream().filter(m -> t.equals(String.valueOf(m.getMenuType()).toUpperCase())).collect(java.util.stream.Collectors.toList());
        }
        return ApiResponse.success(list);
    }

    // 用于前端创建/编辑时选择父级菜单
    @GetMapping("/parents")
    public ApiResponse<List<SysMenu>> parents(@RequestAttribute(value = "role", required = false) String userRole,
                                              @RequestParam("type") String type) {
        if (!"admin".equalsIgnoreCase(String.valueOf(userRole))) return ApiResponse.error(403, "无权限");
        List<SysMenu> list = rbacService.listMenus();
        String t = type == null ? "" : type.trim().toUpperCase();
        List<SysMenu> filtered;
        if ("M".equals(t)) {
            // 目录父级只能是目录或根(0)；前端用 0 表示根
            filtered = list.stream().filter(m -> "M".equalsIgnoreCase(String.valueOf(m.getMenuType()))).collect(java.util.stream.Collectors.toList());
        } else if ("C".equals(t)) {
            // 菜单父级为目录
            filtered = list.stream().filter(m -> "M".equalsIgnoreCase(String.valueOf(m.getMenuType()))).collect(java.util.stream.Collectors.toList());
        } else if ("F".equals(t)) {
            // 接口父级为菜单或目录
            filtered = list.stream().filter(m -> {
                String mt = String.valueOf(m.getMenuType()).toUpperCase();
                return "C".equals(mt) || "M".equals(mt);
            }).collect(java.util.stream.Collectors.toList());
        } else {
            filtered = list;
        }
        return ApiResponse.success(filtered);
    }

    @PostMapping("/menu/save")
    public ApiResponse<String> saveMenu(@RequestAttribute(value = "role", required = false) String userRole,
                                        @RequestBody SysMenu menu) {
        if (!"admin".equalsIgnoreCase(String.valueOf(userRole))) return ApiResponse.error(403, "无权限");
        boolean ok = rbacService.saveMenu(menu);
        return ok ? ApiResponse.success("保存成功") : ApiResponse.error("保存失败");
    }

    @GetMapping("/menu/delete")
    public ApiResponse<String> delMenu(@RequestAttribute(value = "role", required = false) String userRole,
                                       @RequestParam Integer menuId) {
        if (!"admin".equalsIgnoreCase(String.valueOf(userRole))) return ApiResponse.error(403, "无权限");
        return rbacService.deleteMenu(menuId) ? ApiResponse.success("删除成功") : ApiResponse.error("删除失败");
    }

    // ------- 用户角色分配 -------
    @GetMapping("/user/roles")
    public ApiResponse<List<Integer>> userRoles(@RequestAttribute(value = "role", required = false) String userRole,
                                                @RequestParam Integer userId) {
        if (!"admin".equalsIgnoreCase(String.valueOf(userRole))) return ApiResponse.error(403, "无权限");
        return ApiResponse.success(rbacService.getRoleIdsByUser(userId));
    }

    @PostMapping("/user/set-roles")
    public ApiResponse<String> setUserRoles(@RequestAttribute(value = "role", required = false) String userRole,
                                            @RequestBody Map<String, Object> req) {
        if (!"admin".equalsIgnoreCase(String.valueOf(userRole))) return ApiResponse.error(403, "无权限");
        Integer userId = (Integer) req.get("userId");
        @SuppressWarnings("unchecked")
        List<Integer> roleIds = (List<Integer>) req.getOrDefault("roleIds", Collections.emptyList());
        boolean ok = rbacService.setRolesForUser(userId, roleIds);
        return ok ? ApiResponse.success("保存成功") : ApiResponse.error("保存失败");
    }
}


