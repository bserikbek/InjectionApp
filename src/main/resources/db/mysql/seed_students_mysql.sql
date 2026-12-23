-- Synthetic MySQL student data for the SQL injection lab.
-- Run against the configured MySQL database: mysql_db.
-- All names and addresses below are fictional and differ from the PostgreSQL seed.

CREATE TABLE IF NOT EXISTS students (
    id        BIGINT PRIMARY KEY,
    firstname VARCHAR(80) NOT NULL,
    lastname  VARCHAR(80) NOT NULL,
    address   TEXT NOT NULL
);

INSERT INTO students (id, firstname, lastname, address)
WITH RECURSIVE seq (n) AS (
    SELECT 1
    UNION ALL
    SELECT n + 1
    FROM seq
    WHERE n < 200
)
SELECT
    2000000 + n AS id,
    ELT(MOD(n - 1, 10) + 1,
        'Amira', 'Ben', 'Clara', 'David', 'Elif',
        'Felix', 'Greta', 'Hugo', 'Ines', 'Jonas') AS firstname,
    ELT(FLOOR((n - 1) / 10) + 1,
        'Adler', 'Berg', 'Conrad', 'Dietrich', 'Engel',
        'Franke', 'Graf', 'Heinrich', 'Jager', 'Keller',
        'Lorenz', 'Maier', 'Noll', 'Ott', 'Peters',
        'Reimann', 'Seidel', 'Thiel', 'Vogel', 'Winter') AS lastname,
    CASE
        WHEN n = 137 THEN
            'Copper Street 137, Neustadt, FLAG{mysql_student_address_137}'
        ELSE CONCAT(
            ELT(MOD(n - 1, 10) + 1,
                'Copper', 'Willow', 'River', 'Garden', 'Orchard',
                'Hill', 'Lake', 'Forest', 'Market', 'Station'),
            ' Lane ',
            MOD(n * 17, 240) + 1,
            ', ',
            ELT(MOD(n - 1, 8) + 1,
                'Neustadt', 'Westheim', 'Lindenau', 'Hafenstadt',
                'Sonnenfeld', 'Bergdorf', 'Waldkirchen', 'Nordtal'),
            ', ',
            10000 + MOD(n * 29, 89999)
        )
    END AS address
FROM seq
ON DUPLICATE KEY UPDATE
    firstname = VALUES(firstname),
    lastname = VALUES(lastname),
    address = VALUES(address);

