-- liquibase formatted sql

-- changeset minem:1730965498019-0
CREATE TABLE public."faculty" ("faculty_number" INTEGER NOT NULL, CONSTRAINT "FacultyPK" PRIMARY KEY ("faculty_number"));

-- changeset lukeregalado:1731385409170-1
CREATE TABLE "section" ("days" SMALLINT, "end_time" time(6) WITHOUT TIME ZONE, "number_of_students" INTEGER NOT NULL, "start_time" time(6) WITHOUT TIME ZONE, "version" INTEGER DEFAULT 0 NOT NULL, "room_name" VARCHAR(255), "section_id" VARCHAR(255) NOT NULL, "subject_subject_id" VARCHAR(255), CONSTRAINT "section_pkey" PRIMARY KEY ("section_id"));

-- changeset lukeregalado:1731385409170-2
CREATE TABLE "room_sections" ("room_name" VARCHAR(255) NOT NULL, "sections_section_id" VARCHAR(255) NOT NULL);

-- changeset lukeregalado:1731385409170-3
ALTER TABLE "room_sections" ADD CONSTRAINT "room_sections_sections_section_id_key" UNIQUE ("sections_section_id");

-- changeset lukeregalado:1731385409170-4
CREATE TABLE "admin" ("id" INTEGER NOT NULL, "firstname" VARCHAR(255), "lastname" VARCHAR(255), CONSTRAINT "admin_pkey" PRIMARY KEY ("id"));

-- changeset lukeregalado:1731385409170-5
CREATE TABLE "room" ("capacity" INTEGER NOT NULL, "name" VARCHAR(255) NOT NULL, CONSTRAINT "room_pkey" PRIMARY KEY ("name"));

-- changeset lukeregalado:1731385409170-6
CREATE TABLE "student" ("student_number" INTEGER NOT NULL, "firstname" VARCHAR(255), "lastname" VARCHAR(255), CONSTRAINT "student_pkey" PRIMARY KEY ("student_number"));

-- changeset lukeregalado:1731385409170-7
CREATE TABLE "student_sections" ("student_student_number" INTEGER NOT NULL, "sections_section_id" VARCHAR(255) NOT NULL);

-- changeset lukeregalado:1731385409170-8
CREATE TABLE "student_subjects_taken" ("student_student_number" INTEGER NOT NULL, "subjects_taken_subject_id" VARCHAR(255) NOT NULL);

-- changeset lukeregalado:1731385409170-9
CREATE TABLE "subject" ("subject_id" VARCHAR(255) NOT NULL, CONSTRAINT "subject_pkey" PRIMARY KEY ("subject_id"));

-- changeset lukeregalado:1731385409170-10
CREATE TABLE "subject_prerequisites" ("prerequisites_subject_id" VARCHAR(255) NOT NULL, "subject_subject_id" VARCHAR(255) NOT NULL);

-- changeset lukeregalado:1731385409170-11
ALTER TABLE "room_sections" ADD CONSTRAINT "fk18tmp1kdjwlixo8tcyag4xnv" FOREIGN KEY ("sections_section_id") REFERENCES "section" ("section_id") ON UPDATE NO ACTION ON DELETE NO ACTION;

-- changeset lukeregalado:1731385409170-12
ALTER TABLE "subject_prerequisites" ADD CONSTRAINT "fk6ta30r0qhlti2fsjg762emtwb" FOREIGN KEY ("prerequisites_subject_id") REFERENCES "subject" ("subject_id") ON UPDATE NO ACTION ON DELETE NO ACTION;

-- changeset lukeregalado:1731385409170-13
ALTER TABLE "student_sections" ADD CONSTRAINT "fk89rtc8dmim7fd4lulgkecplhj" FOREIGN KEY ("sections_section_id") REFERENCES "section" ("section_id") ON UPDATE NO ACTION ON DELETE NO ACTION;

-- changeset lukeregalado:1731385409170-14
ALTER TABLE "section" ADD CONSTRAINT "fkb7vxfqjj8qa0r38kh4qs1eac1" FOREIGN KEY ("room_name") REFERENCES "room" ("name") ON UPDATE NO ACTION ON DELETE NO ACTION;

-- changeset lukeregalado:1731385409170-15
ALTER TABLE "student_sections" ADD CONSTRAINT "fkcbuj7ic505urpqreop2xuwstg" FOREIGN KEY ("student_student_number") REFERENCES "student" ("student_number") ON UPDATE NO ACTION ON DELETE NO ACTION;

-- changeset lukeregalado:1731385409170-16
ALTER TABLE "room_sections" ADD CONSTRAINT "fkfd4bv684oyhmv5ntq0gll0exl" FOREIGN KEY ("room_name") REFERENCES "room" ("name") ON UPDATE NO ACTION ON DELETE NO ACTION;

-- changeset lukeregalado:1731385409170-17
ALTER TABLE "student_subjects_taken" ADD CONSTRAINT "fkitrqnu6k56yf07ntuo8q1rast" FOREIGN KEY ("subjects_taken_subject_id") REFERENCES "subject" ("subject_id") ON UPDATE NO ACTION ON DELETE NO ACTION;

-- changeset lukeregalado:1731385409170-18
ALTER TABLE "section" ADD CONSTRAINT "fkn23lvqkfvxq9wo0w6qt9xgomd" FOREIGN KEY ("subject_subject_id") REFERENCES "subject" ("subject_id") ON UPDATE NO ACTION ON DELETE NO ACTION;

