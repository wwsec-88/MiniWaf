package org.example.miniwaf.model.entity;

import lombok.Data;

@Data
public class SysRole {
    private Integer roleId;
    private String roleName;
    private String roleKey; // 如 admin、ops、auditor
    private Integer status; // 1 启用 0 停用
    private String remark;
    private Integer sort;
    private Long createdAt;
    private Long updatedAt;
}






