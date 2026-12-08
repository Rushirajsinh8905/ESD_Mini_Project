-- Replace example.com addresses with separate Google test accounts before running.
USE placement_db;

INSERT INTO Departments (name, capacity) VALUES
    ('Outreach', 10),
    ('Accounts', 10);

INSERT INTO Employees (first_name, last_name, email, title, department_id) VALUES
    ('Riya', 'Desai', 'placement.admin@example.com', 'Placement Coordinator',
     (SELECT department_id FROM Departments WHERE name = 'Outreach')),
    ('Kunal', 'Patel', 'accounts.employee@example.com', 'Accounts Officer',
     (SELECT department_id FROM Departments WHERE name = 'Accounts'));

INSERT INTO Domains (name) VALUES
    ('Computer Science'),
    ('Information Technology'),
    ('Electronics'),
    ('Mechanical Engineering');

INSERT INTO Specialisation (code, name, domain_id) VALUES
    ('CS-SE', 'Software Engineering', (SELECT domain_id FROM Domains WHERE name = 'Computer Science')),
    ('CS-DS', 'Data Science', (SELECT domain_id FROM Domains WHERE name = 'Computer Science')),
    ('IT-CY', 'Cybersecurity', (SELECT domain_id FROM Domains WHERE name = 'Information Technology')),
    ('EC-ES', 'Embedded Systems', (SELECT domain_id FROM Domains WHERE name = 'Electronics')),
    ('ME-MD', 'Mechanical Design', (SELECT domain_id FROM Domains WHERE name = 'Mechanical Engineering'));

INSERT INTO Students (roll_number, first_name, last_name, email, cgpa, graduation_year, domain_id, specialisation_id) VALUES
    ('CS2026081', 'Aarav', 'Shah', 'student.one@example.com', 8.90, 2027,
     (SELECT domain_id FROM Domains WHERE name = 'Computer Science'),
     (SELECT specialisation_id FROM Specialisation WHERE code = 'CS-SE')),
    ('IT2026082', 'Mira', 'Joshi', 'student.two@example.com', 8.10, 2027,
     (SELECT domain_id FROM Domains WHERE name = 'Information Technology'),
     (SELECT specialisation_id FROM Specialisation WHERE code = 'IT-CY')),
    ('EC2026083', 'Dev', 'Rana', 'student.three@example.com', 7.40, 2027,
     (SELECT domain_id FROM Domains WHERE name = 'Electronics'),
     (SELECT specialisation_id FROM Specialisation WHERE code = 'EC-ES')),
    ('CS2026084', 'Nisha', 'Mehta', 'student.four@example.com', 9.20, 2027,
     (SELECT domain_id FROM Domains WHERE name = 'Computer Science'),
     (SELECT specialisation_id FROM Specialisation WHERE code = 'CS-DS')),
    ('ME2026085', 'Jay', 'Trivedi', 'student.five@example.com', 6.80, 2027,
     (SELECT domain_id FROM Domains WHERE name = 'Mechanical Engineering'),
     (SELECT specialisation_id FROM Specialisation WHERE code = 'ME-MD')),
    ('IT2026086', 'Tara', 'Shah', 'student.six@example.com', 7.90, 2027,
     (SELECT domain_id FROM Domains WHERE name = 'Information Technology'),
     (SELECT specialisation_id FROM Specialisation WHERE code = 'IT-CY')),
    ('ME2026087', 'Om', 'Dave', 'student.seven@example.com', 7.00, 2027,
     (SELECT domain_id FROM Domains WHERE name = 'Mechanical Engineering'),
     (SELECT specialisation_id FROM Specialisation WHERE code = 'ME-MD')),
    ('CS2026088', 'Ira', 'Shah', 'student.eight@example.com', 8.50, 2027,
     (SELECT domain_id FROM Domains WHERE name = 'Computer Science'),
     (SELECT specialisation_id FROM Specialisation WHERE code = 'CS-DS')),
    ('MT2026083', 'Rushirajsinh', 'Dabhi', 'rushirajsinh.student@example.com', 8.20, 2027,
     (SELECT domain_id FROM Domains WHERE name = 'Computer Science'),
     (SELECT specialisation_id FROM Specialisation WHERE code = 'CS-DS'));

INSERT INTO Organisations (name, address) VALUES
    ('Innovatech Systems', 'Ahmedabad, Gujarat'),
    ('Vertex Analytics', 'Vadodara, Gujarat'),
    ('Nimbus Embedded', 'Gandhinagar, Gujarat'),
    ('Apex Engineering', 'Rajkot, Gujarat');

