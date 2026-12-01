package org.example.miniwaf.service.impl;

import org.example.miniwaf.mapper.SysMenuMapper;
import org.example.miniwaf.mapper.SysRoleMapper;
import org.example.miniwaf.mapper.SysRoleMenuMapper;
import org.example.miniwaf.mapper.SysUserRoleMapper;
import org.example.miniwaf.model.entity.SysMenu;
import org.example.miniwaf.model.entity.SysRole;
import org.example.miniwaf.model.entity.SysRoleMenu;
import org.example.miniwaf.model.entity.SysUserRole;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class RbacService {
    private static final Logger logger = LoggerFactory.getLogger(RbacService.class);

    private final SysRoleMapper roleMapper;
    private final SysMenuMapper menuMapper;
    private final SysUserRoleMapper userRoleMapper;
    private final SysRoleMenuMapper roleMenuMapper;
    private final WafUserService wafUserService;

    public RbacService(SysRoleMapper roleMapper, SysMenuMapper menuMapper,
                       SysUserRoleMapper userRoleMapper, SysRoleMenuMapper roleMenuMapper,
                       WafUserService wafUserService) {
        this.roleMapper = roleMapper;
        this.menuMapper = menuMapper;
        this.userRoleMapper = userRoleMapper;
        this.roleMenuMapper = roleMenuMapper;
        this.wafUserService = wafUserService;
    }

    public List<SysRole> listRoles() {
        return roleMapper.findAll();
    }

    public boolean saveRole(SysRole role) {
        long now = System.currentTimeMillis();
        if (role.getRoleId() == null) {
            role.setCreatedAt(now);
            role.setUpdatedAt(now);
            return roleMapper.insert(role) > 0;
        } else {
            role.setUpdatedAt(now);
            return roleMapper.update(role) > 0;
        }
    }

    public boolean deleteRole(Integer roleId) {
        try {
            roleMenuMapper.deleteByRoleId(roleId);
            return roleMapper.deleteById(roleId) > 0;
        } catch (Exception e) {
            logger.error("删除角色失败", e);
            return false;
        }
    }

    public List<SysMenu> listMenus() {
        return menuMapper.findAll();
    }

    public boolean saveMenu(SysMenu menu) {
        long now = System.currentTimeMillis();
        if (menu.getMenuId() == null) {
            menu.setCreatedAt(now);
            menu.setUpdatedAt(now);
            return menuMapper.insert(menu) > 0;
        } else {
            menu.setUpdatedAt(now);
            return menuMapper.update(menu) > 0;
        }
    }

    public boolean deleteMenu(Integer menuId) {
        try {
            // 先删除角色绑定
            // 这里简单处理：由数据库外键/或批量删除角色菜单关系
            // 无 menuId 批量删除接口，交由数据库级联或忽略
            return menuMapper.deleteById(menuId) > 0;
        } catch (Exception e) {
            logger.error("删除菜单失败", e);
            return false;
        }
    }

    public List<Integer> getRoleIdsByUser(Integer userId) {
        return userRoleMapper.findRoleIdsByUserId(userId);
    }

    public boolean setRolesForUser(Integer userId, List<Integer> roleIds) {
        try {
            userRoleMapper.deleteByUserId(userId);
            long now = System.currentTimeMillis();
            for (Integer rid : roleIds) {
                SysUserRole rel = new SysUserRole();
                rel.setUserId(userId);
                rel.setRoleId(rid);
                rel.setCreatedAt(now);
                userRoleMapper.insert(rel);
            }
            return true;
        } catch (Exception e) {
            logger.error("设置用户角色失败", e);
            return false;
        }
    }

    public List<Integer> getMenuIdsByRole(Integer roleId) {
        return roleMenuMapper.findMenuIdsByRoleId(roleId);
    }

    public boolean setMenusForRole(Integer roleId, List<Integer> menuIds) {
        try {
            roleMenuMapper.deleteByRoleId(roleId);
            long now = System.currentTimeMillis();
            for (Integer mid : menuIds) {
                SysRoleMenu rel = new SysRoleMenu();
                rel.setRoleId(roleId);
                rel.setMenuId(mid);
                rel.setCreatedAt(now);
                roleMenuMapper.insert(rel);
            }
            return true;
        } catch (Exception e) {
            logger.error("设置角色菜单失败", e);
            return false;
        }
    }

    public List<SysMenu> getUserMenus(Integer userId) {
        return menuMapper.findByUserId(userId);
    }

    public List<Map<String, Object>> getUserRoutes(Integer userId) {
        // 将 C(菜单)/M(目录) 构成前端可用树结构；若无菜单且为admin，回退默认内置菜单
        List<SysMenu> userMenus = getUserMenus(userId);
        List<SysMenu> menus = userMenus.stream()
                .filter(m -> Objects.equals(m.getStatus(), 1) && ("M".equals(m.getMenuType()) || "C".equals(m.getMenuType())))
                .sorted(Comparator.comparing(SysMenu::getParentId).thenComparing(SysMenu::getOrderNum, Comparator.nullsLast(Integer::compareTo)))
                .collect(Collectors.toList());

        if (menus.isEmpty()) {
            // 检查是否admin
            boolean isAdmin = false;
            try {
                List<SysRole> roles = roleMapper.findByUserId(userId);
                isAdmin = roles != null && roles.stream().anyMatch(r -> r != null && "admin".equalsIgnoreCase(String.valueOf(r.getRoleKey())));
            } catch (Exception ignore) {}
            if (!isAdmin) {
                try {
                    // 回退到用户表中的旧字段判断
                    org.example.miniwaf.model.entity.WafUser u = wafUserService.findById(userId);
                    isAdmin = (u != null && "admin".equalsIgnoreCase(String.valueOf(u.getRole())));
                } catch (Exception ignore) {}
            }

            if (isAdmin) {
                // 优先读取所有菜单
                List<SysMenu> allMenus = menuMapper.findAll();
                if (allMenus != null && !allMenus.isEmpty()) {
                    menus = allMenus.stream()
                            .filter(m -> Objects.equals(m.getStatus(), 1) && ("M".equals(m.getMenuType()) || "C".equals(m.getMenuType())))
                            .sorted(Comparator.comparing(SysMenu::getParentId).thenComparing(SysMenu::getOrderNum, Comparator.nullsLast(Integer::compareTo)))
                            .collect(Collectors.toList());
                } else {
                    // 最后兜底：返回内置默认路由（与前端现有组件匹配）
                    return buildDefaultAdminRoutes();
                }
            } else {
                return new ArrayList<>();
            }
        }

        return buildTreeRoutesFromMenus(menus);
    }

    private List<Map<String, Object>> buildTreeRoutesFromMenus(List<SysMenu> menus){
        Map<Integer, Map<String, Object>> idNode = new LinkedHashMap<>();
        List<Map<String, Object>> roots = new ArrayList<>();
        for (SysMenu m : menus) {
            Map<String, Object> node = new LinkedHashMap<>();
            node.put("menuId", m.getMenuId());
            node.put("name", m.getMenuName());
            node.put("path", m.getPath());
            node.put("component", m.getComponent());
            node.put("meta", Collections.singletonMap("title", m.getMenuName()));
            node.put("children", new ArrayList<Map<String, Object>>());
            idNode.put(m.getMenuId(), node);
        }
        for (SysMenu m : menus) {
            Map<String, Object> node = idNode.get(m.getMenuId());
            if (m.getParentId() == null || m.getParentId() == 0 || !idNode.containsKey(m.getParentId())) {
                roots.add(node);
            } else {
                List<Map<String, Object>> children = (List<Map<String, Object>>) idNode.get(m.getParentId()).get("children");
                children.add(node);
            }
        }
        return roots;
    }

    private List<Map<String, Object>> buildDefaultAdminRoutes(){
        List<Map<String, Object>> routes = new ArrayList<>();
        routes.add(route("/sites", "ViewSites", "站点管理"));
        Map<String, Object> rules = route("/rules", null, "规则管理");
        List<Map<String, Object>> rulesChildren = new ArrayList<>();
        rulesChildren.add(route("/rules/global", "ViewRulesGlobal", "全局规则"));
        rulesChildren.add(route("/rules/site", "ViewRulesSite", "站点规则"));
        rules.put("children", rulesChildren);
        routes.add(rules);
        routes.add(route("/acl", "ViewAcl", "IP 访问控制"));
        routes.add(route("/cc", "ViewCc", "CC 防护"));
        routes.add(route("/logs", "ViewLogs", "防护日志"));
        routes.add(route("/users", "ViewUsers", "用户管理"));
        Map<String, Object> system = route("/system", null, "系统管理");
        List<Map<String, Object>> sysChildren = new ArrayList<>();
        sysChildren.add(route("/system/roles", "ViewRoles", "角色管理"));
        sysChildren.add(route("/system/menus", "ViewMenus", "菜单管理"));
        system.put("children", sysChildren);
        routes.add(system);
        routes.add(route("/screen", "ViewBigscreen", "安全大屏"));
        return routes;
    }

    private Map<String, Object> route(String path, String component, String title){
        Map<String, Object> n = new LinkedHashMap<>();
        n.put("path", path);
        if (component != null) n.put("component", component);
        n.put("meta", Collections.singletonMap("title", title));
        return n;
    }

    public Set<String> getUserPerms(Integer userId) {
        return getUserMenus(userId).stream()
                .filter(m -> Objects.equals(m.getStatus(), 1) && "F".equals(m.getMenuType()) && m.getPerms() != null && !m.getPerms().isEmpty())
                .map(SysMenu::getPerms)
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }

    /**
     * 确保 admin 角色存在并绑定所有菜单，返回角色ID
     */
    public Integer ensureAdminRoleWithAllMenus() {
        SysRole role = roleMapper.findByKey("admin");
        long now = System.currentTimeMillis();
        if (role == null) {
            role = new SysRole();
            role.setRoleName("系统管理员");
            role.setRoleKey("admin");
            role.setStatus(1);
            role.setSort(1);
            role.setCreatedAt(now);
            role.setUpdatedAt(now);
            roleMapper.insert(role);
        }
        Integer roleId = role.getRoleId();
        // 绑定全部菜单
        List<SysMenu> menus = menuMapper.findAll();
        List<Integer> menuIds = menus.stream().map(SysMenu::getMenuId).collect(Collectors.toList());
        setMenusForRole(roleId, menuIds);
        return roleId;
    }
}


