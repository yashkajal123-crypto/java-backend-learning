package com.codingShuffle.Springboot0to100.module3_HospitalManagementSystem.dto;

import lombok.Data;

// [L5] Concrete DTO (a real POJO, not a proxy).
// @Data = getters + toString + equals/hashCode + @RequiredArgsConstructor.
// @RequiredArgsConstructor builds a constructor for every FINAL field:
//     CPatientInfo(Long id, String name)  <- called by JPQL "select new ...CPatientInfo(p.id, p.name)"
// final fields -> no setters are generated, so these objects are read-only too.
@Data
public class CPatientInfo {

    private final  Long id ;
    private final String name ;
}
