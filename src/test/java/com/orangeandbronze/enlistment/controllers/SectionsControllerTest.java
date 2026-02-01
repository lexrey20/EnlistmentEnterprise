package com.orangeandbronze.enlistment.controllers;

import com.orangeandbronze.enlistment.domain.*;
import org.junit.jupiter.api.*;
import org.springframework.web.servlet.mvc.support.*;

import java.util.*;

import static com.orangeandbronze.enlistment.domain.Days.MTH;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static com.orangeandbronze.enlistment.domain.TestUtils.*;

class SectionsControllerTest {

    @Test
    void createSection_save_new_section_to_repository() {
        // Given the controller, repositories & valid parameter arguments for creating a section
        SectionsController controller = new SectionsController();

        SectionRepository sectionRepository = mock(SectionRepository.class);
        RoomRepository roomRepository = mock(RoomRepository.class);
        SubjectRepository subjectRepository = mock(SubjectRepository.class);
        AdminRepository adminRepository = mock(AdminRepository.class);
        FacultyRepository facultyRepository = mock(FacultyRepository.class);

        when(facultyRepository.findById(DEFAULT_FACULTY_NUMBER)).thenReturn(Optional.of(DEFAULT_FACULTY));

        controller.setSectionRepo(sectionRepository);
        controller.setRoomRepo(roomRepository);
        controller.setSubjectRepo(subjectRepository);
        controller.setAdminRepo(adminRepository);
        controller.setFacultyRepo(facultyRepository);

        RedirectAttributes redirectAttrs = mock(RedirectAttributes.class);
        String sectionId = DEFAULT_SECTION_ID;
        String subjectId = DEFAULT_SUBJECT_ID;
        String roomName = "X"; // Room "X" is used in the `newDefaultSection` setup
        Days days = MTH;
        String start = "08:30";
        String end = "10:00";

        // Mock behavior for roomRepository to return a Room when queried
        Room mockRoom = new Room(roomName, 30); // Assuming a capacity of 30, modify as necessary
        when(roomRepository.findById(roomName)).thenReturn(Optional.of(mockRoom));

        // Mock behavior for subjectRepository to return a Subject when queried
        when(subjectRepository.findById(subjectId)).thenReturn(Optional.of(DEFAULT_SUBJECT));

        // When the controller receives the arguments
        String result = controller.createSection(sectionId, subjectId, days, DEFAULT_FACULTY_NUMBER, start, end, roomName, redirectAttrs);

        // Then
        // - it should retrieve the entities from the db, create a new section
        verify(roomRepository).findById(roomName);
        verify(subjectRepository).findById(subjectId);
        // - save the section in the db
        verify(sectionRepository).save(any(Section.class));
        // - set a flash attribute called "sectionSuccessMessage" with the message "Successfully created new section " + sectionId
        verify(redirectAttrs).addFlashAttribute("sectionSuccessMessage", "Successfully created new section " + sectionId);
        // - return the string value "redirect:sections" to redirect to the GET method
        assertEquals("redirect:sections", result);
    }
}
