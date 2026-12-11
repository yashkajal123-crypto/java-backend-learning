package com.codingShuffle.Springboot0to100.module3_HospitalManagementSystem.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;

// =====================================================================================
// [L7] INSURANCE -> table "insurance"   (CHILD of Patient in the data domain)
// =====================================================================================
@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder   // [L8] lets the test build a transient Insurance: Insurance.builder().provider(..).build()
@ToString  // not a standard practice on entities - used only because we print results in tests
public class Insurance {


    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id ;


    @Column(nullable = false, unique = true, length = 50)    // policy numbers are unique
    private String policyNumber;

    @Column(nullable = false, length = 100)
    private String provider;

    @Column(nullable = false)
    private LocalDate validUntil;

    @CreationTimestamp                                        // set by Hibernate on INSERT
    @Column(nullable = false, updatable = false)              // never changed by UPDATE
    private LocalDateTime createdAt;



    // [L7] Insurance (1) <-> (1) Patient - the BIDIRECTIONAL side of the one-to-one.
    //      mappedBy = "insurance" -> Insurance is the INVERSE side: no FK column in the insurance table;
    //      the FK is patient.patient_insurance, owned by Patient.insurance.
    //      Only the owning side is written to the DB, so insurance.setPatient(p) alone saves nothing -
    //      patient.setInsurance(i) is the call that matters.
    // [L9] @OneToOne default fetch = EAGER (left as is here).
    // @ToString.Exclude -> prevents infinite recursion (StackOverflowError) between bidirectional entities
    // (Patient.toString() -> Insurance.toString() -> Patient.toString()) and avoids triggering extra lazy DB queries.
    @OneToOne(mappedBy = "insurance")
    @ToString.Exclude
    private Patient patient ;

}
