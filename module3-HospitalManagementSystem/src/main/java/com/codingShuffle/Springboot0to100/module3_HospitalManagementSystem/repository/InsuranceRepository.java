package com.codingShuffle.Springboot0to100.module3_HospitalManagementSystem.repository;

import com.codingShuffle.Springboot0to100.module3_HospitalManagementSystem.entity.Insurance;
import org.springframework.data.jpa.repository.JpaRepository;

// [L7] Repository for Insurance. Insurance is never saved through it in L8/L9:
//      it is saved by CASCADE from Patient (CascadeType.ALL) - that is the point of the cascade demo.
public interface InsuranceRepository extends JpaRepository<Insurance, Long> {
}