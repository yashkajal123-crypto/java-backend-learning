package com.codingShuffle.Springboot0to100.module3_HospitalManagementSystem.repository;

import com.codingShuffle.Springboot0to100.module3_HospitalManagementSystem.entity.Department;
import org.springframework.data.jpa.repository.JpaRepository;

// [L7] Repository for Department. No custom methods yet - the inherited ones
//      (save, findById, findAll, deleteById, ...) are enough so far.
public interface DepartmentRepository extends JpaRepository<Department, Long> {
}