-- changeset lukeregalado:1731385409170-19
ALTER TABLE "subject_prerequisites" ADD CONSTRAINT "fkogx9mcr8od8y3uf7cxb0spqed" FOREIGN KEY ("subject_subject_id") REFERENCES "subject" ("subject_id") ON UPDATE NO ACTION ON DELETE NO ACTION;

-- changeset lukeregalado:1731385409170-20
ALTER TABLE "student_subjects_taken" ADD CONSTRAINT "fkr7ky8jeghxfcdqfugflneppgv" FOREIGN KEY ("student_student_number") REFERENCES "student" ("student_number") ON UPDATE NO ACTION ON DELETE NO ACTION;

-- liquibase formatted sql

-- changeset lukeregalado:1731397136274-37
ALTER TABLE public.section DROP CONSTRAINT fkhbrcxeiyot9gwvpjd9klgc0rw;

-- changeset lukeregalado:1731397136274-9
ALTER TABLE public."Student_sections" ADD "Student_studentNumber" INTEGER NOT NULL;

-- changeset lukeregalado:1731397136274-10
ALTER TABLE public."Subject_prerequisites" ADD "Subject_subjectId" VARCHAR(255) NOT NULL;

-- changeset lukeregalado:1731397136274-11
ALTER TABLE public."Section" ADD "endTime" time(6) WITHOUT TIME ZONE;


-- changeset lukeregalado:1731397136274-12
ALTER TABLE public."Faculty" ADD "facultyNumber" INTEGER NOT NULL;

-- changeset lukeregalado:1731397136274-13
ALTER TABLE public."Section" ADD "instructor_faculty_number" INTEGER;

-- changeset minem:1730965498019-23
ALTER TABLE public."Section" ADD CONSTRAINT "FKo4ugs8k0via3wpfocexoj0406" FOREIGN KEY ("instructor_faculty_number") REFERENCES public."faculty" ("faculty_number");


-- changeset lukeregalado:1731397136274-14
ALTER TABLE public."Section" ADD "numberOfStudents" INTEGER NOT NULL;

-- changeset lukeregalado:1731397136274-15
ALTER TABLE public."Subject_prerequisites" ADD "prerequisites_subjectId" VARCHAR(255) NOT NULL;

-- changeset lukeregalado:1731397136274-16
ALTER TABLE public."Section" ADD "sectionId" VARCHAR(255) NOT NULL;

-- changeset lukeregalado:1731397136274-17
ALTER TABLE public."Room_sections" ADD "sections_sectionId" VARCHAR(255) NOT NULL;

-- changeset lukeregalado:1731397136274-18
ALTER TABLE public."Student_sections" ADD "sections_sectionId" VARCHAR(255) NOT NULL;

-- changeset lukeregalado:1731397136274-19
ALTER TABLE public."Section" ADD "startTime" time(6) WITHOUT TIME ZONE;

-- changeset lukeregalado:1731397136274-20
ALTER TABLE public."Student" ADD "studentNumber" INTEGER NOT NULL;

-- changeset lukeregalado:1731397136274-21
ALTER TABLE public."Subject" ADD "subjectId" VARCHAR(255) NOT NULL;

-- changeset lukeregalado:1731397136274-22
ALTER TABLE public."Section" ADD "subject_subjectId" VARCHAR(255);

-- changeset lukeregalado:1731397136274-23
ALTER TABLE public."Room_sections" ADD CONSTRAINT UC_ROOM_SECTIONSSECTIONS_SECTIONID_COL UNIQUE ("sections_sectionId");

-- changeset lukeregalado:1731397136274-24
CREATE UNIQUE INDEX "IX_FacultyPK" ON public."Faculty"("facultyNumber");

-- changeset lukeregalado:1731397136274-25
CREATE UNIQUE INDEX "IX_SectionPK" ON public."Section"("sectionId");

-- changeset lukeregalado:1731397136274-26
CREATE UNIQUE INDEX "IX_StudentPK" ON public."Student"("studentNumber");

-- changeset lukeregalado:1731397136274-27
CREATE UNIQUE INDEX "IX_SubjectPK" ON public."Subject"("subjectId");

-- changeset lukeregalado:1731397136274-28
ALTER TABLE public."Student_sections" ADD CONSTRAINT "FK3r6ky3jmnvp9jdghf204plpfo" FOREIGN KEY ("Student_studentNumber") REFERENCES public."Student" ("studentNumber");

-- changeset lukeregalado:1731397136274-29
ALTER TABLE public."Room_sections" ADD CONSTRAINT "FK793veds7ei29lro292bghuy2c" FOREIGN KEY ("sections_sectionId") REFERENCES public."Section" ("sectionId");

-- changeset lukeregalado:1731397136274-30
ALTER TABLE public."Section" ADD CONSTRAINT "FK84r0sw2v9ffilfbelme71aesf" FOREIGN KEY ("subject_subjectId") REFERENCES public."Subject" ("subjectId");

-- changeset lukeregalado:1731397136274-31
ALTER TABLE public."Student_sections" ADD CONSTRAINT "FK9d7decy3amli2v84d4768kyup" FOREIGN KEY ("sections_sectionId") REFERENCES public."Section" ("sectionId");

-- changeset lukeregalado:1731397136274-32
ALTER TABLE public."Student_subjectsTaken" ADD CONSTRAINT "FKj1xvryw4px1vn2qrncmwqbr0d" FOREIGN KEY ("subjectsTaken_subjectId") REFERENCES public."Subject" ("subjectId");

