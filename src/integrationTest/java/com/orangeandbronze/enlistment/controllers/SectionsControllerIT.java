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

import java.util.concurrent.*;

import static com.orangeandbronze.enlistment.domain.Days.MTH;
import static com.orangeandbronze.enlistment.domain.TestUtils.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Testcontainers
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
@AutoConfigureMockMvc
@SpringBootTest
class SectionsControllerIT extends AbstractControllerIT {
    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private MockMvc mockMvc;



    @Test
    void createSection_save_to_db() throws Exception {
        // Given: Insert necessary data for subject and room into the database
        String subjectId = "MATH101";
        String roomName = "Room101";
        String sectionId = "SEC123";
        String admin = "admin";

        // Insert room
        jdbcTemplate.update("INSERT INTO room (name, capacity) VALUES (?, ?)", roomName, 20);
        // Insert subject
        jdbcTemplate.update("INSERT INTO subject (subject_id) VALUES (?)", subjectId);
        // Insert faculty
        jdbcTemplate.update("INSERT INTO faculty (faculty_number) VALUES (?)", DEFAULT_FACULTY_NUMBER);

        // Define other test data for the new section
        Days days = MTH;
        String startTime = "10:00";
        String endTime = "12:00";

        // When: Perform the POST request to create a section
        mockMvc.perform(post("/sections")
                        .sessionAttr("admin", admin)
                        .param("sectionId", sectionId)
                        .param("subjectId", subjectId)
                        .param("days", days.name())
                        .param("start", startTime)
                        .param("end", endTime)
                        .param("roomName", roomName)
                        .param("facultyNumber", String.valueOf(DEFAULT_FACULTY_NUMBER)))
                .andExpect(status().is3xxRedirection());

        // Then: Verify that the section was saved in the database
        String sqlAssert = "SELECT COUNT(*) FROM section WHERE section_id = ?";
        int recordCount = jdbcTemplate.queryForObject(sqlAssert, Integer.class, sectionId);

        assertEquals(1, recordCount, "Section should be saved in the database");
    }

    @Test
    void createSection_save_to_db_with_multiple_threads_same_section() throws Exception {
        CountDownLatch startLatch = new CountDownLatch(1); // control when both threads start
        CountDownLatch endLatch = new CountDownLatch(3); // wait for both threads to complete
        String subjectId = "MATH101";
        String roomName = "Room101";
        String sectionId = "SEC123";
        String admin_1 = "admin1";
        String admin_2 = "admin2";
        String admin_3 = "admin3";

        // Insert room
        jdbcTemplate.update("INSERT INTO room (name, capacity) VALUES (?, ?)", roomName, 20);
        // Insert subject
        jdbcTemplate.update("INSERT INTO subject (subject_id) VALUES (?)", subjectId);
        // Insert faculty
        jdbcTemplate.update("INSERT INTO faculty (faculty_number) VALUES (?)", DEFAULT_FACULTY_NUMBER);

        Days days = MTH;
        String startTime = "10:00";
        String endTime = "12:00";

        // create threads to simulate admins saving the section concurrently
        Runnable admin1 = () -> {
            try {
                startLatch.await();
                mockMvc.perform(post("/sections")
                                .sessionAttr("admin", admin_1)
                                .param("sectionId", sectionId)
                                .param("subjectId", subjectId)
                                .param("days", days.name())
                                .param("start", startTime)
                                .param("end", endTime)
                                .param("roomName", roomName)
                                .param("facultyNumber", String.valueOf(DEFAULT_FACULTY_NUMBER)))
                        .andExpect(status().is3xxRedirection());
            } catch (Exception e) {
                // Handle error gracefully and fail the test if necessary
                fail("Admin 1 failed to create section");
            } finally {
                endLatch.countDown(); // Decrement the latch to indicate completion
            }
        };

        Runnable admin2 = () -> {
            try {
                startLatch.await();
                mockMvc.perform(post("/sections")
                                .sessionAttr("admin", admin_2)
                                .param("sectionId", sectionId)
                                .param("subjectId", subjectId)
                                .param("days", days.name())
                                .param("start", startTime)
                                .param("end", endTime)
                                .param("roomName", roomName)
                                .param("facultyNumber", String.valueOf(DEFAULT_FACULTY_NUMBER)))
                        .andExpect(status().is3xxRedirection());
            } catch (Exception e) {
                // Handle error gracefully and fail the test if necessary
                fail("Admin 2 failed to create section");
            } finally {
                endLatch.countDown(); // Decrement the latch to indicate completion
            }
        };

        Runnable admin3 = () -> {
            try {
                startLatch.await();
                mockMvc.perform(post("/sections")
                                .sessionAttr("admin", admin_3)
                                .param("sectionId", sectionId)
                                .param("subjectId", subjectId)
                                .param("days", days.name())
                                .param("start", startTime)
                                .param("end", endTime)
                                .param("roomName", roomName)
                                .param("facultyNumber", String.valueOf(DEFAULT_FACULTY_NUMBER)))
                        .andExpect(status().is3xxRedirection());
            } catch (Exception e) {
                // Handle error gracefully and fail the test if necessary
                fail("Admin 2 failed to create section");
            } finally {
                endLatch.countDown(); // Decrement the latch to indicate completion
            }
        };

        // Start both admin threads to perform the section creation concurrently
        Thread thread1 = new Thread(admin1);
        Thread thread2 = new Thread(admin2);
        Thread thread3 = new Thread(admin3);
        thread1.start();
        thread2.start();
        thread3.start();


        startLatch.countDown();  // start threads at the same time, with the startLatch.await() in try block

        endLatch.await();  // wait for both threads

        // check if the section was saved in the database
        String sqlAssert = "SELECT COUNT(*) FROM section WHERE section_id = ?";
        int recordCount = jdbcTemplate.queryForObject(sqlAssert, Integer.class, sectionId);

        // only one section must be saved
        assertEquals(1, recordCount, "Section should be saved in the database");
    }

