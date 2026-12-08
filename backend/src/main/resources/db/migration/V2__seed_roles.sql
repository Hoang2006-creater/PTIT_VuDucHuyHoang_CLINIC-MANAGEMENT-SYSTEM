-- V2: Seed the four core RBAC roles (no sensitive credentials stored in migrations)

INSERT INTO roles (name, description) VALUES
    ('ROLE_ADMIN', 'System administrator with full clinic management privileges'),
    ('ROLE_DOCTOR', 'Licensed physician managing schedules, consultations, medical records, and prescriptions'),
    ('ROLE_PATIENT', 'Registered patient who can book appointments and access personal health records'),
    ('ROLE_RECEPTIONIST', 'Front-desk staff managing check-in, appointments, and billing');
