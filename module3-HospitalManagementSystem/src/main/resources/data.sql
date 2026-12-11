
-- [L5] Runs at startup after Hibernate creates the tables.
-- Use snake_case COLUMN names (birth_date, blood_group), not Java field names.
-- id is skipped (IDENTITY generates 1..5); created_at is skipped (DB default CURRENT_TIMESTAMP fills it).
-- blood_group values must match BloodGroupType names, because the entity uses EnumType.STRING.

INSERT INTO patient (name, gender, birth_date, email, blood_group)
VALUES
    ('Aarav Sharma', 'MALE', '1990-05-10', 'aarav.sharma@example.com', 'O_POSITIVE'),
    ('Diya Patel', 'FEMALE', '1995-08-20', 'diya.patel@example.com', 'A_POSITIVE'),
    ('Dishant Verma', 'MALE', '1988-03-15', 'dishant.verma@example.com', 'A_POSITIVE'),
    ('Neha Iyer', 'FEMALE', '1992-12-01', 'neha.iyer@example.com', 'AB_POSITIVE'),
    ('Kabir Singh', 'MALE', '1993-07-11', 'kabir.singh@example.com', 'O_POSITIVE');


-- [L7] Doctors for the relationship tests (ids 1, 2, 3).
--      InsuranceTests.testCreateAppointment() books patient 3 with doctor 2.
--      Insurance, appointment and department rows are NOT seeded - the tests create them through the services.
INSERT INTO doctor (name, specialization, email)
VALUES
    ('Dr. Rakesh Mehta', 'Cardiology', 'rakesh.mehta@example.com'),
    ('Dr. Sneha Kapoor', 'Dermatology', 'sneha.kapoor@example.com'),
    ('Dr. Arjun Nair', 'Orthopedics', 'arjun.nair@example.com');