    @Test
    void createSection_save_to_db_with_multiple_threads_same_room_and_schedule_same_section_id() throws Exception {
        CountDownLatch startLatch = new CountDownLatch(1); // control when both threads start
        CountDownLatch endLatch = new CountDownLatch(2); // wait for both threads to complete
        String subjectId = "MATH101";
        String roomName = "Room101";
        String sectionId_1 = "SEC123";
        String admin_1 = "admin1";
        String admin_2 = "admin2";

        // Insert room
        jdbcTemplate.update("INSERT INTO room (name, capacity) VALUES (?, ?)", roomName, 20);
        // Insert subject
        jdbcTemplate.update("INSERT INTO subject (subject_id) VALUES (?)", subjectId);
        // Insert faculty
        jdbcTemplate.update("INSERT INTO faculty (faculty_number) VALUES (?)", DEFAULT_FACULTY_NUMBER);

        Days days = MTH;
        String startTime = "10:00";
        String endTime = "12:00";

        // create threads to simulate admins saving the section concurrently
        Runnable admin1 = () -> {
            try {
                startLatch.await();
                mockMvc.perform(post("/sections")
                                .sessionAttr("admin", admin_1)
                                .param("sectionId", sectionId_1)
                                .param("subjectId", subjectId)
                                .param("days", days.name())
                                .param("start", startTime)
                                .param("end", endTime)
                                .param("roomName", roomName)
                                .param("facultyNumber", String.valueOf(DEFAULT_FACULTY_NUMBER)))
                        .andExpect(status().is3xxRedirection());
            } catch (Exception e) {
                // Handle error gracefully and fail the test if necessary
                fail("Admin 1 failed to create section");
            } finally {
                endLatch.countDown(); // Decrement the latch to indicate completion
            }
        };

        Runnable admin2 = () -> {
            try {
                startLatch.await();
                mockMvc.perform(post("/sections")
                                .sessionAttr("admin", admin_2)
                                .param("sectionId", sectionId_1)
                                .param("subjectId", subjectId)
                                .param("days", days.name())
                                .param("start", startTime)
                                .param("end", endTime)
                                .param("roomName", roomName)
                                .param("facultyNumber", String.valueOf(DEFAULT_FACULTY_NUMBER)))
                        .andExpect(status().is3xxRedirection());
            } catch (Exception e) {
                // Handle error gracefully and fail the test if necessary
                fail("Admin 2 failed to create section");
            } finally {
                endLatch.countDown(); // Decrement the latch to indicate completion
            }
        };

        // Start both admin threads to perform the section creation concurrently
        Thread thread1 = new Thread(admin1);
        Thread thread2 = new Thread(admin2);
        thread1.start();
        thread2.start();

        startLatch.countDown();  // start threads at the same time, with the startLatch.await() in try block

        endLatch.await();  // wait for both threads

        // check if the section was saved in the database
        String sqlAssert = "SELECT COUNT(*) FROM section WHERE section_id = ?";
        int recordCount_1 = jdbcTemplate.queryForObject(sqlAssert, Integer.class, sectionId_1);
        // only one section must be saved
        assertEquals(recordCount_1, 1);
    }

