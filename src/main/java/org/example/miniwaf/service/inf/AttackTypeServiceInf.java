package org.example.miniwaf.service.inf;

import org.example.miniwaf.model.entity.AttackType;

import java.util.List;

public interface AttackTypeServiceInf {
    List<AttackType> getAttackTypeLists();
    public void addAttackType(AttackType attackType);
    AttackType getAttackTypeById(int id);

    public void deleteAttackType(int id);

    public void updateAttackType(AttackType attackType);
}
