package com.codingShuffle.Springboot0to100.module3_HospitalManagementSystem.service;

import com.codingShuffle.Springboot0to100.module3_HospitalManagementSystem.entity.Patient;
import com.codingShuffle.Springboot0to100.module3_HospitalManagementSystem.repository.PatientRepository;
import jakarta.transaction.Transactional;      // works in Spring; Spring's own is
// org.springframework.transaction.annotation.Transactional
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

// @RequiredArgsConstructor -> constructor for the final field below = constructor injection (no @Autowired needed).
@Service
@RequiredArgsConstructor
public class PatientService {

    private final PatientRepository patientRepository ;

    // [L6] PERSISTENCE CONTEXT DEMO
    // @Transactional -> Spring's proxy begins a transaction before this method and commits after it.
    // One transaction = one persistence context (Hibernate's first-level cache + change tracker).
    // Every entity loaded inside it is MANAGED: tracked, one Java object per DB row,
    // and any change is saved automatically at commit (dirty checking) - no repository.save() needed.
    @Transactional
    public void testPatientTransaction(){


        // 1st findById -> cache miss -> SQL: select ... from patient where id=1
        // p1 is now MANAGED; Hibernate keeps a snapshot of its values for dirty checking.
        Patient p1 = patientRepository.findById(1L).orElseThrow() ;

        // 2nd findById, same id, same transaction -> cache hit -> NO SQL.
        // Returns the SAME object that is already in the persistence context.
        Patient p2 = patientRepository.findById(1L).orElseThrow() ;

        System.out.println(p1 +" " + p2 );        // same data printed twice (Lombok @ToString)

        // == compares references (same object?), not data.
        // with @Transactional    -> true  (one persistence context, one object per row)
        // without @Transactional -> false (each findById runs in its own short transaction,
        //                                  so 2 SELECTs and 2 different objects)
        System.out.println(p1==p2);


        // Only the Java object changes here - no SQL yet. p1 is now "dirty".
        // When the method returns: commit -> flush -> Hibernate compares p1 with its snapshot,
        // finds the changed name and runs: update patient set ..., name=? where id=?
        // Without @Transactional p1 would already be DETACHED here, so this change would never be saved.
        p1.setName("Random Name");
    }   // transaction commits here; persistence context closes; p1 becomes DETACHED




    // [L8] CASCADE REMOVE DEMO - we delete only the patient, but its insurance and appointments go too.
    //   Why: Patient.insurance and Patient.appointmentSet have cascade = CascadeType.ALL (includes REMOVE),
    //        so deleting the PARENT deletes its CHILDREN.
    //   Order Hibernate uses so no foreign key breaks:
    //        DELETE appointments (they point to the patient) -> DELETE patient -> DELETE insurance
    //        (the patient pointed to the insurance, so it goes after the patient).
    //   Why findById(...).orElseThrow() first: since Spring Data 3, deleteById() silently does nothing
    //        for a missing id, so this line makes a wrong id fail loudly instead.
    //   Why @Transactional: findById + deleteById share ONE persistence context (the second lookup is a cache hit)
    //        and all the DELETEs commit together - or roll back together if one fails.
    @Transactional
    public void deletePatient(Long patientId) {

        patientRepository.findById(patientId).orElseThrow() ;
        patientRepository.deleteById(patientId);
    }

}