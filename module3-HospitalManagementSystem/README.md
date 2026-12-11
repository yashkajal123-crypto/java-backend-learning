# Module 3 — Hospital Management System (Spring Data JPA)

A learning project from my **Spring Boot 0 → 100** course (module 3). It models a small hospital database — patients, insurance, doctors, appointments and departments — and uses it to learn **Spring Data JPA and Hibernate** step by step.

There are **no controllers or REST APIs** in this module. Every concept is tried out directly from `@SpringBootTest` tests against a real PostgreSQL database, with `show-sql=true` so you can see every SQL statement Hibernate runs.

## Tech stack

| | |
|---|---|
| Language | Java 21 |
| Framework | Spring Boot 4.2.0 (Spring Data JPA, Hibernate) |
| Database | PostgreSQL (`hospitalDB`) |
| Build | Maven (wrapper included: `mvnw`) |
| Other | Lombok, JUnit 5 |

The `pom.xml` also contains web, validation and security starters. They are not used in this module yet.

## ER diagram

```mermaid
erDiagram
    PATIENT |o--o| INSURANCE : "patient_insurance (FK in patient)"
    PATIENT ||--o{ APPOINTMENT : "patient_id (FK in appointment)"
    DOCTOR  ||--o{ APPOINTMENT : "doctor_id (FK in appointment)"
    DOCTOR  ||--o| DEPARTMENT  : "head_doctor_id (FK in department)"
    DEPARTMENT }o--o{ DOCTOR   : "join table department_doctors"

    PATIENT {
        bigint id PK
        varchar name
        date birth_date
        varchar email
        varchar gender
        varchar blood_group
        timestamp created_at
        bigint patient_insurance FK
    }
    INSURANCE {
        bigint id PK
        varchar policy_number
        varchar provider
        date valid_until
        timestamp created_at
    }
    APPOINTMENT {
        bigint id PK
        timestamp appointment_time
        varchar reason
        bigint patient_id FK
        bigint doctor_id FK
    }
    DOCTOR {
        bigint id PK
        varchar name
        varchar specialization
        varchar email
    }
    DEPARTMENT {
        bigint id PK
        varchar name
        bigint head_doctor_id FK
    }
```

## Entities and relationships

| Relationship | Type | Owning side (holds the FK) | Inverse side | Parent (cascade on) | Fetch |
|---|---|---|---|---|---|
| Patient – Insurance | One-to-one, bidirectional | `Patient.insurance` (`patient_insurance`) | `Insurance.patient` (`mappedBy`) | Patient: `ALL` + `orphanRemoval` | LAZY (set) |
| Patient – Appointment | One-to-many, bidirectional | `Appointment.patient` (`patient_id`) | `Patient.appointmentSet` (`mappedBy`) | Patient: `ALL` | EAGER (set for the N+1 demo) |
| Doctor – Appointment | One-to-many, bidirectional | `Appointment.doctor` (`doctor_id`) | `Doctor.appointments` (`mappedBy`) | none | LAZY |
| Department – Doctor (head) | One-to-one, unidirectional | `Department.headDoctor` (`head_doctor_id`) | — | none | EAGER (default) |
| Department – Doctor (members) | Many-to-many, unidirectional | `Department.doctors` (join table) | — | none | LAZY (default) |

## What each lecture added

| Lecture | Topic | Where to look |
|---|---|---|
| L5 | Projections (interface, class DTO, aggregate), `@Modifying` + `@Transactional` update query | `PatientRepository`, `dto/*`, `PatientServiceTest` steps 1–5 |
| L6 | Persistence context, first-level cache, dirty checking, entity lifecycle, EntityManager | `PatientService.testPatientTransaction()`, `PatientServiceTest` |
| L7 | ER diagram and all JPA mappings (`@OneToOne`, `@OneToMany`, `@ManyToOne`, `@ManyToMany`), owning vs inverse side | `entity/*`, `data.sql` (doctors) |
| L8 | Operations across relationships with cascading inside `@Transactional` services | `InsuranceService`, `AppointmentService`, `PatientService.deletePatient()`, `InsuranceTests` |
| L9 | `orphanRemoval`, fetch types (EAGER/LAZY defaults), the N+1 problem and the `JOIN FETCH` fix | `InsuranceService.removeInsuranceOfAPatient()`, `PatientRepository.getAllPatientsWithAppointments()`, `PatientServiceTest` steps 6–7 |

Comments in the code are tagged `[L5]` … `[L9]`, so you can see which lecture introduced each line.

## Project structure

```
src/main/java/.../module3_HospitalManagementSystem
├── entity/          Patient, Insurance, Appointment, Doctor, Department, type/BloodGroupType
├── dto/             IPatientInfo (interface projection), CPatientInfo, BloodGroupStats (class DTOs)
├── repository/      one JpaRepository per entity (custom JPQL in PatientRepository)
└── service/         PatientService, InsuranceService, AppointmentService (@Transactional)
src/main/resources
├── application.properties
└── data.sql         5 patients + 3 doctors loaded at startup
src/test/java/...
├── PatientServiceTest.java   projections, @Modifying, persistence context, N+1
└── InsuranceTests.java       cascading, orphanRemoval, relationship operations
```

## How to run

1. Install PostgreSQL and create the database:
   ```sql
   CREATE DATABASE "hospitalDB";
   ```
2. Set your username and password in `src/main/resources/application.properties`. Better: read the password from an environment variable:
   ```properties
   spring.datasource.password=${DB_PASSWORD}
   ```
3. Run the tests (each test prints the SQL Hibernate executes):
   ```bash
   ./mvnw test                          # all tests
   ./mvnw test -Dtest=InsuranceTests    # cascading + orphanRemoval
   ./mvnw test -Dtest=PatientServiceTest
   ```
   Or run a single test method from IntelliJ.

> **Note:** `spring.jpa.hibernate.ddl-auto=create` drops and recreates every table on startup, then `data.sql` reloads the seed rows. Data written by a test does not survive the next start. The tests are not `@Transactional`, so their changes are committed while the app is running.

## Key takeaways

- Use **projections** when you only read data; use **entities** when you will change and save it.
- Inside one transaction, an entity is **managed**: one object per row, and changes are saved at commit without `save()`.
- The **owning side** is the entity whose table holds the foreign key. Only changes made on the owning side are written to the database.
- Put **cascade** on the **parent** (the entity the child cannot live without), even when the parent is the inverse side.
- **orphanRemoval** deletes a child as soon as it is unlinked; **CascadeType.REMOVE** deletes it only when the parent is deleted.
- `...ToOne` relationships are **EAGER** by default and `...ToMany` relationships are **LAZY**. Keep them LAZY and use `JOIN FETCH` (or `@EntityGraph`) when you need the children. This avoids the **N+1 problem**.
