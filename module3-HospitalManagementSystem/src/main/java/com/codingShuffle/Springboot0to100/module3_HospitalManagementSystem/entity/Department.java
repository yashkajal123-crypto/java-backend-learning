package com.codingShuffle.Springboot0to100.module3_HospitalManagementSystem.entity;


import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.util.HashSet;
import java.util.Set;

// =====================================================================================
// [L7] DEPARTMENT -> table "department" (+ join table "department_doctors")
//      Two UNIDIRECTIONAL relationships to Doctor (Doctor has no field pointing back here).
// =====================================================================================
@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Department {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    private String name;

    // [L7] Department (1) -> (1) Doctor as HEAD, unidirectional.
    //      FK column department.head_doctor_id (field name + "_id"); nullable = false -> every department
    //      must have a head doctor. Being one-to-one, one doctor can head only one department.
    // [L9] @OneToOne default fetch = EAGER -> loading a department also loads its head doctor.
    @OneToOne
    @JoinColumn(nullable = false)
    private Doctor headDoctor;


    // [L7] Department (many) <-> (many) Doctor, unidirectional: a department has many doctors,
    //      and a doctor can work in many departments.
    //      Many-to-many cannot be stored with one FK column, so Hibernate creates a JOIN TABLE:
    //        department_doctors(department_id, doctors_id)   <- owner entity + "_" + field name
    //      Department is the owner (no mappedBy). Use @JoinTable(...) if you want custom names.
    //      Set (not List) -> no duplicate doctor in the same department, and Hibernate handles Sets better here.
    // [L9] @ManyToMany default fetch = LAZY.
    @ManyToMany
    private Set<Doctor> doctors = new HashSet<>();


}
