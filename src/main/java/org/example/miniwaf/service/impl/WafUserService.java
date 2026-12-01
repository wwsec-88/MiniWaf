package org.example.miniwaf.service.impl;

import org.example.miniwaf.mapper.WafUserMapper;
import org.example.miniwaf.model.entity.WafUser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * WAF用户服务
 */
@Service
public class WafUserService {
    
    private static final Logger logger = LoggerFactory.getLogger(WafUserService.class);


    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    @Autowired
    private WafUserMapper wafUserMapper;



    /**
     * 根据用户名查找用户
     */
    public WafUser findByUsername(String username) {
        try {
            return wafUserMapper.findByUsername(username);
        } catch (Exception e) {
            logger.error("查找用户失败: username={}", username, e);
            return null;
        }
    }
    
    /**
     * 根据用户ID查找用户
     */
    public WafUser findById(Integer userId) {
        try {
            return wafUserMapper.findById(userId);
        } catch (Exception e) {
            logger.error("查找用户失败: userId={}", userId, e);
            return null;
        }
    }

    /**
     * 密码强度校验：至少 8 位，且包含字母/数字/特殊字符中至少两种（与前端规则一致）
     */
    public static boolean isStrongPassword(String pwd) {
        if (pwd == null || pwd.length() < 8) {
            return false;
        }
        boolean hasLetter = pwd.matches(".*[A-Za-z].*");
        boolean hasDigit = pwd.matches(".*\\d.*");
        boolean hasSpecial = pwd.matches(".*[^A-Za-z0-9].*");
        int kinds = (hasLetter ? 1 : 0) + (hasDigit ? 1 : 0) + (hasSpecial ? 1 : 0);
        return kinds >= 2;
    }

    /**
     * 创建用户
     */
    public boolean createUser(WafUser user) {
        try {
            if (!isStrongPassword(user.getPassword())) {
                return false;
            }
            long now = System.currentTimeMillis();
            user.setCreatedAt(now);
            user.setUpdatedAt(now);
            user.setPassword(passwordEncoder.encode(user.getPassword()));
            
            int result = wafUserMapper.insert(user);
            return result > 0;
        } catch (Exception e) {
            logger.error("创建用户失败", e);
            return false;
        }
    }
    
    /**
     * 更新用户
     */
    public boolean updateUser(WafUser user) {
        try {
            user.setUpdatedAt(System.currentTimeMillis());
            int result = wafUserMapper.update(user);
            return result > 0;
        } catch (Exception e) {
            logger.error("更新用户失败", e);
            return false;
        }
    }
    /**
     * 修改用户密码
     */
    public boolean updatePassword(WafUser user){
        try {
            user.setUpdatedAt(System.currentTimeMillis());
            int result = wafUserMapper.updatePassword(user);
            return result > 0;
        } catch (Exception e) {
            logger.error("密码修改失败", e);
            return false;
        }
    }
    /**
     * 删除用户
     */
    public boolean deleteUser(Integer userId) {
        try {
            int result = wafUserMapper.deleteById(userId);
            return result > 0;
        } catch (Exception e) {
            logger.error("删除用户失败: userId={}", userId, e);
            return false;
        }
    }
    
    /**
     * 获取所有用户
     */
    public List<WafUser> getAllUsers() {
        try {
            return wafUserMapper.findAll();
        } catch (Exception e) {
            logger.error("获取用户列表失败", e);
            return new ArrayList<>();
        }
    }
    
    /**
     * 更新最后登录时间
     */
    public boolean updateLastLogin(Integer userId) {
        try {
            int result = wafUserMapper.updateLastLogin(userId);
            return result > 0;
        } catch (Exception e) {
            logger.error("更新最后登录时间失败: userId={}", userId, e);
            return false;
        }
    }

    /**
     * 检查用户是否禁用
     */
    public boolean isUserStatus(String username) {
        String status = wafUserMapper.findUserStatus(username);
        return "active".equalsIgnoreCase(status);
    }
    /**
     * 检查用户名是否存在
     */
    public boolean isUsernameExists(String username) {
        WafUser user = findByUsername(username);
        return user != null;
    }
    
