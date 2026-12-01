package org.example.miniwaf.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.example.miniwaf.model.entity.SysRoleMenu;

import java.util.List;

@Mapper
public interface SysRoleMenuMapper {
    int insert(SysRoleMenu rel);
    int delete(@Param("roleId") Integer roleId, @Param("menuId") Integer menuId);
    int deleteByRoleId(@Param("roleId") Integer roleId);
    List<Integer> findMenuIdsByRoleId(@Param("roleId") Integer roleId);
}






