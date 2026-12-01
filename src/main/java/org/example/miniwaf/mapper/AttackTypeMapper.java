package org.example.miniwaf.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.example.miniwaf.model.entity.AttackType;

import java.util.List;

@Mapper
public interface AttackTypeMapper {

    List<AttackType> getAttackTypeLists();

    AttackType getAttackTypeById(@Param("attackTypesId") int attackTypesId);

    int addAttackType(AttackType attackType);

    int updateAttackType(AttackType attackType);

    int deleteAttackType(@Param("attackTypesId") int attackTypesId);
}

