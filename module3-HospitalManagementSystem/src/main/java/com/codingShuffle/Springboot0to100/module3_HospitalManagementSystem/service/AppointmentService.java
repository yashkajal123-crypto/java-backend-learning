package com.codingShuffle.Springboot0to100.module3_HospitalManagementSystem.service;


import com.codingShuffle.Springboot0to100.module3_HospitalManagementSystem.entity.Appointment;
import com.codingShuffle.Springboot0to100.module3_HospitalManagementSystem.entity.Doctor;
import com.codingShuffle.Springboot0to100.module3_HospitalManagementSystem.entity.Patient;
import com.codingShuffle.Springboot0to100.module3_HospitalManagementSystem.repository.AppointmentRepository;
import com.codingShuffle.Springboot0to100.module3_HospitalManagementSystem.repository.DoctorRepository;
import com.codingShuffle.Springboot0to100.module3_HospitalManagementSystem.repository.PatientRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

// [L8] Creates an appointment that links an existing Patient and an existing Doctor.
// REVIEW: @RequiredArgsConstructor does nothing here (no final fields) - injection works through @Autowired
//         on the fields. Cleaner: make the fields "private final" and drop the @Autowired lines
//         (constructor injection, like PatientService and InsuranceService).
@Service
@RequiredArgsConstructor
public class AppointmentService {

    @Autowired
    private PatientRepository patientRepository ;
    @Autowired
    private DoctorRepository doctorRepository ;
    @Autowired
    private AppointmentRepository appointmentRepository ;


    // [L8] @Transactional -> everything below runs in ONE transaction and ONE persistence context:
    //      either all of it commits, or if anything fails (e.g. orElseThrow on a wrong id) it all rolls back.
    @Transactional
    public Appointment  createNewAppointment(Appointment appointment ,Long patientId , Long doctorId ){

        // both are MANAGED now (loaded inside this transaction)
        Patient patient = patientRepository.findById(patientId).orElseThrow() ;
        Doctor doctor = doctorRepository.findById(doctorId).orElseThrow()  ;


        // Appointment is the OWNING side of both relationships, so setting these two fields
        // is what fills appointment.patient_id and appointment.doctor_id.
        appointment.setPatient(patient);
        appointment.setDoctor(doctor);

        // The appointment came from the test as a new object -> TRANSIENT (no id, unknown to Hibernate).
        // save() -> id is null -> persist() -> INSERT, and the appointment becomes MANAGED.
        // (Alternative: patient.getAppointmentSet().add(appointment) and let Patient's CascadeType.ALL
        //  insert it at commit - then you would not call save() here.)
        appointmentRepository.save(appointment) ;

        return appointment ;     // now has its generated id
    }
}