    /**
     * 检查邮箱是否存在
     */
    public boolean isEmailExists(String email) {
        try {
            WafUser user = wafUserMapper.findByEmail(email);
            return user != null;
        } catch (Exception e) {
            logger.error("检查邮箱是否存在失败: email={}", email, e);
            return false;
        }
    }

    public boolean changePassword(Integer userId, String oldPassword, String newPassword) {
        if (!isStrongPassword(newPassword)) {
            return false;
        }
        WafUser user = findById(userId);
        if (user != null && passwordEncoder.matches(oldPassword, user.getPassword())) {
            user.setPassword(passwordEncoder.encode(newPassword));
            return updatePassword(user);
        }
        return false;
    }

    /**
     * 管理员强制重置密码（不需要原密码）
     */
    public boolean resetPassword(Integer userId, String newPassword) {
        if (!isStrongPassword(newPassword)) {
            return false;
        }
        WafUser user = findById(userId);
        if (user == null) {
            return false;
        }
        user.setPassword(passwordEncoder.encode(newPassword));
        return updatePassword(user);
    }

    public WafUser login(String username, String password) {
        WafUser user = wafUserMapper.findByUsername(username);
        if (user != null
                && "active".equalsIgnoreCase(String.valueOf(user.getStatus()))
                && passwordEncoder.matches(password, user.getPassword())) {
            // 更新最后登录时间
            wafUserMapper.updateLastLogin(user.getUserId());
            return user;
        }
        return null;
    }

    public void createDefaultAdmin() {
        WafUser admin = wafUserMapper.findByUsername("admin");
        if (admin == null) {
            // 优先使用环境变量指定的初始密码；否则随机生成
            String envPwd = System.getenv("MINIWAF_ADMIN_PASSWORD");
            String rawPassword;
            if (envPwd != null && !envPwd.isEmpty() && isStrongPassword(envPwd)) {
                rawPassword = envPwd;
            } else {
                rawPassword = generateRandomPassword(16);
            }
            logger.info("未检测到 admin 用户，正在创建...");

            WafUser newAdmin = new WafUser();
            newAdmin.setUsername("admin");
            newAdmin.setPassword(rawPassword); // createUser 内部加密
            newAdmin.setEmail("admin@example.com");
            newAdmin.setRole("admin");
            newAdmin.setStatus("active");
            long now = System.currentTimeMillis();
            newAdmin.setCreatedAt(now);
            newAdmin.setUpdatedAt(now);

            if (createUser(newAdmin)) {
                // 初始密码只输出到控制台（不写入日志文件），避免日志泄露
                System.out.println("==========================================================");
                System.out.println("  admin 初始用户创建成功");
                System.out.println("  初始密码（仅显示一次，请立即登录后修改）: " + rawPassword);
                System.out.println("  可通过环境变量 MINIWAF_ADMIN_PASSWORD 预设初始密码");
                System.out.println("==========================================================");
                logger.info("admin 用户创建成功，初始密码已输出至控制台（未写入日志），请立即登录修改");
            } else {
                logger.error("admin 用户创建失败");
            }
        } else {
            logger.info("admin 用户已存在");
        }
    }

    // 生成随机密码
    private String generateRandomPassword(int length) {
        String upper = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
        String lower = "abcdefghijklmnopqrstuvwxyz";
        String digits = "0123456789";
        String special = "!@#$%&()[]{}?";

        String allChars = upper + lower + digits + special;
        SecureRandom random = new SecureRandom();

        StringBuilder password = new StringBuilder();

        // 确保至少有一个大写、小写、数字、特殊字符
        password.append(upper.charAt(random.nextInt(upper.length())));
        password.append(lower.charAt(random.nextInt(lower.length())));
        password.append(digits.charAt(random.nextInt(digits.length())));
        password.append(special.charAt(random.nextInt(special.length())));

        // 剩余随机填充
        for (int i = 4; i < length; i++) {
            password.append(allChars.charAt(random.nextInt(allChars.length())));
        }

        // 打乱顺序
        List<Character> chars = password.chars()
                .mapToObj(c -> (char) c)
                .collect(Collectors.toList());
        Collections.shuffle(chars, random);

        return chars.stream()
                .map(String::valueOf)
                .collect(Collectors.joining());
    }

}
