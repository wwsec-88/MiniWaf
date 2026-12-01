package org.example.miniwaf.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.example.miniwaf.model.entity.WafUser;

import java.util.List;

@Mapper
public interface WafUserMapper {
    
    // 基本CRUD操作
    int insert(WafUser user);
    
    int update(WafUser user);

    int updatePassword(WafUser user);
    
    int deleteById(@Param("userId") Integer userId);
    
    WafUser findById(@Param("userId") Integer userId);
    
    WafUser findByUsername(@Param("username") String username);

    String findUserStatus(@Param("username") String username);
    
    WafUser findByEmail(@Param("email") String email);
    
    List<WafUser> findAll();
    
    List<WafUser> findByRole(@Param("role") String role);
    
    List<WafUser> findByStatus(@Param("status") String status);
    
    // 统计操作
    int countAll();
    
    int countByRole(@Param("role") String role);
    
    int countByStatus(@Param("status") String status);
    
    // 更新最后登录时间
    int updateLastLogin(@Param("userId") Integer userId);
}
