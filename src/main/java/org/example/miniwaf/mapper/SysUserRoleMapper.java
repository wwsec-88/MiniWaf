package org.example.miniwaf.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.example.miniwaf.model.entity.SysUserRole;

import java.util.List;

@Mapper
public interface SysUserRoleMapper {
    int insert(SysUserRole rel);
    int delete(@Param("userId") Integer userId, @Param("roleId") Integer roleId);
    int deleteByUserId(@Param("userId") Integer userId);
    List<Integer> findRoleIdsByUserId(@Param("userId") Integer userId);
}






