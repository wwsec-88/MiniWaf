package org.example.miniwaf.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class WafUser {
    private Integer userId;
    private String username;
    // 只允许反序列化（请求体写入），任何接口响应都不会输出密码/哈希
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String password;
    private String email;
    private String role; // admin, user
    private String status; // active, inactive
    private Long lastLogin;
    private Long createdAt;
    private Long updatedAt;
}
