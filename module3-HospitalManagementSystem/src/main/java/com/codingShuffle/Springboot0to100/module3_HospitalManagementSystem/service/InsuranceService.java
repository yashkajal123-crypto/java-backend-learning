package com.codingShuffle.Springboot0to100.module3_HospitalManagementSystem.service;


import com.codingShuffle.Springboot0to100.module3_HospitalManagementSystem.entity.Insurance;
import com.codingShuffle.Springboot0to100.module3_HospitalManagementSystem.entity.Patient;
import com.codingShuffle.Springboot0to100.module3_HospitalManagementSystem.repository.InsuranceRepository;
import com.codingShuffle.Springboot0to100.module3_HospitalManagementSystem.repository.PatientRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

// [L8] Create / update / remove an insurance THROUGH its parent (Patient).
//      Notice: insuranceRepository is never called - cascade + dirty checking do the work.
// [L9] removeInsuranceOfAPatient() is the orphanRemoval demo.
@Service
@RequiredArgsConstructor
public class InsuranceService {

    private final InsuranceRepository insuranceRepository ;
    private final PatientRepository patientRepository ;


    // -------------------------------------------------------------------------------------
    // [L8] CREATE: assign a new insurance to an existing patient
    // -------------------------------------------------------------------------------------
    // @Transactional -> Spring's proxy opens ONE transaction for this method, and with it ONE persistence
    //   context (Hibernate's in-memory workspace). Everything loaded here stays MANAGED until commit.
    @Transactional
    public Insurance assignInsuranceToPatient(Insurance insurance , Long patientId ) {

        Patient patient = patientRepository.findById(patientId).orElseThrow() ;   // MANAGED

        // patient = MANAGED, insurance = TRANSIENT (built in the test, no id).
        // Linking a managed entity to a transient one is only allowed because Patient.insurance has
        // CascadeType.ALL: at commit Hibernate PERSISTs the insurance first. Without the cascade the flush
        // fails with "object references an unsaved transient instance".
        patient.setInsurance(insurance);   // patient is now DIRTY -> dirty checking will UPDATE it at commit

        insurance.setPatient(patient);     // inverse side: not written to the DB, only keeps both Java objects in sync
        return insurance ;
    }
    // At commit: INSERT into insurance ...  then  UPDATE patient set patient_insurance=? where id=?
    // No save() call anywhere - cascade (PERSIST) + dirty checking did it.



    // -------------------------------------------------------------------------------------
    // [L8] UPDATE: replace the patient's insurance with a new one
    // -------------------------------------------------------------------------------------
    // Same steps as create. With orphanRemoval = true ([L9]) the OLD insurance is no longer referenced,
    // so at commit Hibernate: INSERTs the new insurance, UPDATEs the patient's FK, DELETEs the old insurance.
    @Transactional
    public Insurance updateInsuranceOfAPatient(Insurance insurance , Long patientId ) {
        Patient patient = patientRepository.findById(patientId).orElseThrow() ;

        patient.setInsurance(insurance);   // patient is dirty; old insurance becomes an orphan

        insurance.setPatient(patient);     // optional, keeps the bidirectional link consistent in Java
        return insurance ;
    }



    // -------------------------------------------------------------------------------------
    // [L9] REMOVE: orphanRemoval demo - the patient stays, the insurance row is deleted
    // -------------------------------------------------------------------------------------
    // setInsurance(null) unlinks the child. Because Patient.insurance has orphanRemoval = true, at commit:
    //   UPDATE patient set patient_insurance = null ...   and   DELETE from insurance where id = ?
    // With only CascadeType.REMOVE (no orphanRemoval) the FK would be cleared but the insurance row would
    // stay in the table as an orphan.
    @Transactional
    public Patient removeInsuranceOfAPatient( Long patientId ) {
        Patient patient = patientRepository.findById(patientId).orElseThrow() ;

        patient.setInsurance(null);   // patient is dirty; its insurance is now an orphan
        return patient ;
    }





}
