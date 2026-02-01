package com.orangeandbronze.enlistment.controllers;

import com.orangeandbronze.enlistment.domain.*;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.*;
import org.springframework.boot.test.autoconfigure.web.servlet.*;
import org.springframework.boot.test.context.*;
import org.springframework.jdbc.core.*;
import org.springframework.test.annotation.*;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.*;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.*;

import java.time.*;
import java.util.*;
import java.util.concurrent.*;

import static com.orangeandbronze.enlistment.controllers.UserAction.*;
import static com.orangeandbronze.enlistment.domain.TestUtils.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;


@Testcontainers
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
@AutoConfigureMockMvc
@SpringBootTest
class EnlistControllerIT extends AbstractControllerIT {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private StudentRepository studentRepository;

    @Test
    void enlist_student_in_section() throws Exception {
        // Given in the DB: a student record & a section record, no conflicts, prereqs taken
        String sqlInsertStudent = """
                INSERT INTO student (student_number, firstname, lastname)
                VALUES (?, ?, ?)
                """;

        jdbcTemplate.update(sqlInsertStudent,DEFAULT_STUDENT_NUMBER, "firstname", "lastname");

        // insert room
        String roomName = "Room101";
        jdbcTemplate.update("INSERT INTO room (name, capacity) VALUES (?, ?)", roomName, 10);
        // insert subject
        jdbcTemplate.update("INSERT INTO subject (subject_id) VALUES (?)", DEFAULT_SUBJECT_ID);
        String sqlInsertSection = """
                INSERT INTO section (section_id, number_of_students, days,
                start_time, end_time, room_name, subject_subject_id)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """;
        jdbcTemplate.update(sqlInsertSection, DEFAULT_SECTION_ID, 0, Days.MTH.ordinal(),
                LocalTime.of(9,0), LocalTime.of(10,0),
                roomName, DEFAULT_SUBJECT_ID);

        // When the POST method on path "/enlist" is invoked
        // with the "sectionId" parameter matching the section ID in the section record
        // and with UserAction parameter "Enlist"
        // and a student object is in session corresponding to the student record
        Student student = studentRepository.findById(DEFAULT_STUDENT_NUMBER).orElseThrow();
        mockMvc.perform(post("/enlist")
                .sessionAttr("student", student)
                .param("sectionId", DEFAULT_SECTION_ID)
                .param("userAction", UserAction.ENLIST.name()));

        // Then a new record in the student_sections table should be created
        // containing the corresponding studentNumber and sectionId
        String sqlAssert = """
        SELECT COUNT(*) FROM student_sections WHERE student_student_number = ?
        AND sections_section_id = ?
        """;
        int recordCount = jdbcTemplate.queryForObject(sqlAssert, Integer.class,
                DEFAULT_STUDENT_NUMBER, DEFAULT_SECTION_ID);

        assertEquals(1, recordCount);
    }


    @Test
    void cancel_student_in_section() throws Exception {
        // Given in the DB: a student record & a section record, with the student already enlisted in the section
        String sqlInsertStudent = """
        INSERT INTO student (student_number, firstname, lastname)
        VALUES (?, ?, ?)
        """;

        jdbcTemplate.update(sqlInsertStudent, DEFAULT_STUDENT_NUMBER, "firstname", "lastname");

        // Insert room and subject
        String roomName = "Room101";
        jdbcTemplate.update("INSERT INTO room (name, capacity) VALUES (?, ?)", roomName, 10);
        jdbcTemplate.update("INSERT INTO subject (subject_id) VALUES (?)", DEFAULT_SUBJECT_ID);

        // Insert section with the student already enlisted
        String sqlInsertSection = """
        INSERT INTO section (section_id, number_of_students, days,
        start_time, end_time, room_name, subject_subject_id)
        VALUES (?, ?, ?, ?, ?, ?, ?)
        """;
        jdbcTemplate.update(sqlInsertSection, DEFAULT_SECTION_ID, 1, Days.MTH.ordinal(),
                LocalTime.of(9, 0), LocalTime.of(10, 0),
                roomName, DEFAULT_SUBJECT_ID);

        // Enlist the student first
        mockMvc.perform(post("/enlist")
                .sessionAttr("student", studentRepository.findById(DEFAULT_STUDENT_NUMBER).orElseThrow())
                .param("sectionId", DEFAULT_SECTION_ID)
                .param("userAction", UserAction.ENLIST.name()));

        // Get the count before canceling
        String sqlCount = """
        SELECT COUNT(*) FROM student_sections WHERE sections_section_id = ?
        """;
        int initialCount = jdbcTemplate.queryForObject(sqlCount, Integer.class, DEFAULT_SECTION_ID);

        // When the POST method on path "/enlist" is invoked for canceling
        // with the sectionId parameter matching the section ID in the section record
        // and with UserAction parameter "Cancel"
        mockMvc.perform(post("/enlist")
                .sessionAttr("student", studentRepository.findById(DEFAULT_STUDENT_NUMBER).orElseThrow())
                .param("sectionId", DEFAULT_SECTION_ID)
                .param("userAction", UserAction.CANCEL.name()));

        // Then the count in the student_sections table should decrease by 1
        int finalCount = jdbcTemplate.queryForObject(sqlCount, Integer.class, DEFAULT_SECTION_ID);

        // Assert that the count has decreased by 1
        assertEquals(initialCount - 1, finalCount);
    }

