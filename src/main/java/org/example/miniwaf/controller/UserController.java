package org.example.miniwaf.controller;

import org.example.miniwaf.model.dto.ApiResponse;
import org.example.miniwaf.model.entity.WafUser;
import org.example.miniwaf.service.impl.WafUserService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/user")
public class UserController {
    private final WafUserService userService;

    public UserController(WafUserService userService) {
        this.userService = userService;
    }

    @GetMapping("/lists")
    public ApiResponse<List<WafUser>> getUserList(@RequestAttribute(value = "role", required = false) String role) {
        if (!isAdmin(role)) {
            return ApiResponse.error(403, "无权限");
        }
        List<WafUser> users = userService.getAllUsers();
        // 清除密码字段
        users.forEach(user -> user.setPassword(null));
        return ApiResponse.success(users);
    }

    @PostMapping("/create")
    public ApiResponse<String> createUser(@RequestBody WafUser user,
                                         @RequestAttribute(value = "role", required = false) String role) {
        if (!isAdmin(role)) {
            return ApiResponse.error(403, "无权限");
        }
        if (user == null || user.getUsername() == null || user.getUsername().isEmpty()
                || user.getPassword() == null || user.getPassword().isEmpty()) {
            return ApiResponse.error(400, "用户名或密码不能为空");
        }
        if (!WafUserService.isStrongPassword(user.getPassword())) {
            return ApiResponse.error(400, "密码至少8位，且需包含字母/数字/特殊字符中至少两种");
        }
        if (userService.createUser(user)) {
            return ApiResponse.success("用户创建成功");
        }
        return ApiResponse.error("用户创建失败，用户名可能已存在");
    }

    @PostMapping("/update")
    public ApiResponse<String> updateUser(@RequestBody WafUser user,
                                         @RequestAttribute(value = "role", required = false) String role) {
        // 用户管理仅限 admin：防止低权限角色通过修改自身 role 提权为 admin
        if (!isAdmin(role)) {
            return ApiResponse.error(403, "无权限");
        }
        if (userService.updateUser(user)) {
            return ApiResponse.success("用户更新成功");
        }
        return ApiResponse.error("用户更新失败");
    }

    @PostMapping("/del")
    public ApiResponse<String> deleteUser(@RequestParam Integer userId,
                                        @RequestAttribute(value = "role", required = false) String role) {
        if (!isAdmin(role)) {
            return ApiResponse.error(403, "无权限");
        }
        if (userService.deleteUser(userId)) {
            return ApiResponse.success("用户删除成功");
        }
        return ApiResponse.error("用户删除失败");
    }

    @PostMapping("/change-password")
    public ApiResponse<String> changePassword(@RequestBody Map<String, String> request,
                                              @RequestAttribute(value = "userId", required = false) Integer userId) {
        String oldPassword = request.get("oldPassword");
        String newPassword = request.get("newPassword");
        if (isBlank(oldPassword) || isBlank(newPassword)) {
            return ApiResponse.error("密码不能为空");
        }
        if (!WafUserService.isStrongPassword(newPassword)) {
            return ApiResponse.error("新密码至少8位，且需包含字母/数字/特殊字符中至少两种");
        }
        if (userService.changePassword(userId, oldPassword, newPassword)) {
            return ApiResponse.success("密码修改成功");
        }
        return ApiResponse.error("密码修改失败，请检查原密码是否正确");
    }

    @PostMapping("/admin-change-password")
    public ApiResponse<String> adminChangePassword(@RequestBody Map<String, String> request,
                                                   @RequestAttribute(value = "role", required = false) String role) {
        if (!isAdmin(role)) {
            return ApiResponse.error(403, "无权限");
        }
        Integer userId;
        try {
            userId = Integer.valueOf(request.get("userId"));
        } catch (Exception e) {
            return ApiResponse.error(400, "参数错误");
        }
        String newPassword = request.get("newPassword");
        if (isBlank(newPassword)) {
            return ApiResponse.error("密码不能为空");
        }
        if (!WafUserService.isStrongPassword(newPassword)) {
            return ApiResponse.error("新密码至少8位，且需包含字母/数字/特殊字符中至少两种");
        }
        // 提供了原密码则校验后修改；未提供则管理员直接强制重置
        String oldPassword = request.get("oldPassword");
        boolean ok;
        if (!isBlank(oldPassword)) {
            ok = userService.changePassword(userId, oldPassword, newPassword);
            if (!ok) {
                return ApiResponse.error("密码修改失败，请检查原密码是否正确");
            }
        } else {
            ok = userService.resetPassword(userId, newPassword);
        }
        return ok ? ApiResponse.success("密码修改成功") : ApiResponse.error("密码修改失败");
    }


    @GetMapping("/me")
    public ApiResponse<WafUser> me(@RequestAttribute(value = "userId", required = false) Integer userId) {
        WafUser user = null;
        if (userId != null) {
            user = userService.findById(userId);
        }
        if (user != null) {
            user.setPassword(null);
            return ApiResponse.success(user);
        }
        return ApiResponse.error(401, "未授权访问");
    }

    private boolean isAdmin(String role) {
        return "admin".equalsIgnoreCase(String.valueOf(role));
    }

    private boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }
}
