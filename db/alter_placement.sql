USE placement_db;

ALTER TABLE Departments
    ADD CONSTRAINT uq_department_name UNIQUE (name),
    ADD CONSTRAINT chk_department_capacity CHECK (capacity > 0);

ALTER TABLE Employees
    ADD CONSTRAINT uq_employee_email UNIQUE (email),
    ADD CONSTRAINT fk_employee_department FOREIGN KEY (department_id)
        REFERENCES Departments (department_id);

ALTER TABLE Domains
    ADD CONSTRAINT uq_domain_name UNIQUE (name);

ALTER TABLE Specialisation
    ADD CONSTRAINT uq_specialisation_code UNIQUE (code),
    ADD CONSTRAINT fk_specialisation_domain FOREIGN KEY (domain_id)
        REFERENCES Domains (domain_id);

ALTER TABLE Students
    ADD CONSTRAINT uq_student_roll_number UNIQUE (roll_number),
    ADD CONSTRAINT uq_student_email UNIQUE (email),
    ADD CONSTRAINT fk_student_domain FOREIGN KEY (domain_id)
        REFERENCES Domains (domain_id),
    ADD CONSTRAINT fk_student_specialisation FOREIGN KEY (specialisation_id)
        REFERENCES Specialisation (specialisation_id),
    ADD CONSTRAINT chk_student_cgpa CHECK (cgpa >= 0 AND cgpa <= 10),
    ADD CONSTRAINT chk_student_graduation_year CHECK (graduation_year >= 2000);

ALTER TABLE Placement
    ADD CONSTRAINT fk_placement_organisation FOREIGN KEY (organisation_id)
        REFERENCES Organisations (id),
    ADD CONSTRAINT chk_placement_intake CHECK (intake > 0),
    ADD CONSTRAINT chk_placement_minimum_grade CHECK (minimum_grade >= 0 AND minimum_grade <= 10),
    ADD CONSTRAINT chk_placement_status CHECK (status IN ('OPEN', 'CLOSED'));

ALTER TABLE Placement_Filter
    ADD CONSTRAINT fk_filter_placement FOREIGN KEY (placement_id)
        REFERENCES Placement (id) ON DELETE CASCADE,
    ADD CONSTRAINT fk_filter_specialisation FOREIGN KEY (specialisation_id)
        REFERENCES Specialisation (specialisation_id),
    ADD CONSTRAINT fk_filter_domain FOREIGN KEY (domain_id)
        REFERENCES Domains (domain_id),
    ADD CONSTRAINT chk_filter_one_target CHECK ((specialisation_id IS NOT NULL) <> (domain_id IS NOT NULL));

ALTER TABLE Placement_Student
    ADD CONSTRAINT uq_placement_student UNIQUE (placement_id, student_id),
    ADD CONSTRAINT fk_application_placement FOREIGN KEY (placement_id)
        REFERENCES Placement (id) ON DELETE CASCADE,
    ADD CONSTRAINT fk_application_student FOREIGN KEY (student_id)
        REFERENCES Students (student_id),
    ADD CONSTRAINT chk_application_status CHECK (status IN ('APPLIED', 'SELECTED', 'REJECTED', 'WITHDRAWN'));

CREATE INDEX idx_students_domain_specialisation ON Students (domain_id, specialisation_id);
CREATE INDEX idx_students_cgpa ON Students (cgpa);
CREATE INDEX idx_placement_status_deadline ON Placement (status, deadline);
CREATE INDEX idx_placement_organisation ON Placement (organisation_id);
CREATE INDEX idx_application_offer_status ON Placement_Student (placement_id, status);
