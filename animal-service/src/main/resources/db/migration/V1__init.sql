CREATE TABLE shelter_cage (
    id BIGSERIAL PRIMARY KEY,
    code VARCHAR(20) NOT NULL UNIQUE,
    zone VARCHAR(50) NOT NULL,
    capacity INTEGER NOT NULL CHECK (capacity > 0),
    quarantine BOOLEAN NOT NULL
);
CREATE TABLE animal (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(60) NOT NULL,
    species VARCHAR(20) NOT NULL,
    breed VARCHAR(60),
    age_months INTEGER NOT NULL,
    sex VARCHAR(10) NOT NULL,
    intake_condition VARCHAR(255) NOT NULL,
    photo_url VARCHAR(255),
    good_with_kids BOOLEAN NOT NULL,
    good_with_pets BOOLEAN NOT NULL,
    needs_experienced_owner BOOLEAN NOT NULL,
    needs_yard BOOLEAN NOT NULL,
    activity_level VARCHAR(10) NOT NULL,
    status VARCHAR(20) NOT NULL,
    caretaker_email VARCHAR(120),
    cage_id BIGINT REFERENCES shelter_cage(id),
    intake_date DATE NOT NULL
);
CREATE TABLE medical_record (
    id BIGSERIAL PRIMARY KEY,
    animal_id BIGINT NOT NULL UNIQUE REFERENCES animal(id),
    microchip_number VARCHAR(30) UNIQUE,
    sterilized BOOLEAN NOT NULL,
    allergies VARCHAR(500),
    treatments VARCHAR(2000)
);
CREATE TABLE vaccine_schedule (
    id BIGSERIAL PRIMARY KEY,
    animal_id BIGINT NOT NULL REFERENCES animal(id),
    vaccine_name VARCHAR(60) NOT NULL,
    interval_days INTEGER NOT NULL CHECK (interval_days > 0),
    last_dose_on DATE NOT NULL,
    next_due_on DATE NOT NULL,
    last_reminded_on DATE,
    UNIQUE (animal_id, vaccine_name)
);
INSERT INTO shelter_cage (code, zone, capacity, quarantine) VALUES
    ('A-01', 'Chiens', 2, FALSE), ('B-01', 'Chats', 3, FALSE), ('Q-01', 'Quarantaine', 1, TRUE);
