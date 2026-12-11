package com.codingShuffle.Springboot0to100.module3_HospitalManagementSystem;


import com.codingShuffle.Springboot0to100.module3_HospitalManagementSystem.dto.BloodGroupStats;
import com.codingShuffle.Springboot0to100.module3_HospitalManagementSystem.dto.CPatientInfo;
import com.codingShuffle.Springboot0to100.module3_HospitalManagementSystem.dto.IPatientInfo;
import com.codingShuffle.Springboot0to100.module3_HospitalManagementSystem.entity.Patient;
import com.codingShuffle.Springboot0to100.module3_HospitalManagementSystem.repository.PatientRepository;
import com.codingShuffle.Springboot0to100.module3_HospitalManagementSystem.service.PatientService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

// Patient tests, grown lecture by lecture: [L5] projections + @Modifying  [L6] persistence context
//                                          [L9] fetch types + N+1 problem
// @SpringBootTest loads the full application context and connects to the real Postgres DB.
// We call the repository directly from a test instead of building controller REST APIs.
// NOTE: no @Transactional on this class -> no automatic rollback; changes are committed.
@SpringBootTest
public class PatientServiceTest {

    @Autowired
    private PatientRepository patientRepository ;


    // [L6] Injected bean = Spring's proxy around PatientService - that proxy is what starts
    //      the @Transactional transaction when we call patientService.testPatientTransaction().
    @Autowired
    private  PatientService patientService ;




    @Test
    public void testPatient(){


        // [L5] WHY PROJECTION -> fetch only the columns we need from the DB, not the whole entity.



//        STEP 1 >>> built-in findAll() (from SimpleJpaRepository, behind JpaRepository)
//        -> loads EVERY column of every patient as managed entities. Wasteful if we need only 2-3 columns.
//        This is the problem projections solve.
//        List<Patient>  patientList = patientRepository.findAll() ;



//        // STEP 2 >>> INTERFACE projection
//        // We write the JPQL ourselves in @Query; the ALIASES (as id, as name, as email)
//        // are matched to IPatientInfo's getters. Spring Data returns PROXY objects implementing the interface.
//        // Proxies have only getters (read-only) and no useful toString() -> printing p shows the proxy,
//        // so use p.getId(), p.getName(), p.getEmail() to see the values.
//        List<IPatientInfo> patientList = patientRepository.getAllPatientInfo() ;
//        for( IPatientInfo p : patientList ) {
//            System.out.println(p);
//        }


        // DIFFERENCE between STEP 2 and STEP 3 -> proxy vs real object:
        //   STEP 2 (interface) -> Spring-made proxy, values mapped by alias name.
        //   STEP 3 (class DTO) -> real object made by its constructor, args matched by position + type,
        //                         with Lombok toString/equals/hashCode.
        //   Both are read-only here (no setters: interface has none, DTO fields are final),
        //   and neither is tracked by Hibernate, so changing them never updates the DB.


//        // STEP 3 >>> CLASS-based DTO projection ("select new ...CPatientInfo(p.id, p.name)")
//        // prints e.g. CPatientInfo(id=1, name=Aarav Sharma)
//        List<CPatientInfo> patientList = patientRepository.getAllPatientInfoConcrete() ;
//        for( CPatientInfo p : patientList ) {
//            System.out.println(p);
//        }




        // STEP 4 >>> projection of a COMPUTED value: COUNT(p) is not a field in Patient or any entity,
        // the DB calculates it per blood group and JPQL passes it into the BloodGroupStats constructor.
        // Expected with data.sql (O_POSITIVE and A_POSITIVE tie at 2, so their order may swap):
        //   BloodGroupStats(bloodGroupType=O_POSITIVE, count=2)
        //   BloodGroupStats(bloodGroupType=A_POSITIVE, count=2)
        //   BloodGroupStats(bloodGroupType=AB_POSITIVE, count=1)
//        List<BloodGroupStats> patientList = patientRepository.getBloodGroupStats() ;
//        for( var  p : patientList ) {
//            System.out.println(p);
//        }



        // STEP 5 >>> UPDATE query with @Modifying + @Transactional (see PatientRepository)
        // Returns rows affected -> prints 1 (patient with id 1 renamed). 0 would mean no such id.
        // 1L = long literal, because the id parameter is a Long.
        // This change is COMMITTED (test is not @Transactional); data.sql restores it on next startup.
//        int rowsAffected = patientRepository.updatePatientNameWithId("yash kajal " ,1L) ;
//        System.out.println(rowsAffected);





        // CONCLUSION ->
        //   Projections: interface (proxy, alias -> getter), class DTO (real object, "select new"),
        //                computed values (GROUP BY + COUNT) - all select only the needed columns.
        //   @Modifying + @Transactional: needed for UPDATE/DELETE @Query methods.






        // [L6] TRANSIENT -> MANAGED demo (kept commented; later done through the service instead):
        //   new Patient()           -> TRANSIENT: plain Java object, no id, Hibernate does not know it.
        //   patientRepository.save() -> id is null, so Spring Data calls entityManager.persist()
        //                              -> INSERT, Postgres IDENTITY gives the next id (6), entity becomes MANAGED.
//        Patient patient = new Patient();
//        patientRepository.save(patient) ;


        // [L6] PERSISTENCE CONTEXT demo: one SELECT, p1 == p2 is true, and an automatic UPDATE at commit.
        // The test class is NOT @Transactional, so the service's transaction COMMITS:
        // patient 1 is really renamed to "Random Name" (until ddl-auto=create resets the table on next startup).
//        patientService.testPatientTransaction() ;






        // =================================================================================
        // [L9] FETCH TYPES + THE N+1 PROBLEM
        // =================================================================================
        // STEP 6 >>> the PROBLEM: findAll() with Patient.appointmentSet = EAGER
        //   Hibernate runs 1 query for all patients, then 1 more query PER patient for its appointments:
        //     select ... from patient                              (1 query,  N = 5 patients)
        //     select ... from appointment where patient_id=?        (N queries, one per patient)
        //   = N + 1 queries. With 10,000 patients that is 10,001 round trips to the database.
        //   And if the collection were LAZY instead, printing p here (outside any transaction) would throw
        //   LazyInitializationException, because the persistence context is already closed.
//        List<Patient> patientList = patientRepository.findAll() ;
//        for( var p: patientList) {
//            System.out.println(p);
//        }
//




        // STEP 7 >>> the SOLUTION: our own JPQL with LEFT JOIN FETCH (PatientRepository)
        //   ONE query returns patients + their appointments together; Hibernate fills appointmentSet from it.
        //   - no N extra queries
        //   - no LazyInitializationException, because the data is already loaded
        //   Best practice: keep the collection LAZY (default) and fetch-join only where you need the children.
        List<Patient> patientList = patientRepository.getAllPatientsWithAppointments() ;
        for( var p: patientList) {
            System.out.println(p);
        }

    }
}