package org.example.miniwaf.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.example.miniwaf.model.entity.SysRole;

import java.util.List;

@Mapper
public interface SysRoleMapper {
    int insert(SysRole role);
    int update(SysRole role);
    int deleteById(@Param("roleId") Integer roleId);
    SysRole findById(@Param("roleId") Integer roleId);
    SysRole findByKey(@Param("roleKey") String roleKey);
    List<SysRole> findAll();
    List<SysRole> findByUserId(@Param("userId") Integer userId);
}