-- changeset lukeregalado:1731397136274-33
ALTER TABLE public."Subject_prerequisites" ADD CONSTRAINT "FKjh9swunepk192nvc2mkecjp8x" FOREIGN KEY ("prerequisites_subjectId") REFERENCES public."Subject" ("subjectId");

-- changeset lukeregalado:1731397136274-34
ALTER TABLE public."Section" ADD CONSTRAINT "FKkbid1s6kho0mr4j91eujnjkbs" FOREIGN KEY ("instructor_facultyNumber") REFERENCES public."Faculty" ("facultyNumber");

-- changeset lukeregalado:1731397136274-35
ALTER TABLE public."Subject_prerequisites" ADD CONSTRAINT "FKmcbbd7eg8kphn8n1a06b1r2ku" FOREIGN KEY ("Subject_subjectId") REFERENCES public."Subject" ("subjectId");

-- changeset lukeregalado:1731397136274-36
ALTER TABLE public."Student_subjectsTaken" ADD CONSTRAINT "FKp7jpp4d0c9nfy858tba9xpfw6" FOREIGN KEY ("Student_studentNumber") REFERENCES public."Student" ("studentNumber");

-- changeset lukeregalado:1731397136274-38
ALTER TABLE public.room_sections DROP CONSTRAINT room_sections_sections_section_id_key;

-- changeset lukeregalado:1731397136274-39
DROP TABLE public.student_subjects_taken;

-- changeset lukeregalado:1731397136274-40
ALTER TABLE public."Faculty" DROP COLUMN faculty_number;

-- changeset lukeregalado:1731397136274-41
ALTER TABLE public."Section" DROP COLUMN section_id;

-- changeset lukeregalado:1731397136274-42
ALTER TABLE public."Student" DROP COLUMN student_number;

-- changeset lukeregalado:1731397136274-43
ALTER TABLE public."Subject" DROP COLUMN subject_id;

-- changeset lukeregalado:1731397136274-44
ALTER TABLE public.section DROP COLUMN end_time;

-- changeset lukeregalado:1731397136274-45
ALTER TABLE public.section DROP COLUMN instructor_faculty_number;

-- changeset lukeregalado:1731397136274-46
ALTER TABLE public.section DROP COLUMN number_of_students;

-- changeset lukeregalado:1731397136274-47
ALTER TABLE public.subject_prerequisites DROP COLUMN prerequisites_subject_id;

-- changeset lukeregalado:1731397136274-48
ALTER TABLE public.room_sections DROP COLUMN sections_section_id;

-- changeset lukeregalado:1731397136274-49
ALTER TABLE public.student_sections DROP COLUMN sections_section_id;

-- changeset lukeregalado:1731397136274-50
ALTER TABLE public.section DROP COLUMN start_time;

-- changeset lukeregalado:1731397136274-51
ALTER TABLE public.student_sections DROP COLUMN student_student_number;

-- changeset lukeregalado:1731397136274-52
ALTER TABLE public.section DROP COLUMN subject_subject_id;

-- changeset lukeregalado:1731397136274-53
ALTER TABLE public.subject_prerequisites DROP COLUMN subject_subject_id;

-- changeset lukeregalado:1731397136274-1
DO $$ DECLARE constraint_name varchar;
BEGIN
  SELECT tc.CONSTRAINT_NAME into strict constraint_name
    FROM INFORMATION_SCHEMA.TABLE_CONSTRAINTS tc
    WHERE CONSTRAINT_TYPE = 'PRIMARY KEY'
      AND TABLE_NAME = 'Faculty' AND TABLE_SCHEMA = 'public';
    EXECUTE 'alter table public."Faculty" drop constraint "' || constraint_name || '"';
END $$;

-- changeset lukeregalado:1731397136274-2
ALTER TABLE public."Faculty" ADD CONSTRAINT "FacultyPK" PRIMARY KEY ("facultyNumber");

-- changeset lukeregalado:1731397136274-3
DO $$ DECLARE constraint_name varchar;
BEGIN
  SELECT tc.CONSTRAINT_NAME into strict constraint_name
    FROM INFORMATION_SCHEMA.TABLE_CONSTRAINTS tc
    WHERE CONSTRAINT_TYPE = 'PRIMARY KEY'
      AND TABLE_NAME = 'Section' AND TABLE_SCHEMA = 'public';
    EXECUTE 'alter table public."Section" drop constraint "' || constraint_name || '"';
END $$;

-- changeset lukeregalado:1731397136274-4
ALTER TABLE public."Section" ADD CONSTRAINT "SectionPK" PRIMARY KEY ("sectionId");

-- changeset lukeregalado:1731397136274-5
DO $$ DECLARE constraint_name varchar;
BEGIN
  SELECT tc.CONSTRAINT_NAME into strict constraint_name
    FROM INFORMATION_SCHEMA.TABLE_CONSTRAINTS tc
    WHERE CONSTRAINT_TYPE = 'PRIMARY KEY'
      AND TABLE_NAME = 'Student' AND TABLE_SCHEMA = 'public';
    EXECUTE 'alter table public."Student" drop constraint "' || constraint_name || '"';
END $$;

-- changeset lukeregalado:1731397136274-6
ALTER TABLE public."Student" ADD CONSTRAINT "StudentPK" PRIMARY KEY ("studentNumber");

