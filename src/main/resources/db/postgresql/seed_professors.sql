-- Ten fictional professor records for the PostgreSQL lab database.
-- The email value in the final row is the 30-character UNION lab flag.

CREATE TABLE IF NOT EXISTS professors (
    firstname   VARCHAR(80) NOT NULL,
    lastname    VARCHAR(80) NOT NULL,
    email       VARCHAR(100) PRIMARY KEY,
    phone_number VARCHAR(30) NOT NULL
);

INSERT INTO professors (firstname, lastname, email, phone_number)
VALUES
    ('Maria', 'Schneider', 'maria.schneider@example.test', '+49 0000 100001'),
    ('Thomas', 'Becker', 'thomas.becker@example.test', '+49 0000 100002'),
    ('Anna', 'Hoffmann', 'anna.hoffmann@example.test', '+49 0000 100003'),
    ('Michael', 'Wagner', 'michael.wagner@example.test', '+49 0000 100004'),
    ('Laura', 'Fischer', 'laura.fischer@example.test', '+49 0000 100005'),
    ('Daniel', 'Weber', 'daniel.weber@example.test', '+49 0000 100006'),
    ('Sophie', 'Meyer', 'sophie.meyer@example.test', '+49 0000 100007'),
    ('Andreas', 'Schulz', 'andreas.schulz@example.test', '+49 0000 100008'),
    ('Elena', 'Richter', 'flag-union482917306-postgresql', '+49 0000 100009'),
    ('David', 'Koch', 'david.koch@example.test', '+49 0000 100010')
ON CONFLICT (email) DO UPDATE SET
    firstname = EXCLUDED.firstname,
    lastname = EXCLUDED.lastname,
    phone_number = EXCLUDED.phone_number;

