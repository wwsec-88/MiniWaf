package org.example.miniwaf.model.entity;

import lombok.Data;

@Data
public class AttackType {
    private Integer attackTypesId;
    private String attackName;
    private String attackDsp;
}