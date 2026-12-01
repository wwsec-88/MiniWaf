package org.example.miniwaf.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.example.miniwaf.model.entity.SysMenu;

import java.util.List;

@Mapper
public interface SysMenuMapper {
    int insert(SysMenu menu);
    int update(SysMenu menu);
    int deleteById(@Param("menuId") Integer menuId);
    SysMenu findById(@Param("menuId") Integer menuId);
    List<SysMenu> findAll();
    List<SysMenu> findByRoleId(@Param("roleId") Integer roleId);
    List<SysMenu> findByUserId(@Param("userId") Integer userId);
}






