CREATE TABLE IF NOT EXISTS graduates (
    id           BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    firstname    VARCHAR(80) NOT NULL UNIQUE,
    lastname     VARCHAR(80) NOT NULL UNIQUE,
    thesis_grade INT NOT NULL CHECK (thesis_grade BETWEEN 1 AND 4)
);

INSERT INTO graduates (id, firstname, lastname, thesis_grade)
VALUES
    (1, 'Isabel', 'Moreau', FLOOR(1 + RAND() * 4)),
    (2, 'Mateo', 'Silva', FLOOR(1 + RAND() * 4)),
    (3, 'Nadia', 'Kowalski', FLOOR(1 + RAND() * 4)),
    (4, 'Oliver', 'Bennett', FLOOR(1 + RAND() * 4)),
    (5, 'Leila', 'Haddad', FLOOR(1 + RAND() * 4)),
    (6, 'Emil', 'Petrov', FLOOR(1 + RAND() * 4)),
    (7, 'Freya', 'Andersen', FLOOR(1 + RAND() * 4)),
    (8, 'Rafael', 'Costa', FLOOR(1 + RAND() * 4)),
    (9, 'Mina', 'Tanaka', FLOOR(1 + RAND() * 4)),
    (10, 'Jonas', 'Lindberg', FLOOR(1 + RAND() * 4)),
    (11, 'Amara', 'Okafor', FLOOR(1 + RAND() * 4)),
    (12, 'Luca', 'Romano', FLOOR(1 + RAND() * 4)),
    (13, 'Zara', 'Rahman', FLOOR(1 + RAND() * 4)),
    (14, 'Noah', 'Fletcher', FLOOR(1 + RAND() * 4)),
    (15, 'Esme', 'Dubois', FLOOR(1 + RAND() * 4)),
    (16, 'Ivan', 'Markovic', FLOOR(1 + RAND() * 4)),
    (17, 'Sana', 'Iqbal', FLOOR(1 + RAND() * 4)),
    (18, 'Theo', 'Nielsen', FLOOR(1 + RAND() * 4)),
    (19, 'Maya', 'Desai', FLOOR(1 + RAND() * 4)),
    (20, 'Felix', 'Gruber', FLOOR(1 + RAND() * 4))
ON DUPLICATE KEY UPDATE
    firstname = VALUES(firstname),
    lastname = VALUES(lastname),
    thesis_grade = VALUES(thesis_grade);