-- changeset lukeregalado:1731397136274-7
DO $$ DECLARE constraint_name varchar;
BEGIN
  SELECT tc.CONSTRAINT_NAME into strict constraint_name
    FROM INFORMATION_SCHEMA.TABLE_CONSTRAINTS tc
    WHERE CONSTRAINT_TYPE = 'PRIMARY KEY'
      AND TABLE_NAME = 'Subject' AND TABLE_SCHEMA = 'public';
    EXECUTE 'alter table public."Subject" drop constraint "' || constraint_name || '"';
END $$;

-- changeset lukeregalado:1731397136274-8
ALTER TABLE public."Subject" ADD CONSTRAINT "SubjectPK" PRIMARY KEY ("subjectId");

-- liquibase formatted sql

-- changeset lukeregalado:1731401267449-39
ALTER TABLE public.room_sections DROP CONSTRAINT fk18tmp1kdjwlixo8tcyag4xnv;

-- changeset lukeregalado:1731401267449-40
ALTER TABLE public.subject_prerequisites DROP CONSTRAINT fk6ta30r0qhlti2fsjg762emtwb;

-- changeset lukeregalado:1731401267449-41
ALTER TABLE public.student_sections DROP CONSTRAINT fk89rtc8dmim7fd4lulgkecplhj;

-- changeset lukeregalado:1731401267449-42
ALTER TABLE public.student_sections DROP CONSTRAINT fkcbuj7ic505urpqreop2xuwstg;

-- changeset lukeregalado:1731401267449-43
ALTER TABLE public.section DROP CONSTRAINT fkhbrcxeiyot9gwvpjd9klgc0rw;

-- changeset lukeregalado:1731401267449-44
ALTER TABLE public.student_subjects_taken DROP CONSTRAINT fkitrqnu6k56yf07ntuo8q1rast;

-- changeset lukeregalado:1731401267449-45
ALTER TABLE public.section DROP CONSTRAINT fkn23lvqkfvxq9wo0w6qt9xgomd;

-- changeset lukeregalado:1731401267449-46
ALTER TABLE public.subject_prerequisites DROP CONSTRAINT fkogx9mcr8od8y3uf7cxb0spqed;

-- changeset lukeregalado:1731401267449-47
ALTER TABLE public.student_subjects_taken DROP CONSTRAINT fkr7ky8jeghxfcdqfugflneppgv;

-- changeset lukeregalado:1731401267449-9
ALTER TABLE public."Student_sections" ADD "Student_studentNumber" INTEGER NOT NULL;

-- changeset lukeregalado:1731401267449-10
ALTER TABLE public."Subject_prerequisites" ADD "Subject_subjectId" VARCHAR(255) NOT NULL;

-- changeset lukeregalado:1731401267449-11
ALTER TABLE public."Section" ADD "endTime" time(6) WITHOUT TIME ZONE;

-- changeset lukeregalado:1731401267449-12
ALTER TABLE public."Faculty" ADD "facultyNumber" INTEGER NOT NULL;

-- changeset lukeregalado:1731401267449-13
ALTER TABLE public."Faculty" ADD "firstName" VARCHAR(255);

-- changeset lukeregalado:1731401267449-14
ALTER TABLE public."Section" ADD "instructor_faculty_number" INTEGER;

-- changeset minem:c-14
ALTER TABLE public."Section" ADD CONSTRAINT "FKo4ugs8k0via3wpfocexoj0406" FOREIGN KEY ("instructor_faculty_number") REFERENCES public."faculty" ("faculty_number");

-- changeset lukeregalado:1731401267449-15
ALTER TABLE public."Faculty" ADD "lastName" VARCHAR(255);

-- changeset lukeregalado:1731401267449-16
ALTER TABLE public."Section" ADD "numberOfStudents" INTEGER NOT NULL;

-- changeset lukeregalado:1731401267449-17
ALTER TABLE public."Subject_prerequisites" ADD "prerequisites_subjectId" VARCHAR(255) NOT NULL;

-- changeset lukeregalado:1731401267449-18
ALTER TABLE public."Section" ADD "sectionId" VARCHAR(255) NOT NULL;

-- changeset lukeregalado:1731401267449-19
ALTER TABLE public."Room_sections" ADD "sections_sectionId" VARCHAR(255) NOT NULL;

-- changeset lukeregalado:1731401267449-20
ALTER TABLE public."Student_sections" ADD "sections_sectionId" VARCHAR(255) NOT NULL;

-- changeset lukeregalado:1731401267449-21
ALTER TABLE public."Section" ADD "startTime" time(6) WITHOUT TIME ZONE;

-- changeset lukeregalado:1731401267449-22
ALTER TABLE public."Student" ADD "studentNumber" INTEGER NOT NULL;

-- changeset lukeregalado:1731401267449-23
ALTER TABLE public."Subject" ADD "subjectId" VARCHAR(255) NOT NULL;

-- changeset lukeregalado:1731401267449-24
ALTER TABLE public."Section" ADD "subject_subjectId" VARCHAR(255);

-- changeset lukeregalado:1731401267449-25
ALTER TABLE public."Room_sections" ADD CONSTRAINT UC_ROOM_SECTIONSSECTIONS_SECTIONID_COL UNIQUE ("sections_sectionId");

-- changeset lukeregalado:1731401267449-26
CREATE UNIQUE INDEX "IX_FacultyPK" ON public."Faculty"("facultyNumber");

