INSERT INTO buildings (id, name, address)
VALUES
    (1, 'main building', 'street 5'),
    (2, 'submain building', 'street 6'),
    (3, 'low building', 'street 7'),
    (4, 'high building', 'street 10');

INSERT INTO rooms (id, number, capacity, building_id)
VALUES
    (1, 1, 1, 1),
    (2, 22, 222, 2),
    (3, 333, 333, 3),
    (4, 4444, 4444, 4);

INSERT INTO courses (id, name, description)
VALUES
    (1, 'test name one', 'test description 1'),
    (2, 'test name two', 'test description 2'),
    (3, 'test name three', 'test description 3'),
    (4, 'test name four', 'test description 4');

    INSERT INTO faculties (id, name, description)
    VALUES
    (1, 'test name one', 'test description 1'),
    (2, 'test name two', 'test description 2'),
    (3, 'test name three', 'test description 3'),
    (4, 'test name four', 'test description 4');

    INSERT INTO faculties_courses (faculty_id, course_id)
        VALUES
    (1, 1),
    (2, 2),
    (3, 3),
    (4, 4);

    INSERT INTO groups (id, name, faculty_id)
    VALUES
    (1, 'test name one', 1),
    (2, 'test name two', 2),
    (3, 'test name three', 3),
    (4, 'test name four', 4);

    INSERT INTO users (id, first_name, last_name, login, password)
        VALUES
        (1, 'Maverick', 'Roberts', 'maverick645268', 'roberts5493Maverick'),
        (2, 'Domian', 'Robertos', 'domian234', 'domian234robertos'),
        (3, 'sergii', 'namorski', 'sergii234', 'sergii234namorski'),
        (4, 'vitali', 'pavlowichenko', 'vitailii234', 'sgjsd2342n234'),
        (5, 'fedor', 'fedorenko', 'fedor342', 'fesor234fedorenko'),
        (6, 'andrii', 'andriiesvskii', 'andrii345', 'andrii345andrieevsc'),
        (7, 'valerii', 'nawuhodonoser', 'valerii234', 'valerii2345nawuhodonoser'),
        (8, 'mukuta', 'mukutyk', 'mukuta425', 'mukuta3425mukutyk');

    INSERT INTO teachers (id, course_id, user_id)
        VALUES
            (1, 1, 1),
            (2, 2, 2),
            (3, 3, 3),
            (4, 4, 4);

    INSERT INTO students (id, group_id, user_id)
        VALUES
            (1, 1, 5),
            (2, 2, 6),
            (3, 3, 7),
            (4, 4, 8);

    INSERT INTO lessons (id, date_time, course_id, teacher_id, room_id)
        VALUES
    (1,	'2026-08-03 08:00:00', 1, 1, 1),
    (2,	'2026-08-03 09:00:00', 2, 2, 2),
    (3,	'2026-08-03 10:00:00', 3, 3, 3),
    (4,	'2026-08-03 11:00:00', 4, 4, 4);
