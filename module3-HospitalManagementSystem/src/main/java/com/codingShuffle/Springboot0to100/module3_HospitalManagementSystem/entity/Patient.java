package com.codingShuffle.Springboot0to100.module3_HospitalManagementSystem.entity;

import com.codingShuffle.Springboot0to100.module3_HospitalManagementSystem.entity.type.BloodGroupType;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.hibernate.action.internal.OrphanRemovalAction;   // REVIEW: unused (Hibernate internal class) - safe to delete
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

// =====================================================================================
// PATIENT  -> table "patient"  (the centre of the Hospital Management System ER model)
// Comments are tagged by lecture so you can see how this class grew:
//   [L5] basic entity + projections   [L6] persistence context
//   [L7] relationships (mappings)      [L8] cascading
//   [L9] orphanRemoval + fetch types + N+1 problem
// =====================================================================================
// [L5] Hibernate creates this table because ddl-auto=create.
//      A full entity = every column + tracked by Hibernate (dirty checking).
//      That is why we used PROJECTIONS (PatientRepository) when we only needed to READ a few columns.
@Entity
@ToString
@Getter
@Setter
public class Patient {

    // [L5] IDENTITY -> Postgres generates the id (identity column).
    //      data.sql inserts rows without an id, and later Java saves continue from 6 without clashing.
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    private LocalDate birthDate;          // column: birth_date

    private String email;

    private String gender;


    // [L5] STRING -> stores the enum NAME ('O_POSITIVE'), matching the values in data.sql.
    //      Default ORDINAL would store 0,1,2... and break if the enum order ever changes.
    @Enumerated(value = EnumType.STRING)
    private BloodGroupType bloodGroup ;        // column: blood_group -> Spring Boot's naming strategy turns camelCase into snake_case


    // [L5] @CreationTimestamp -> Hibernate sets the current time when JAVA saves a NEW Patient.
    @CreationTimestamp
    // updatable = false   -> Hibernate never includes this column in UPDATE statements.
    // columnDefinition    -> used only when Hibernate generates the table: gives the DB column a default,
    //                        so raw SQL inserts in data.sql (which skip created_at) still get a timestamp.
    @Column(updatable = false, columnDefinition = "TIMESTAMP DEFAULT CURRENT_TIMESTAMP")
    private LocalDateTime createdAt;



    // -------------------------------------------------------------------------------------
    // RELATIONSHIP 1: Patient (1) <-> (1) Insurance      one-to-one, BIDIRECTIONAL
    // -------------------------------------------------------------------------------------
    // [L7] OWNING side = Patient, because the foreign key lives in the PATIENT table:
    //        patient.patient_insurance  ->  insurance.id      (name set by @JoinColumn below)
    //      Inverse side = Insurance (it uses mappedBy = "insurance").
    //      unique = true -> a unique constraint on patient.patient_insurance,
    //      so one insurance row can belong to only ONE patient (that is what makes it one-to-one in the DB).
    //
    // [L8] CASCADE -> "what I do to the parent, do to the child".
    //      Patient is the PARENT in the data domain (an insurance means nothing without its patient),
    //      so cascade is written here. CascadeType.ALL = PERSIST, MERGE, REMOVE, REFRESH, DETACH.
    //        - patient.setInsurance(newInsurance) + commit -> new insurance is INSERTed automatically (PERSIST)
    //        - delete patient -> its insurance is DELETEd automatically (REMOVE)
    //
    // [L9] orphanRemoval = true (default is false)
    //        - patient.setInsurance(null) or replacing it with another insurance -> the old insurance row
    //          is no longer referenced by any parent = "orphan" -> Hibernate DELETEs it at flush.
    //        - CascadeType.REMOVE alone would only clear the FK and leave the insurance row behind.
    //
    // [L9] fetch = LAZY. Default for @OneToOne is EAGER: loading a patient would also load the insurance
    //      (a left join). LAZY gives a proxy instead and loads the insurance only when we call getInsurance().
    //
    // @ToString.Exclude -> printing a patient does not print (or lazily load) the insurance,
    //      and avoids Patient.toString() -> Insurance.toString() -> Patient.toString() ... recursion.
    @OneToOne(cascade = CascadeType.ALL , orphanRemoval = true , fetch = FetchType.LAZY)
    @JoinColumn( name = "patient_insurance" , unique = true )
    @ToString.Exclude
    private Insurance insurance ;




    // -------------------------------------------------------------------------------------
    // RELATIONSHIP 2: Patient (1) <-> (many) Appointment      one-to-many, BIDIRECTIONAL
    // -------------------------------------------------------------------------------------
    // [L7] Set because one patient has many appointments.
    //      mappedBy = "patient" -> Patient is the INVERSE side. The owner is Appointment, because the
    //      foreign key appointment.patient_id lives in the APPOINTMENT table. Hibernate writes the FK
    //      only from the owning side, so always set appointment.setPatient(...).
    //
    // [L8] Owning/inverse (JPA domain) is NOT the same as parent/child (data domain).
    //      Here Patient is the inverse side but still the PARENT: it decides what happens to its appointments.
    //      So cascade = ALL is written here, on the parent.
    //        - deletePatient(3L) -> Hibernate deletes patient 3's appointments first, then the patient
    //          (without the cascade the DELETE fails: appointment.patient_id still points to the patient).
    //
    // [L9] Default fetch for @OneToMany is LAZY. It was switched to EAGER to see the patient WITH its
    //      appointments when printing findAll() results -> Hibernate then runs 1 query for patients
    //      + 1 extra query per patient for its appointments = the N+1 problem.
    //      Fix used in this project: a custom JPQL query with "left join fetch"
    //      (PatientRepository.getAllPatientsWithAppointments) -> everything in ONE query.
    //      Best practice: keep this LAZY (the default) and use the join-fetch query when you need appointments;
    //      EAGER is still set here from the N+1 demo.
    //
    // ToString: appointments ARE printed with the patient (exclude is commented out). That is safe here
    //      because Appointment excludes its patient from toString, so there is no back-and-forth recursion.
    @OneToMany( mappedBy = "patient", cascade = CascadeType.ALL , fetch = FetchType.EAGER)
//    @ToString.Exclude
    private Set<Appointment> appointmentSet = new HashSet<>() ;


}