-- changeset lukeregalado:1731401267449-27
CREATE UNIQUE INDEX "IX_SectionPK" ON public."Section"("sectionId");

-- changeset lukeregalado:1731401267449-28
CREATE UNIQUE INDEX "IX_StudentPK" ON public."Student"("studentNumber");

-- changeset lukeregalado:1731401267449-29
CREATE UNIQUE INDEX "IX_SubjectPK" ON public."Subject"("subjectId");

-- changeset lukeregalado:1731401267449-30
ALTER TABLE public."Student_sections" ADD CONSTRAINT "FK3r6ky3jmnvp9jdghf204plpfo" FOREIGN KEY ("Student_studentNumber") REFERENCES public."Student" ("studentNumber");

-- changeset lukeregalado:1731401267449-31
ALTER TABLE public."Room_sections" ADD CONSTRAINT "FK793veds7ei29lro292bghuy2c" FOREIGN KEY ("sections_sectionId") REFERENCES public."Section" ("sectionId");

-- changeset lukeregalado:1731401267449-32
ALTER TABLE public."Section" ADD CONSTRAINT "FK84r0sw2v9ffilfbelme71aesf" FOREIGN KEY ("subject_subjectId") REFERENCES public."Subject" ("subjectId");

-- changeset lukeregalado:1731401267449-33
ALTER TABLE public."Student_sections" ADD CONSTRAINT "FK9d7decy3amli2v84d4768kyup" FOREIGN KEY ("sections_sectionId") REFERENCES public."Section" ("sectionId");

-- changeset lukeregalado:1731401267449-34
ALTER TABLE public."Student_subjectsTaken" ADD CONSTRAINT "FKj1xvryw4px1vn2qrncmwqbr0d" FOREIGN KEY ("subjectsTaken_subjectId") REFERENCES public."Subject" ("subjectId");

-- changeset lukeregalado:1731401267449-35
ALTER TABLE public."Subject_prerequisites" ADD CONSTRAINT "FKjh9swunepk192nvc2mkecjp8x" FOREIGN KEY ("prerequisites_subjectId") REFERENCES public."Subject" ("subjectId");

-- changeset lukeregalado:1731401267449-36
ALTER TABLE public."Section" ADD CONSTRAINT "FKkbid1s6kho0mr4j91eujnjkbs" FOREIGN KEY ("instructor_facultyNumber") REFERENCES public."Faculty" ("facultyNumber");

-- changeset lukeregalado:1731401267449-37
ALTER TABLE public."Subject_prerequisites" ADD CONSTRAINT "FKmcbbd7eg8kphn8n1a06b1r2ku" FOREIGN KEY ("Subject_subjectId") REFERENCES public."Subject" ("subjectId");

-- changeset lukeregalado:1731401267449-38
ALTER TABLE public."Student_subjectsTaken" ADD CONSTRAINT "FKp7jpp4d0c9nfy858tba9xpfw6" FOREIGN KEY ("Student_studentNumber") REFERENCES public."Student" ("studentNumber");

-- changeset lukeregalado:1731401267449-48
ALTER TABLE public.room_sections DROP CONSTRAINT room_sections_sections_section_id_key;

-- changeset lukeregalado:1731401267449-49
DROP TABLE public.student_subjects_taken;

-- changeset lukeregalado:1731401267449-50
ALTER TABLE public."Faculty" DROP COLUMN faculty_number;

-- changeset lukeregalado:1731401267449-51
ALTER TABLE public."Section" DROP COLUMN section_id;

-- changeset lukeregalado:1731401267449-52
ALTER TABLE public."Student" DROP COLUMN student_number;

-- changeset lukeregalado:1731401267449-53
ALTER TABLE public."Subject" DROP COLUMN subject_id;

-- changeset lukeregalado:1731401267449-54
ALTER TABLE public.section DROP COLUMN end_time;

-- changeset lukeregalado:1731401267449-55
ALTER TABLE public.faculty DROP COLUMN first_name;

-- changeset lukeregalado:1731401267449-56
ALTER TABLE public.section DROP COLUMN instructor_faculty_number;

-- changeset lukeregalado:1731401267449-57
ALTER TABLE public.faculty DROP COLUMN last_name;

-- changeset lukeregalado:1731401267449-58
ALTER TABLE public.section DROP COLUMN number_of_students;

-- changeset lukeregalado:1731401267449-59
ALTER TABLE public.subject_prerequisites DROP COLUMN prerequisites_subject_id;

-- changeset lukeregalado:1731401267449-60
ALTER TABLE public.room_sections DROP COLUMN sections_section_id;

-- changeset lukeregalado:1731401267449-61
ALTER TABLE public.student_sections DROP COLUMN sections_section_id;

-- changeset lukeregalado:1731401267449-62
ALTER TABLE public.section DROP COLUMN start_time;

-- changeset lukeregalado:1731401267449-63
ALTER TABLE public.student_sections DROP COLUMN student_student_number;

-- changeset lukeregalado:1731401267449-64
ALTER TABLE public.section DROP COLUMN subject_subject_id;

-- changeset lukeregalado:1731401267449-65
ALTER TABLE public.subject_prerequisites DROP COLUMN subject_subject_id;

