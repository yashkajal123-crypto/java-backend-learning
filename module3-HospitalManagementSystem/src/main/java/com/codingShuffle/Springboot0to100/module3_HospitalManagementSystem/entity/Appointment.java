package com.codingShuffle.Springboot0to100.module3_HospitalManagementSystem.entity;


import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

// =====================================================================================
// [L7] APPOINTMENT -> table "appointment"
//      Joins a Patient and a Doctor at a time: appointment(patient_id, doctor_id, appointment_time, reason)
//      Appointment is the OWNING side of both relationships, because both foreign keys live in this table.
// =====================================================================================
@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder             // [L8] builder pattern: handy for creating test objects, e.g. Appointment.builder().reason(..).build()
@ToString          // @ToString on entities is risky (recursion, lazy loading) - used only because we print in tests;
                   // the relationship fields below are excluded for exactly that reason
public class Appointment {


    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private LocalDateTime appointmentTime;

    @Column(length = 500)
    private String reason;



    // -------------------------------------------------------------------------------------
    // Appointment (many) -> (1) Patient          many-to-one, OWNING side
    // -------------------------------------------------------------------------------------
    // [L7] @JoinColumn -> FK column appointment.patient_id (default name = field name + "_id").
    //      nullable = false -> every appointment must have a patient.
    //      The other side is Patient.appointmentSet (mappedBy = "patient") = inverse side.
    //
    // [L9] Default fetch for @ManyToOne is EAGER (rule: ...ToOne = EAGER, ...ToMany = LAZY).
    //      It is left EAGER here; we could write @ManyToOne(fetch = FetchType.LAZY).
    //      @ToString.Exclude stops Appointment.toString() -> Patient.toString() -> appointments -> ... recursion.
    @ManyToOne// Appointment is owning side entity in this bidirectional relationship defined
    @JoinColumn( nullable = false )
    @ToString.Exclude
    private Patient patient;


    // -------------------------------------------------------------------------------------
    // Appointment (many) -> (1) Doctor           many-to-one, OWNING side
    // -------------------------------------------------------------------------------------
    // [L7] FK column appointment.doctor_id. Inverse side = Doctor.appointments (mappedBy = "doctor").
    //
    // [L9] Changed from the default EAGER to LAZY: in getAllPatientsWithAppointments() we only want
    //      patients + appointments; EAGER would fire extra SELECTs for every doctor too (more of the N+1 problem).
    //      LAZY puts a proxy here and loads the doctor only if someone calls getDoctor().
    //      @ToString.Exclude matters here: touching a LAZY doctor outside a transaction (the tests are not @Transactional) can throw
    //      LazyInitializationException ("could not initialize proxy - no Session").
    @ManyToOne(fetch = FetchType.LAZY)                       // owning side entity is Appointment here
    @JoinColumn(nullable = false)
    @ToString.Exclude
    private Doctor doctor ;


}