INSERT INTO Placement (organisation_id, profile, description, intake, minimum_grade, deadline, status) VALUES
    ((SELECT id FROM Organisations WHERE name = 'Innovatech Systems'), 'Software Engineer',
     'Build and maintain web services with a product engineering team.', 2, 7.00, '2027-06-30', 'OPEN'),
    ((SELECT id FROM Organisations WHERE name = 'Vertex Analytics'), 'Data Analyst',
     'Prepare datasets and communicate analysis to business teams.', 3, 7.50, '2027-06-30', 'OPEN'),
    ((SELECT id FROM Organisations WHERE name = 'Nimbus Embedded'), 'Embedded Systems Engineer',
     'Develop and validate embedded firmware for connected devices.', 2, 7.00, '2027-06-30', 'OPEN'),
    ((SELECT id FROM Organisations WHERE name = 'Apex Engineering'), 'Mechanical Design Trainee',
     'Support CAD design, prototyping, and mechanical testing.', 1, 6.50, '2027-06-30', 'OPEN');

INSERT INTO Placement_Filter (placement_id, specialisation_id, domain_id) VALUES
    ((SELECT id FROM Placement WHERE profile = 'Software Engineer'), NULL, (SELECT domain_id FROM Domains WHERE name = 'Computer Science')),
    ((SELECT id FROM Placement WHERE profile = 'Software Engineer'), NULL, (SELECT domain_id FROM Domains WHERE name = 'Information Technology')),
    ((SELECT id FROM Placement WHERE profile = 'Data Analyst'), (SELECT specialisation_id FROM Specialisation WHERE code = 'CS-DS'), NULL),
    ((SELECT id FROM Placement WHERE profile = 'Data Analyst'), (SELECT specialisation_id FROM Specialisation WHERE code = 'IT-CY'), NULL),
    ((SELECT id FROM Placement WHERE profile = 'Embedded Systems Engineer'), NULL, (SELECT domain_id FROM Domains WHERE name = 'Electronics')),
    ((SELECT id FROM Placement WHERE profile = 'Embedded Systems Engineer'), (SELECT specialisation_id FROM Specialisation WHERE code = 'EC-ES'), NULL),
    ((SELECT id FROM Placement WHERE profile = 'Mechanical Design Trainee'), NULL, (SELECT domain_id FROM Domains WHERE name = 'Mechanical Engineering')),
    ((SELECT id FROM Placement WHERE profile = 'Mechanical Design Trainee'), (SELECT specialisation_id FROM Specialisation WHERE code = 'ME-MD'), NULL);

INSERT INTO Placement_Student (placement_id, student_id, cv_application, about, status, comments, applied_at) VALUES
    ((SELECT id FROM Placement WHERE profile = 'Software Engineer'), (SELECT student_id FROM Students WHERE roll_number = 'CS2026081'),
     'https://example.com/resumes/cs2026081.pdf', 'Interested in backend systems and product engineering.', 'APPLIED', NULL, NOW()),
    ((SELECT id FROM Placement WHERE profile = 'Software Engineer'), (SELECT student_id FROM Students WHERE roll_number = 'IT2026082'),
     'https://example.com/resumes/it2026082.pdf', 'Interested in secure, reliable application development.', 'APPLIED', NULL, NOW()),
    ((SELECT id FROM Placement WHERE profile = 'Data Analyst'), (SELECT student_id FROM Students WHERE roll_number = 'CS2026084'),
     'https://example.com/resumes/cs2026084.pdf', 'Interested in applied data science and business analysis.', 'APPLIED', NULL, NOW()),
    ((SELECT id FROM Placement WHERE profile = 'Data Analyst'), (SELECT student_id FROM Students WHERE roll_number = 'IT2026086'),
     'https://example.com/resumes/it2026086.pdf', 'Interested in security analytics and data quality.', 'REJECTED', 'Sample reviewed application.', NOW()),
    ((SELECT id FROM Placement WHERE profile = 'Embedded Systems Engineer'), (SELECT student_id FROM Students WHERE roll_number = 'EC2026083'),
     'https://example.com/resumes/ec2026083.pdf', 'Interested in embedded firmware and hardware testing.', 'APPLIED', NULL, NOW()),
    ((SELECT id FROM Placement WHERE profile = 'Mechanical Design Trainee'), (SELECT student_id FROM Students WHERE roll_number = 'ME2026087'),
     'https://example.com/resumes/me2026087.pdf', 'Interested in mechanical design and prototyping.', 'APPLIED', NULL, NOW());