    private final static int FIRST_STUDENT_ID = 11;
    private final static int NUMBER_OF_STUDENTS = 5;
    private final static int LAST_STUDENT_NUMBER = FIRST_STUDENT_ID + NUMBER_OF_STUDENTS - 1;

    private void insertManyStudents() {
        List<Object[]> batchArgs = new ArrayList<>();
        for (int i = FIRST_STUDENT_ID; i <= LAST_STUDENT_NUMBER; i++) {
            batchArgs.add(new Object[]{i, "firstname", "lastname"});
        }
        jdbcTemplate.batchUpdate("INSERT INTO student(student_number, firstname, lastname) VALUES (?, ?, ?)", batchArgs);
    }

    private void insertNewDefaultSectionWithCapacity(int capacity) {
        final String roomName = "roomName";
        jdbcTemplate.update("INSERT INTO room (name, capacity) VALUES (?, ?)", roomName, capacity);
        jdbcTemplate.update("INSERT INTO subject (subject_id) VALUES (?)", DEFAULT_SUBJECT_ID);
        jdbcTemplate.update(
                "INSERT INTO section (section_id, number_of_students, days, start_time, end_time, room_name, subject_subject_id, version)" +
                        " VALUES (?, ?, ?, ?, ?, ?, ?, ?)",
                DEFAULT_SECTION_ID, 0, Days.MTH.ordinal(), LocalTime.of(9, 0), LocalTime.of(10, 0), roomName, DEFAULT_SUBJECT_ID, 0);
    }

    private void assertNumberOfStudentsSuccessfullyEnlistedInDefaultSection(int expectedCount) {
        assertAll(
                () -> {
                    int numStudentSectionAssociations = jdbcTemplate.queryForObject(
                            "SELECT COUNT(*) FROM student_sections WHERE sections_section_id = ?", Integer.class, DEFAULT_SECTION_ID);
                    assertEquals(expectedCount, numStudentSectionAssociations);
                },
                () -> {
                    int numStudentsInSectionField = jdbcTemplate.queryForObject("SELECT number_of_students FROM section WHERE section_id = ?",
                            Integer.class, DEFAULT_SECTION_ID);
                    assertEquals(expectedCount, numStudentsInSectionField);
                }
        );
    }

    @Test
    void enlist_concurrent_separate_section_instances_representing_same_record_students_beyond_capacity() throws Exception {
        // Given a single section record with capacity 1, and several student records
        insertManyStudents();
        final int capacity = 1;
        insertNewDefaultSectionWithCapacity(capacity);

        // When each student enlists in that same section
        startEnlistmentThreads();

        // Then only one student should be able to enlist
        assertNumberOfStudentsSuccessfullyEnlistedInDefaultSection(capacity);
    }


    @Test
    void enlist_concurrently_same_section_enough_capacity() throws Exception {
        insertManyStudents();
        insertNewDefaultSectionWithCapacity(NUMBER_OF_STUDENTS);
        startEnlistmentThreads();
        assertNumberOfStudentsSuccessfullyEnlistedInDefaultSection(NUMBER_OF_STUDENTS);
    }



    @Test
    void enlist_student_in_overlapping_section() throws Exception {
        // Given in the DB: a student record & two overlapping section records
        String sqlInsertStudent = """
    INSERT INTO student (student_number, firstname, lastname)
    VALUES (?, ?, ?)
    """;
        jdbcTemplate.update(sqlInsertStudent, DEFAULT_STUDENT_NUMBER, "firstname", "lastname");

        // Insert rooms
        String roomName = "Room305", roomName2 = "Room1107";
        jdbcTemplate.update("INSERT INTO room (name, capacity) VALUES (?, ?)", roomName, 10);
        jdbcTemplate.update("INSERT INTO room (name, capacity) VALUES (?, ?)", roomName2, 10);

        // Insert subjects
        jdbcTemplate.update("INSERT INTO subject (subject_id) VALUES (?)", "Stat2");
        jdbcTemplate.update("INSERT INTO subject (subject_id) VALUES (?)", "Comp1");

        // Insert two overlapping sections
        String sqlInsertSection = """
    INSERT INTO section (section_id, number_of_students, days,
    start_time, end_time, room_name, subject_subject_id)
    VALUES (?, ?, ?, ?, ?, ?, ?)
    """;
        jdbcTemplate.update(sqlInsertSection, DEFAULT_SECTION_ID, 0, Days.MTH.ordinal(),
                LocalTime.of(9,0), LocalTime.of(11,0), roomName, "Stat2");
        jdbcTemplate.update(sqlInsertSection, "CODE", 0, Days.MTH.ordinal(),
                LocalTime.of(10,0), LocalTime.of(11,0), roomName, "Comp1");

        Student student = studentRepository.findById(DEFAULT_STUDENT_NUMBER).orElseThrow();
        //CountDownLatch latch = new CountDownLatch(1);

        // Shared container for possible exceptions
        final List<Exception> thrownExceptions = new ArrayList<>();

        mockMvc.perform(post("/enlist")
                .sessionAttr("student", student)
                .param("sectionId", DEFAULT_SECTION_ID)
                .param("userAction", UserAction.ENLIST.name()));

        mockMvc.perform(post("/enlist")
                .sessionAttr("student", student)
                .param("sectionId", "CODE")
                .param("userAction", UserAction.ENLIST.name()))
                .andExpect(result -> assertTrue(result.getResolvedException() instanceof EnlistmentException));

    }