-- changeset lukeregalado:1731401267449-1
DO $$ DECLARE constraint_name varchar;
BEGIN
  SELECT tc.CONSTRAINT_NAME into strict constraint_name
    FROM INFORMATION_SCHEMA.TABLE_CONSTRAINTS tc
    WHERE CONSTRAINT_TYPE = 'PRIMARY KEY'
      AND TABLE_NAME = 'Faculty' AND TABLE_SCHEMA = 'public';
    EXECUTE 'alter table public."Faculty" drop constraint "' || constraint_name || '"';
END $$;

-- changeset lukeregalado:1731401267449-2
ALTER TABLE public."Faculty" ADD CONSTRAINT "FacultyPK" PRIMARY KEY ("facultyNumber");

-- changeset lukeregalado:1731401267449-3
DO $$ DECLARE constraint_name varchar;
BEGIN
  SELECT tc.CONSTRAINT_NAME into strict constraint_name
    FROM INFORMATION_SCHEMA.TABLE_CONSTRAINTS tc
    WHERE CONSTRAINT_TYPE = 'PRIMARY KEY'
      AND TABLE_NAME = 'Section' AND TABLE_SCHEMA = 'public';
    EXECUTE 'alter table public."Section" drop constraint "' || constraint_name || '"';
END $$;

-- changeset lukeregalado:1731401267449-4
ALTER TABLE public."Section" ADD CONSTRAINT "SectionPK" PRIMARY KEY ("sectionId");

-- changeset lukeregalado:1731401267449-5
DO $$ DECLARE constraint_name varchar;
BEGIN
  SELECT tc.CONSTRAINT_NAME into strict constraint_name
    FROM INFORMATION_SCHEMA.TABLE_CONSTRAINTS tc
    WHERE CONSTRAINT_TYPE = 'PRIMARY KEY'
      AND TABLE_NAME = 'Student' AND TABLE_SCHEMA = 'public';
    EXECUTE 'alter table public."Student" drop constraint "' || constraint_name || '"';
END $$;

-- changeset lukeregalado:1731401267449-6
ALTER TABLE public."Student" ADD CONSTRAINT "StudentPK" PRIMARY KEY ("studentNumber");

-- changeset lukeregalado:1731401267449-7
DO $$ DECLARE constraint_name varchar;
BEGIN
  SELECT tc.CONSTRAINT_NAME into strict constraint_name
    FROM INFORMATION_SCHEMA.TABLE_CONSTRAINTS tc
    WHERE CONSTRAINT_TYPE = 'PRIMARY KEY'
      AND TABLE_NAME = 'Subject' AND TABLE_SCHEMA = 'public';
    EXECUTE 'alter table public."Subject" drop constraint "' || constraint_name || '"';
END $$;

-- changeset lukeregalado:1731401267449-8
ALTER TABLE public."Subject" ADD CONSTRAINT "SubjectPK" PRIMARY KEY ("subjectId");-- liquibase formatted sql

-- changeset minem:1731596012693-44
ALTER TABLE public.room_sections DROP CONSTRAINT fk18tmp1kdjwlixo8tcyag4xnv;

-- changeset minem:1731596012693-45
ALTER TABLE public.faculty_sections DROP CONSTRAINT fk2j11yqgbi4wdcyov12kgr5xy0;

-- changeset minem:1731596012693-46
ALTER TABLE public.faculty_sections DROP CONSTRAINT fk656uje4ggsa8h9sqf9yfji4n;

-- changeset minem:1731596012693-47
ALTER TABLE public.subject_prerequisites DROP CONSTRAINT fk6ta30r0qhlti2fsjg762emtwb;

-- changeset minem:1731596012693-48
ALTER TABLE public.student_sections DROP CONSTRAINT fk89rtc8dmim7fd4lulgkecplhj;

-- changeset minem:1731596012693-49
ALTER TABLE public.student_sections DROP CONSTRAINT fkcbuj7ic505urpqreop2xuwstg;

-- changeset minem:1731596012693-50
ALTER TABLE public.section DROP CONSTRAINT fkhbrcxeiyot9gwvpjd9klgc0rw;

-- changeset minem:1731596012693-51
ALTER TABLE public.student_subjects_taken DROP CONSTRAINT fkitrqnu6k56yf07ntuo8q1rast;

-- changeset minem:1731596012693-52
ALTER TABLE public.section DROP CONSTRAINT fkn23lvqkfvxq9wo0w6qt9xgomd;

-- changeset minem:1731596012693-53
ALTER TABLE public.subject_prerequisites DROP CONSTRAINT fkogx9mcr8od8y3uf7cxb0spqed;

-- changeset minem:1731596012693-54
ALTER TABLE public.student_subjects_taken DROP CONSTRAINT fkr7ky8jeghxfcdqfugflneppgv;

-- changeset minem:1731596012693-9
CREATE TABLE public."Student_subjectsTaken" ("Student_studentNumber" INTEGER NOT NULL, "subjectsTaken_subjectId" VARCHAR(255) NOT NULL);

-- changeset minem:1731596012693-10
ALTER TABLE public."Faculty_sections" ADD "Faculty_facultyNumber" INTEGER NOT NULL;

-- changeset minem:1731596012693-11
ALTER TABLE public."Student_sections" ADD "Student_studentNumber" INTEGER NOT NULL;

-- changeset minem:1731596012693-12
ALTER TABLE public."Subject_prerequisites" ADD "Subject_subjectId" VARCHAR(255) NOT NULL;

-- changeset minem:1731596012693-13
ALTER TABLE public."Section" ADD "endTime" time(6) WITHOUT TIME ZONE;

