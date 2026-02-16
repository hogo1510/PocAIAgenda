-- Insert sample appointments to populate the POC agenda
-- Kapper Jan: Ma-Wo 9-18, pre-booked slots
INSERT INTO appointment (id, barber_name, appointment_date, client_name, duration_minutes, status, created_at)
VALUES (1, 'Jan', TIMESTAMP '2026-02-19 14:00:00', 'Alice Johnson', 30, 'BOOKED', CURRENT_TIMESTAMP);

INSERT INTO appointment (id, barber_name, appointment_date, client_name, duration_minutes, status, created_at)
VALUES (2, 'Jan', TIMESTAMP '2026-02-19 10:30:00', 'Bob Smith', 60, 'BOOKED', CURRENT_TIMESTAMP);

INSERT INTO appointment (id, barber_name, appointment_date, client_name, duration_minutes, status, created_at)
VALUES (3, 'Jan', TIMESTAMP '2026-02-17 15:00:00', 'Charlie Brown', 45, 'BOOKED', CURRENT_TIMESTAMP);

-- Kapper Piet: Di-Do 10-17, pre-booked slots
INSERT INTO appointment (id, barber_name, appointment_date, client_name, duration_minutes, status, created_at)
VALUES (4, 'Piet', TIMESTAMP '2026-02-18 11:00:00', 'Diana Prince', 30, 'BOOKED', CURRENT_TIMESTAMP);

INSERT INTO appointment (id, barber_name, appointment_date, client_name, duration_minutes, status, created_at)
VALUES (5, 'Piet', TIMESTAMP '2026-02-20 14:30:00', 'Eva Green', 45, 'BOOKED', CURRENT_TIMESTAMP);

INSERT INTO appointment (id, barber_name, appointment_date, client_name, duration_minutes, status, created_at)
VALUES (6, 'Piet', TIMESTAMP '2026-02-20 10:00:00', 'Frank Castle', 30, 'BOOKED', CURRENT_TIMESTAMP);

-- Kapper Klaas: Do-Vr 9-18, pre-booked slots
INSERT INTO appointment (id, barber_name, appointment_date, client_name, duration_minutes, status, created_at)
VALUES (7, 'Klaas', TIMESTAMP '2026-02-20 09:00:00', 'Grace Hopper', 30, 'BOOKED', CURRENT_TIMESTAMP);

INSERT INTO appointment (id, barber_name, appointment_date, client_name, duration_minutes, status, created_at)
VALUES (8, 'Klaas', TIMESTAMP '2026-02-21 13:00:00', 'Henry Ford', 60, 'BOOKED', CURRENT_TIMESTAMP);

INSERT INTO appointment (id, barber_name, appointment_date, client_name, duration_minutes, status, created_at)
VALUES (9, 'Klaas', TIMESTAMP '2026-02-21 16:00:00', 'Irene Adler', 30, 'BOOKED', CURRENT_TIMESTAMP);

-- Some cancelled appointments for realism
INSERT INTO appointment (id, barber_name, appointment_date, client_name, duration_minutes, status, created_at)
VALUES (10, 'Jan', TIMESTAMP '2026-02-17 11:00:00', 'Jack Sparrow', 30, 'CANCELLED', CURRENT_TIMESTAMP);