    @Test
    void enlist_student_in_non_overlapping_section() throws Exception {
        // Given in the DB: a student record & two overlapping section records
        String sqlInsertStudent = """
    INSERT INTO student (student_number, firstname, lastname)
    VALUES (?, ?, ?)
    """;
        jdbcTemplate.update(sqlInsertStudent, DEFAULT_STUDENT_NUMBER, "firstname", "lastname");

        // Insert rooms
        String roomName = "Room305", roomName2 = "Room1107";
        jdbcTemplate.update("INSERT INTO room (name, capacity) VALUES (?, ?)", roomName, 10);
        jdbcTemplate.update("INSERT INTO room (name, capacity) VALUES (?, ?)", roomName2, 10);

        // Insert subjects
        jdbcTemplate.update("INSERT INTO subject (subject_id) VALUES (?)", "Stat2");
        jdbcTemplate.update("INSERT INTO subject (subject_id) VALUES (?)", "Comp1");

        // Insert two overlapping sections
        String sqlInsertSection = """
    INSERT INTO section (section_id, number_of_students, days,
    start_time, end_time, room_name, subject_subject_id)
    VALUES (?, ?, ?, ?, ?, ?, ?)
    """;
        jdbcTemplate.update(sqlInsertSection, DEFAULT_SECTION_ID, 0, Days.MTH.ordinal(),
                LocalTime.of(9,0), LocalTime.of(11,0), roomName, "Stat2");
        jdbcTemplate.update(sqlInsertSection, "CODE", 0, Days.TF.ordinal(),
                LocalTime.of(10,0), LocalTime.of(11,0), roomName, "Comp1");

        Student student = studentRepository.findById(DEFAULT_STUDENT_NUMBER).orElseThrow();
        //CountDownLatch latch = new CountDownLatch(1);

        // Shared container for possible exceptions
        final List<Exception> thrownExceptions = new ArrayList<>();

        mockMvc.perform(post("/enlist")
                .sessionAttr("student", student)
                .param("sectionId", DEFAULT_SECTION_ID)
                .param("userAction", UserAction.ENLIST.name()));

        mockMvc.perform(post("/enlist")
                        .sessionAttr("student", student)
                        .param("sectionId", "CODE")
                        .param("userAction", UserAction.ENLIST.name()));


        String sqlAssert = """
        SELECT COUNT(*) FROM student_sections WHERE student_student_number = ?
        AND sections_section_id = ?
        """;
        int recordCountSec1 = jdbcTemplate.queryForObject(sqlAssert, Integer.class,
                DEFAULT_STUDENT_NUMBER, DEFAULT_SECTION_ID);
        int recordCountSec2 = jdbcTemplate.queryForObject(sqlAssert, Integer.class,
                DEFAULT_STUDENT_NUMBER, "CODE");

        assertAll(
                ()-> assertEquals(1, recordCountSec1),
                () -> assertEquals(1, recordCountSec2)
        );

    }



    private void startEnlistmentThreads() throws Exception {
        CountDownLatch latch = new CountDownLatch(1);
        for (int i = FIRST_STUDENT_ID; i <= LAST_STUDENT_NUMBER; i++) {
            final int studentNo = i;
            new EnlistmentThreads(studentRepository.findById(studentNo).orElseThrow(() ->
                    new NoSuchElementException("No student w/ student num " + studentNo + " found in DB.")),
                    latch, mockMvc).start();
        }
        latch.countDown();
        Thread.sleep(5000); // wait time to allow all the threads to finish
    }

    private static class EnlistmentThreads extends Thread {
        private final Student student;
        private final CountDownLatch latch;
        private final MockMvc mockMvc;

        public EnlistmentThreads(Student student, CountDownLatch latch, MockMvc mockMvc) {
            this.student = student;
            this.latch = latch;
            this.mockMvc = mockMvc;
        }

        @Override
        public void run() {
            try {
                latch.await(); // The thread keeps waiting till it is informed
                mockMvc.perform(post("/enlist").sessionAttr("student", student)
                        .param("sectionId", DEFAULT_SECTION_ID).param("userAction", ENLIST.name()));
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
    }

}
