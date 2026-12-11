package com.codingShuffle.Springboot0to100.module3_HospitalManagementSystem.dto;


import com.codingShuffle.Springboot0to100.module3_HospitalManagementSystem.entity.type.BloodGroupType;
import lombok.Data;

// [L5] DTO for an aggregate (report) query: GROUP BY blood group + COUNT.
// "count" is NOT a field of Patient - the database computes it and JPQL passes it to the constructor.
// Constructor (from @Data, final fields): BloodGroupStats(BloodGroupType, Long)
//   - matched by POSITION and TYPE, so the name bloodGroupType (vs entity's bloodGroup) does not matter
//   - must be Long, because COUNT() returns Long in JPQL
@Data
public class BloodGroupStats {

    private final BloodGroupType bloodGroupType ;
    private final Long count ;
}