    @Test
    void createSection_save_to_db_with_same_room_and_schedule_different_section_ids() throws Exception {
        String subjectId = "MATH101";
        String roomName = "Room101";
        String sectionId_1 = "SEC123";
        String sectionId_2 = "SEC124";  // Different section ID
        String admin_1 = "admin1";
        String admin_2 = "admin2";

        // Insert room
        jdbcTemplate.update("INSERT INTO room (name, capacity) VALUES (?, ?)", roomName, 20);
        // Insert subject
        jdbcTemplate.update("INSERT INTO subject (subject_id) VALUES (?)", subjectId);
        // Insert faculty
        jdbcTemplate.update("INSERT INTO faculty (faculty_number) VALUES (?)", DEFAULT_FACULTY_NUMBER);

        Days days = MTH;
        String startTime = "10:00";
        String endTime = "12:00";

        // Create threads to simulate admins saving the section concurrently
        try {
            mockMvc.perform(post("/sections")
                            .sessionAttr("admin", admin_1)
                            .param("sectionId", sectionId_1)
                            .param("subjectId", subjectId)
                            .param("days", days.name())
                            .param("start", startTime)
                            .param("end", endTime)
                            .param("roomName", roomName)
                            .param("facultyNumber", String.valueOf(DEFAULT_FACULTY_NUMBER)))
                    .andExpect(status().is3xxRedirection());
        } catch (Exception e) {
            fail("Admin 1 failed to create section");
        }

        try {
            mockMvc.perform(post("/sections")
                            .sessionAttr("admin", admin_2)
                            .param("sectionId", sectionId_2)
                            .param("subjectId", subjectId)
                            .param("days", days.name())
                            .param("start", startTime)
                            .param("end", endTime)
                            .param("roomName", roomName)
                            .param("facultyNumber", String.valueOf(DEFAULT_FACULTY_NUMBER)))
                    .andExpect(status().is3xxRedirection());
        } catch (Exception e) {
            fail("Admin 2 failed to create section");
        }

        // Check if the section was saved in the database
        String sqlAssert = "SELECT COUNT(*) FROM section WHERE section_id = ?";
        int recordCount_1 = jdbcTemplate.queryForObject(sqlAssert, Integer.class, sectionId_1);
        int recordCount_2 = jdbcTemplate.queryForObject(sqlAssert, Integer.class, sectionId_2);
        // only one section must be saved
        assertNotEquals(recordCount_1, recordCount_2);
    }

    @Test
    void createSection_save_to_db_with_multiple_threads_same_room_and_schedule_but_different_section_ids() throws Exception {
        CountDownLatch startLatch = new CountDownLatch(1); // control when both threads start
        CountDownLatch endLatch = new CountDownLatch(2); // wait for both threads to complete
        String subjectId = "MATH101";
        String roomName = "Room101";
        String sectionId_1 = "SEC123";
        String sectionId_2 = "SEC124";  // Different section ID
        String admin_1 = "admin1";
        String admin_2 = "admin2";

        // Insert room
        jdbcTemplate.update("INSERT INTO room (name, capacity) VALUES (?, ?)", roomName, 20);
        // Insert subject
        jdbcTemplate.update("INSERT INTO subject (subject_id) VALUES (?)", subjectId);
        // Insert faculty
        jdbcTemplate.update("INSERT INTO faculty (faculty_number) VALUES (?)", DEFAULT_FACULTY_NUMBER);

        Days days = MTH;
        String startTime = "10:00";
        String endTime = "12:00";

        // Create threads to simulate admins saving the section concurrently
        Runnable admin1 = () -> {
            try {
                startLatch.await();
                mockMvc.perform(post("/sections")
                                .sessionAttr("admin", admin_1)
                                .param("sectionId", sectionId_1)
                                .param("subjectId", subjectId)
                                .param("days", days.name())
                                .param("start", startTime)
                                .param("end", endTime)
                                .param("roomName", roomName)
                                .param("facultyNumber", String.valueOf(DEFAULT_FACULTY_NUMBER)))
                        .andExpect(status().is3xxRedirection());
            } catch (Exception e) {
                fail("Admin 1 failed to create section");
            } finally {
                endLatch.countDown(); // Decrement the latch to indicate completion
            }
        };

        Runnable admin2 = () -> {
            try {
                startLatch.await();
                mockMvc.perform(post("/sections")
                                .sessionAttr("admin", admin_2)
                                .param("sectionId", sectionId_2)
                                .param("subjectId", subjectId)
                                .param("days", days.name())
                                .param("start", startTime)
                                .param("end", endTime)
                                .param("roomName", roomName)
                                .param("facultyNumber", String.valueOf(DEFAULT_FACULTY_NUMBER)))
                        .andExpect(status().is3xxRedirection());
            } catch (Exception e) {
                fail("Admin 2 failed to create section");
            } finally {
                endLatch.countDown(); // Decrement the latch to indicate completion
            }
        };

        // Start both admin threads to perform the section creation concurrently
        Thread thread1 = new Thread(admin1);
        Thread thread2 = new Thread(admin2);
        thread1.start();
        thread2.start();

        startLatch.countDown();  // start threads at the same time

        endLatch.await();  // wait for both threads to finish


        // Check if the section was saved in the database
        String sqlAssert = "SELECT COUNT(*) FROM section WHERE section_id = ?";
        int recordCount_1 = jdbcTemplate.queryForObject(sqlAssert, Integer.class, sectionId_1);
        int recordCount_2 = jdbcTemplate.queryForObject(sqlAssert, Integer.class, sectionId_2);
        // only one section must be saved
        assertNotEquals(recordCount_1, recordCount_2);
    }


}
