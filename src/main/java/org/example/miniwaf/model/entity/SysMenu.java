package org.example.miniwaf.model.entity;

import lombok.Data;

@Data
public class SysMenu {
    private Integer menuId;
    private String menuName;
    private Integer parentId;
    private String path;       // 前端路由或后端API前缀
    private String component;  // 前端组件名
    private String perms;      // 权限标识
    private String menuType;   // M/C/F
    private Integer visible;   // 1可见 0隐藏
    private Integer status;    // 1启用 0停用
    private String icon;
    private Integer orderNum;
    private Long createdAt;
    private Long updatedAt;
}






