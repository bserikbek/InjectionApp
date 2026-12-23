-- Synthetic student data for the SQL injection lab.
-- Run against the configured PostgreSQL database: postgresql_db.
-- All names and addresses below are fictional.

BEGIN;

CREATE TABLE IF NOT EXISTS students (
    id        BIGINT PRIMARY KEY,
    firstname VARCHAR(80) NOT NULL,
    lastname  VARCHAR(80) NOT NULL,
    address   TEXT NOT NULL
);

WITH names AS (
    SELECT
        ARRAY[
            'Alex', 'Sam', 'Jordan', 'Taylor', 'Morgan',
            'Casey', 'Riley', 'Jamie', 'Robin', 'Avery',
            'Cameron', 'Drew', 'Emerson', 'Finley', 'Harper',
            'Jules', 'Kai', 'Logan', 'Milan', 'Noah'
        ]::TEXT[] AS first_names,
        ARRAY[
            'Meyer', 'Schmidt', 'Fischer', 'Weber', 'Wagner',
            'Becker', 'Hoffmann', 'Schulz', 'Koch', 'Richter',
            'Klein', 'Wolf', 'Schroeder', 'Neumann', 'Schwarz',
            'Zimmermann', 'Braun', 'Krueger', 'Hartmann', 'Lange'
        ]::TEXT[] AS last_names,
        ARRAY[
            'Schmalkalden', 'Suhl', 'Meiningen', 'Erfurt', 'Gotha',
            'Eisenach', 'Jena', 'Weimar', 'Ilmenau', 'Bad Salzungen'
        ]::TEXT[] AS towns
)
INSERT INTO students (id, firstname, lastname, address)
SELECT
    1000000 + n AS id,
    first_names[((n - 1) % array_length(first_names, 1)) + 1] AS firstname,
    last_names[(((n - 1) / array_length(first_names, 1)) % array_length(last_names, 1)) + 1] AS lastname,
    CASE
        WHEN n = 137 THEN
            'Labstraße 137, 98574 Schmalkalden — FLAG{student_address_137}'
        ELSE
            format(
                '%sweg %s, 98%s %s',
                last_names[((n - 1) % array_length(last_names, 1)) + 1],
                ((n * 7) % 180) + 1,
                lpad((((n * 13) % 900) + 100)::TEXT, 3, '0'),
                towns[((n - 1) % array_length(towns, 1)) + 1]
            )
    END AS address
FROM generate_series(1, 200) AS series(n)
CROSS JOIN names
ON CONFLICT (id) DO UPDATE
SET firstname = EXCLUDED.firstname,
    lastname = EXCLUDED.lastname,
    address = EXCLUDED.address;

COMMIT;

