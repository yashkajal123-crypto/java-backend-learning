
package com.codingShuffle.Springboot0to100.module3_HospitalManagementSystem.repository;

import com.codingShuffle.Springboot0to100.module3_HospitalManagementSystem.dto.BloodGroupStats;
import com.codingShuffle.Springboot0to100.module3_HospitalManagementSystem.dto.CPatientInfo;
import com.codingShuffle.Springboot0to100.module3_HospitalManagementSystem.dto.IPatientInfo;
import com.codingShuffle.Springboot0to100.module3_HospitalManagementSystem.entity.Patient;
import jakarta.transaction.Transactional;     // JTA version - works in Spring. Spring's own:
// org.springframework.transaction.annotation.Transactional (more options)
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

// [L5] @Repository is optional here: Spring Data detects interfaces extending JpaRepository automatically.
// JPQL rule: use ENTITY and FIELD names (Patient, p.bloodGroup), not table/column names (patient, blood_group).
@Repository
public interface PatientRepository extends JpaRepository<Patient, Long> {

    // ---------- [L5] PROJECTION 1: INTERFACE (proxy) ----------
    // Only 3 columns are selected in SQL: select p1_0.id, p1_0.name, p1_0.email from patient p1_0
    // Aliases (as id / as name / as email) MUST match the getter names in IPatientInfo.
    @Query("select  p.id as id , p.name as name , p.email as email from Patient p ")
    List<IPatientInfo> getAllPatientInfo() ;



    // ---------- [L5] PROJECTION 2: CLASS DTO (constructor expression) ----------
    // "select new" + FULLY QUALIFIED class name (JPQL does not know Java imports).
    // Hibernate calls new CPatientInfo(p.id, p.name) for every row -> real objects, not proxies.
    // Arguments are matched to the constructor by position and type: (Long, String).
    @Query("select new  com.codingShuffle.Springboot0to100.module3_HospitalManagementSystem.dto.CPatientInfo(p.id, p.name) " +
            "from Patient p")
    List<CPatientInfo> getAllPatientInfoConcrete() ;



    // ---------- [L5] PROJECTION 3: COMPUTED VALUE (aggregate) ----------
    // One row per blood group with the number of patients in it, highest count first.
    // COUNT(p) is not an entity field - the DB computes it and it goes into the DTO constructor.
    @Query("select new com.codingShuffle.Springboot0to100.module3_HospitalManagementSystem.dto.BloodGroupStats(p.bloodGroup, " +
            "COUNT(p)) from Patient p group by p.bloodGroup order by count(p) desc ")
    List<BloodGroupStats> getBloodGroupStats();



    // ---------- [L5] MODIFYING QUERY: bulk UPDATE ----------
    // @Modifying     -> tells Spring Data this @Query changes data (UPDATE/DELETE), so it runs
    //                   executeUpdate() and returns the number of rows affected (int).
    //                   Without it, Spring treats the query as a SELECT and it fails.
    // @Transactional -> an UPDATE/DELETE must run inside a transaction. Custom @Query methods get
    //                   NO transaction by default (only built-in methods like save() do),
    //                   otherwise: TransactionRequiredException.
    //                   This transaction COMMITS when the method returns.
    //
    // Test rollback (corrected note):
    //   Spring's test framework rolls back automatically ONLY when the TEST METHOD or TEST CLASS
    //   has @Transactional (e.g. @DataJpaTest, which is @Transactional by default).
    //   @Transactional here on the repository (or on a service method) does NOT roll back -
    //   so in PatientServiceTest the update is really committed. The table only looks reset because
    //   ddl-auto=create recreates it and data.sql reloads the rows on the next startup.
    //
    // Bulk JPQL updates skip the persistence context: an already-loaded Patient keeps its old name.
    // When that matters use @Modifying(clearAutomatically = true, flushAutomatically = true).
    // :name and :id are named parameters bound by @Param.
    @Transactional
    @Modifying
    @Query( " update Patient  p  set p.name =:name  where  p.id=:id ")
    int updatePatientNameWithId(@Param("name") String name , @Param("id") Long id ) ;



    // ---------- [L9] SOLVING THE N+1 PROBLEM: JOIN FETCH ----------
    // Problem: findAll() = 1 query for N patients, then Hibernate loads each patient's appointments
    //          separately (EAGER collection) = N more queries  ->  N+1 queries.
    // Fix: write the query ourselves and tell Hibernate to fetch the children in the SAME query:
    //      select p1_0.*, a1_0.* from patient p1_0 left join appointment a1_0 on p1_0.id = a1_0.patient_id
    //   "left join" -> patients WITHOUT appointments are still returned (inner join would drop them)
    //   "fetch"     -> fills p.appointmentSet from this result, so no extra query and no
    //                  LazyInitializationException later (works even if the collection is LAZY)
    // Hibernate 6+ removes the duplicate Patient rows the join creates, so no DISTINCT is needed.
    // Other fixes worth knowing: @EntityGraph(attributePaths = "appointmentSet"), @BatchSize.
    @Query( "select p from Patient p left join  fetch p.appointmentSet")
    List<Patient> getAllPatientsWithAppointments() ;

}

