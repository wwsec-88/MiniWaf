package org.example.miniwaf.service.impl;

import org.example.miniwaf.mapper.AttackTypeMapper;
import org.example.miniwaf.model.entity.AttackType;
import org.example.miniwaf.service.inf.AttackTypeServiceInf;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AttackTypeService implements AttackTypeServiceInf {

    private final AttackTypeMapper attackTypeMapper;

    public AttackTypeService(AttackTypeMapper attackTypeMapper) {
        this.attackTypeMapper = attackTypeMapper;
    }

    @Override
    public List<AttackType> getAttackTypeLists() {
        return attackTypeMapper.getAttackTypeLists();
    }

    @Override
    public AttackType getAttackTypeById(int id) {
        return attackTypeMapper.getAttackTypeById(id);
    }

    @Override
    public void addAttackType(AttackType attackType) {
        attackTypeMapper.addAttackType(attackType);
    }

    @Override
    public void updateAttackType(AttackType attackType) {
        attackTypeMapper.updateAttackType(attackType);
    }

    @Override
    public void deleteAttackType(int id) {
        attackTypeMapper.deleteAttackType(id);
    }
}
