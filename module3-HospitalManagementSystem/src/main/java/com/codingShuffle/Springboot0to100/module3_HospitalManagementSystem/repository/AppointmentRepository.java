package com.codingShuffle.Springboot0to100.module3_HospitalManagementSystem.repository;

import com.codingShuffle.Springboot0to100.module3_HospitalManagementSystem.entity.Appointment;
import org.springframework.data.jpa.repository.JpaRepository;

// [L7] One repository per entity. JpaRepository<Appointment, Long> = entity type + type of its @Id.
// [L8] Used by AppointmentService.createNewAppointment() -> save() INSERTs the new appointment.
public interface AppointmentRepository extends JpaRepository<Appointment, Long> {
}