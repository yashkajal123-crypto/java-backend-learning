package com.codingShuffle.Springboot0to100.module3_HospitalManagementSystem.entity.type;

// [L5] Stored as text in the DB because Patient uses @Enumerated(EnumType.STRING).
public enum BloodGroupType {
    A_POSITIVE,
    A_NEGATIVE,
    B_POSITIVE,
    B_NEGATIVE,
    AB_POSITIVE,
    AB_NEGATIVE,
    O_POSITIVE,
    O_NEGATIVE
}
