package com.codingShuffle.Springboot0to100.module3_HospitalManagementSystem.repository;

import com.codingShuffle.Springboot0to100.module3_HospitalManagementSystem.entity.Doctor;
import org.springframework.data.jpa.repository.JpaRepository;

// [L7] Repository for Doctor. findById() is used by AppointmentService to attach a doctor to an appointment.
public interface DoctorRepository extends JpaRepository<Doctor, Long> {
}