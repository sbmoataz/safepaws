CREATE TABLE adoption_application (
    id BIGSERIAL PRIMARY KEY,
    animal_id BIGINT NOT NULL,
    username VARCHAR(50) NOT NULL,
    email VARCHAR(120) NOT NULL,
    housing VARCHAR(20) NOT NULL,
    has_children BOOLEAN NOT NULL,
    has_other_pets BOOLEAN NOT NULL,
    experienced BOOLEAN NOT NULL,
    activity_level VARCHAR(10) NOT NULL,
    status VARCHAR(20) NOT NULL,
    certificate_number VARCHAR(40) UNIQUE,
    completed_on DATE,
    version BIGINT NOT NULL,
    UNIQUE (animal_id, username)
);
CREATE TABLE foster_family (
    id BIGSERIAL PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    email VARCHAR(120) NOT NULL,
    capacity INTEGER NOT NULL CHECK (capacity > 0),
    preferred_species VARCHAR(20),
    housing VARCHAR(20) NOT NULL,
    has_children BOOLEAN NOT NULL,
    has_other_pets BOOLEAN NOT NULL,
    experienced BOOLEAN NOT NULL,
    activity_level VARCHAR(10) NOT NULL
);
CREATE TABLE foster_placement (
    id BIGSERIAL PRIMARY KEY,
    family_id BIGINT NOT NULL REFERENCES foster_family(id),
    animal_id BIGINT NOT NULL,
    start_date DATE NOT NULL,
    end_date DATE
);
CREATE UNIQUE INDEX one_active_placement ON foster_placement (animal_id) WHERE end_date IS NULL;