-- changeset minem:1731596012693-14
ALTER TABLE public."Faculty" ADD "facultyNumber" INTEGER NOT NULL;

-- changeset minem:1731596012693-15
ALTER TABLE public."Faculty" ADD "firstName" VARCHAR(255);

-- changeset minem:1731596012693-16
ALTER TABLE public."Section" ADD "instructor_facultyNumber" INTEGER;

-- changeset minem:1731596012693-17
ALTER TABLE public."Faculty" ADD "lastName" VARCHAR(255);

-- changeset minem:1731596012693-18
ALTER TABLE public."Section" ADD "numberOfStudents" INTEGER NOT NULL;

-- changeset minem:1731596012693-19
ALTER TABLE public."Subject_prerequisites" ADD "prerequisites_subjectId" VARCHAR(255) NOT NULL;

-- changeset minem:1731596012693-20
ALTER TABLE public."Section" ADD "sectionId" VARCHAR(255) NOT NULL;

-- changeset minem:1731596012693-21
ALTER TABLE public."Faculty_sections" ADD "sections_sectionId" VARCHAR(255) NOT NULL;

-- changeset minem:1731596012693-22
ALTER TABLE public."Room_sections" ADD "sections_sectionId" VARCHAR(255) NOT NULL;

-- changeset minem:1731596012693-23
ALTER TABLE public."Student_sections" ADD "sections_sectionId" VARCHAR(255) NOT NULL;

-- changeset minem:1731596012693-24
ALTER TABLE public."Section" ADD "startTime" time(6) WITHOUT TIME ZONE;

-- changeset minem:1731596012693-25
ALTER TABLE public."Student" ADD "studentNumber" INTEGER NOT NULL;

-- changeset minem:1731596012693-26
ALTER TABLE public."Subject" ADD "subjectId" VARCHAR(255) NOT NULL;

-- changeset minem:1731596012693-27
ALTER TABLE public."Section" ADD "subject_subjectId" VARCHAR(255);

-- changeset minem:1731596012693-28
ALTER TABLE public."Room_sections" ADD CONSTRAINT UC_ROOM_SECTIONSSECTIONS_SECTIONID_COL UNIQUE ("sections_sectionId");

-- changeset minem:1731596012693-29
CREATE UNIQUE INDEX "IX_FacultyPK" ON public."Faculty"("facultyNumber");

-- changeset minem:1731596012693-30
CREATE UNIQUE INDEX "IX_SectionPK" ON public."Section"("sectionId");

-- changeset minem:1731596012693-31
CREATE UNIQUE INDEX "IX_StudentPK" ON public."Student"("studentNumber");

-- changeset minem:1731596012693-32
CREATE UNIQUE INDEX "IX_SubjectPK" ON public."Subject"("subjectId");

-- changeset minem:1731596012693-33
ALTER TABLE public."Student_sections" ADD CONSTRAINT "FK3r6ky3jmnvp9jdghf204plpfo" FOREIGN KEY ("Student_studentNumber") REFERENCES public."Student" ("studentNumber");

-- changeset minem:1731596012693-34
ALTER TABLE public."Room_sections" ADD CONSTRAINT "FK793veds7ei29lro292bghuy2c" FOREIGN KEY ("sections_sectionId") REFERENCES public."Section" ("sectionId");

-- changeset minem:1731596012693-35
ALTER TABLE public."Section" ADD CONSTRAINT "FK84r0sw2v9ffilfbelme71aesf" FOREIGN KEY ("subject_subjectId") REFERENCES public."Subject" ("subjectId");

-- changeset minem:1731596012693-36
ALTER TABLE public."Student_sections" ADD CONSTRAINT "FK9d7decy3amli2v84d4768kyup" FOREIGN KEY ("sections_sectionId") REFERENCES public."Section" ("sectionId");

-- changeset minem:1731596012693-37
ALTER TABLE public."Faculty_sections" ADD CONSTRAINT "FKiwplbgjmenc392353417ssd6e" FOREIGN KEY ("Faculty_facultyNumber") REFERENCES public."Faculty" ("facultyNumber");

-- changeset minem:1731596012693-38
ALTER TABLE public."Student_subjectsTaken" ADD CONSTRAINT "FKj1xvryw4px1vn2qrncmwqbr0d" FOREIGN KEY ("subjectsTaken_subjectId") REFERENCES public."Subject" ("subjectId");

-- changeset minem:1731596012693-39
ALTER TABLE public."Subject_prerequisites" ADD CONSTRAINT "FKjh9swunepk192nvc2mkecjp8x" FOREIGN KEY ("prerequisites_subjectId") REFERENCES public."Subject" ("subjectId");

-- changeset minem:1731596012693-40
ALTER TABLE public."Section" ADD CONSTRAINT "FKkbid1s6kho0mr4j91eujnjkbs" FOREIGN KEY ("instructor_facultyNumber") REFERENCES public."Faculty" ("facultyNumber");

-- changeset minem:1731596012693-41
ALTER TABLE public."Subject_prerequisites" ADD CONSTRAINT "FKmcbbd7eg8kphn8n1a06b1r2ku" FOREIGN KEY ("Subject_subjectId") REFERENCES public."Subject" ("subjectId");

-- changeset minem:1731596012693-42
ALTER TABLE public."Student_subjectsTaken" ADD CONSTRAINT "FKp7jpp4d0c9nfy858tba9xpfw6" FOREIGN KEY ("Student_studentNumber") REFERENCES public."Student" ("studentNumber");

