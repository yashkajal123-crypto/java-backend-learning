package com.codingShuffle.Springboot0to100.module3_HospitalManagementSystem.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.HashSet;
import java.util.Set;

// =====================================================================================
// [L7] DOCTOR -> table "doctor"   (3 doctors are seeded by data.sql for the relationship tests)
//      Related to: Appointment (one-to-many), Department (head doctor one-to-one, members many-to-many)
//      No @ToString here on purpose: Doctor is never printed, and a toString with collections
//      would load or recurse into appointments.
// =====================================================================================
@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Doctor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(length = 100)
    private String specialization;

    @Column(nullable = false, unique = true, length = 100)   // unique -> two doctors cannot share an email
    private String email;



    // [L7] Doctor (1) <-> (many) Appointment, bidirectional.
    //      mappedBy = "doctor" -> Doctor is the INVERSE side; the FK appointment.doctor_id is owned by Appointment.
    //      No column is created in the doctor table for this field - it is just the "other view" of the FK.
    // [L9] @OneToMany default fetch = LAZY, so loading a doctor does not load all its appointments.
    //      No cascade: deleting a doctor should not silently delete appointment history.
    @OneToMany(mappedBy = "doctor")            // in a bidirectional mapping -> doctor is the inverse side entity
    private Set<Appointment> appointments = new HashSet<>()  ;


}
