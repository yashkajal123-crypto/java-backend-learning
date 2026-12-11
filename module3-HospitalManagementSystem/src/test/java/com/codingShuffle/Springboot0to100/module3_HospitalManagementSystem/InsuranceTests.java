package com.codingShuffle.Springboot0to100.module3_HospitalManagementSystem;


import com.codingShuffle.Springboot0to100.module3_HospitalManagementSystem.entity.Appointment;
import com.codingShuffle.Springboot0to100.module3_HospitalManagementSystem.entity.Insurance;
import com.codingShuffle.Springboot0to100.module3_HospitalManagementSystem.service.AppointmentService;
import com.codingShuffle.Springboot0to100.module3_HospitalManagementSystem.service.InsuranceService;
import com.codingShuffle.Springboot0to100.module3_HospitalManagementSystem.service.PatientService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDate;
import java.time.LocalDateTime;

// =====================================================================================
// [L8] RELATIONSHIP OPERATION TESTS (cascading)   +   [L9] orphanRemoval
// We call SERVICES (not repositories) because each service method is @Transactional:
// the whole operation runs in one persistence context and commits (or rolls back) as one unit.
// This class itself is NOT @Transactional -> every change below is really committed to Postgres
// (ddl-auto=create rebuilds the tables on the next startup).
// =====================================================================================
@SpringBootTest
public class InsuranceTests {


    @Autowired
    private InsuranceService insuranceService ;

    @Autowired
    private AppointmentService appointmentService ;

    @Autowired
    private PatientService patientService ;


    /*
     * =========================================================================================
     * [L9] CASCADE REMOVE vs. ORPHAN REMOVAL (Patient [Parent] -> Insurance [Child])
     * =========================================================================================
     *
     * 1. CascadeType.REMOVE (Parent Deletion)
     *    - Trigger: Deleting the parent entity -> e.g., patientService.deletePatient(1L);
     *    - Behavior: Hibernate automatically deletes the associated child (Insurance) ONLY when
     *      the entire parent (Patient) is deleted.
     *    - Use Case: Dependent records that make no sense if the parent ceases to exist
     *      (e.g., deleting a Patient removes their medical insurance, appointments, or profile).
     *    - Limitation: Setting patient.setInsurance(null) only unlinks the foreign key; the
     *      Insurance row stays in the database as an "orphan".
     *
     * 2. orphanRemoval = true (Child Disassociation / Unlinking)
     *    - Trigger: Unlinking/removing the child from the parent while keeping the parent alive
     *      -> e.g., insuranceService.removeInsuranceOfAPatient(1L); (sets patient.setInsurance(null))
     *      For a collection (@OneToMany): list.remove(child), clear(), or assigning a new collection.
     *    - Behavior: Hibernate detects the child no longer has a parent reference and executes
     *      a DELETE query on the Insurance table (at flush/commit), while keeping the Patient record intact.
     *    - Use Case: Exclusive child entities that cannot exist standalone without a parent
     *      (e.g., a Patient cancels/drops their insurance, or removing an item from a shopping cart).
     *    - Note: orphanRemoval = true ALSO triggers a delete if the parent itself is deleted.
     *
     * QUICK RULE OF THUMB:
     * - Deleting the PARENT deletes the CHILD  --> CascadeType.REMOVE
     * - Unlinking the CHILD deletes the CHILD  --> orphanRemoval = true
     * =========================================================================================
     */

    // [L8] CASCADE PERSIST: create an insurance through its patient   +   [L9] orphanRemoval
    @Test
    public void  testAssignInsuranceToPatient() {

        // builder -> a plain Java object: TRANSIENT (no id, Hibernate does not know it yet)
        Insurance insurance = Insurance.builder()
                .provider("HDFC ergo")
                .policyNumber("HDFC_23HG")
                .validUntil(LocalDate.of(2030, 1 , 1 ) )
                .build() ;

        // transaction 1: insurance is INSERTed by cascade, patient 1 gets patient_insurance = its id
        var updatedInsurance = insuranceService.assignInsuranceToPatient(insurance ,1L) ;
        System.out.println(updatedInsurance);     // id and createdAt are filled now


//        patientService.deletePatient(1L);          // [L8] CASCADE REMOVE: deletes patient 1 AND its insurance


        // [L9] transaction 2: unlink the insurance -> orphanRemoval DELETEs the insurance row,
        //      patient 1 stays with patient_insurance = null
        var patient = insuranceService.removeInsuranceOfAPatient(1L) ;
        System.out.println(patient);              // insurance is @ToString.Exclude, so it is not printed

    }


    // [L8] Create a child (appointment) for an existing patient + doctor, then show CASCADE REMOVE
    @Test
    public void testCreateAppointment(){

        // LocalDateTime.of(...) requires separate integer arguments: year, month, day, hour, minute
        Appointment appointment = Appointment.builder()
                .appointmentTime(LocalDateTime.of(2026, 12, 14, 14, 0))
                .reason("Cancer")
                .build() ;                         // TRANSIENT


        // patient 3 (Dishant) + doctor 2 (Dr. Sneha Kapoor) from data.sql -> INSERT into appointment
        var upodatedAppointment =  appointmentService.createNewAppointment( appointment , 3L , 2L ) ;
        System.out.println(upodatedAppointment);   // patient/doctor are @ToString.Exclude



        // Patient -> appointmentSet has CascadeType.ALL, so the appointment is deleted first, then the patient.
        // Without that cascade this would fail: appointment.patient_id still references patient 3.
        patientService.deletePatient(3L);

    }



    // CONCLUSION
    // - We tested two relationships (Patient-Insurance, Patient-Appointment) for create/update and delete.
    // - Owning/inverse (JPA domain: who holds the FK) does NOT decide parent/child (data domain: who depends on whom).
    // - Cascading is always written on the PARENT; the child just follows.
    //
    //   Insurance and Patient   -> parent = Patient | owning = Patient     (FK patient.patient_insurance)
    //                                               | inverse = Insurance  (mappedBy = "insurance")
    //
    //   Appointment and Patient -> parent = Patient | owning = Appointment (FK appointment.patient_id)
    //                                               | inverse = Patient    (mappedBy = "patient")

}