-- changeset minem:1731596012693-43
ALTER TABLE public."Faculty_sections" ADD CONSTRAINT "FKrywhmlockctsvh4xs72wtuegg" FOREIGN KEY ("sections_sectionId") REFERENCES public."Section" ("sectionId");

-- changeset minem:1731596012693-55
ALTER TABLE public.room_sections DROP CONSTRAINT room_sections_sections_section_id_key;

-- changeset minem:1731596012693-56
DROP TABLE public.student_subjects_taken;

-- changeset minem:1731596012693-57
ALTER TABLE public."Faculty" DROP COLUMN faculty_number;

-- changeset minem:1731596012693-58
ALTER TABLE public."Section" DROP COLUMN section_id;

-- changeset minem:1731596012693-59
ALTER TABLE public."Student" DROP COLUMN student_number;

-- changeset minem:1731596012693-60
ALTER TABLE public."Subject" DROP COLUMN subject_id;

-- changeset minem:1731596012693-61
ALTER TABLE public.section DROP COLUMN end_time;

-- changeset minem:1731596012693-62
ALTER TABLE public.faculty_sections DROP COLUMN faculty_faculty_number;

-- changeset minem:1731596012693-63
ALTER TABLE public.faculty DROP COLUMN first_name;

-- changeset minem:1731596012693-64
ALTER TABLE public.section DROP COLUMN instructor_faculty_number;

-- changeset minem:1731596012693-65
ALTER TABLE public.faculty DROP COLUMN last_name;

-- changeset minem:1731596012693-66
ALTER TABLE public.section DROP COLUMN number_of_students;

-- changeset minem:1731596012693-67
ALTER TABLE public.subject_prerequisites DROP COLUMN prerequisites_subject_id;

-- changeset minem:1731596012693-68
ALTER TABLE public.faculty_sections DROP COLUMN sections_section_id;

-- changeset minem:1731596012693-69
ALTER TABLE public.room_sections DROP COLUMN sections_section_id;

-- changeset minem:1731596012693-70
ALTER TABLE public.student_sections DROP COLUMN sections_section_id;

-- changeset minem:1731596012693-71
ALTER TABLE public.section DROP COLUMN start_time;

-- changeset minem:1731596012693-72
ALTER TABLE public.student_sections DROP COLUMN student_student_number;

-- changeset minem:1731596012693-73
ALTER TABLE public.section DROP COLUMN subject_subject_id;

-- changeset minem:1731596012693-74
ALTER TABLE public.subject_prerequisites DROP COLUMN subject_subject_id;

-- changeset minem:1731596012693-1
DO $$ DECLARE constraint_name varchar;
BEGIN
  SELECT tc.CONSTRAINT_NAME into strict constraint_name
    FROM INFORMATION_SCHEMA.TABLE_CONSTRAINTS tc
    WHERE CONSTRAINT_TYPE = 'PRIMARY KEY'
      AND TABLE_NAME = 'Faculty' AND TABLE_SCHEMA = 'public';
    EXECUTE 'alter table public."Faculty" drop constraint "' || constraint_name || '"';
END $$;

-- changeset minem:1731596012693-2
ALTER TABLE public."Faculty" ADD CONSTRAINT "FacultyPK" PRIMARY KEY ("facultyNumber");

-- changeset minem:1731596012693-3
DO $$ DECLARE constraint_name varchar;
BEGIN
  SELECT tc.CONSTRAINT_NAME into strict constraint_name
    FROM INFORMATION_SCHEMA.TABLE_CONSTRAINTS tc
    WHERE CONSTRAINT_TYPE = 'PRIMARY KEY'
      AND TABLE_NAME = 'Section' AND TABLE_SCHEMA = 'public';
    EXECUTE 'alter table public."Section" drop constraint "' || constraint_name || '"';
END $$;

-- changeset minem:1731596012693-4
ALTER TABLE public."Section" ADD CONSTRAINT "SectionPK" PRIMARY KEY ("sectionId");

-- changeset minem:1731596012693-5
DO $$ DECLARE constraint_name varchar;
BEGIN
  SELECT tc.CONSTRAINT_NAME into strict constraint_name
    FROM INFORMATION_SCHEMA.TABLE_CONSTRAINTS tc
    WHERE CONSTRAINT_TYPE = 'PRIMARY KEY'
      AND TABLE_NAME = 'Student' AND TABLE_SCHEMA = 'public';
    EXECUTE 'alter table public."Student" drop constraint "' || constraint_name || '"';
END $$;

-- changeset minem:1731596012693-6
ALTER TABLE public."Student" ADD CONSTRAINT "StudentPK" PRIMARY KEY ("studentNumber");

-- changeset minem:1731596012693-7
DO $$ DECLARE constraint_name varchar;
BEGIN
  SELECT tc.CONSTRAINT_NAME into strict constraint_name
    FROM INFORMATION_SCHEMA.TABLE_CONSTRAINTS tc
    WHERE CONSTRAINT_TYPE = 'PRIMARY KEY'
      AND TABLE_NAME = 'Subject' AND TABLE_SCHEMA = 'public';
    EXECUTE 'alter table public."Subject" drop constraint "' || constraint_name || '"';
END $$;

-- changeset minem:1731596012693-8
ALTER TABLE public."Subject" ADD CONSTRAINT "SubjectPK" PRIMARY KEY ("subjectId");

