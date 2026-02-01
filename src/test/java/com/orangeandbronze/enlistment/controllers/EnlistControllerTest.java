package com.orangeandbronze.enlistment.controllers;

import com.orangeandbronze.enlistment.domain.*;
import org.hibernate.*;
import org.junit.jupiter.api.*;

import jakarta.persistence.*;
import java.util.*;

import static com.orangeandbronze.enlistment.domain.TestUtils.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;


class EnlistControllerTest {

    @Test
    void enlistOrCancel_enlist_student_in_section() {
        // Given an EnlistController with the logged-in student object in session
        // and a sectionID param and UserAction.ENLIST param
        EnlistController controller = new EnlistController();
        Student student = mock(Student.class);

        SectionRepository sectionRepository = mock(SectionRepository.class);
        controller.setSectionRepo(sectionRepository);

        EntityManager entityManager = mock(EntityManager.class);
        controller.setEntityManager(entityManager);
        Session session = mock(Session.class);
        when(entityManager.unwrap(Session.class)).thenReturn(session);

        Section section = newDefaultSection();

        when(sectionRepository.findById(DEFAULT_SECTION_ID)).thenReturn(Optional.of(section));

        StudentRepository studentRepository = mock(StudentRepository.class);
        controller.setStudentRepo(studentRepository);

        // When enlistOrCancel() method is called with the above arguments
        String response = controller.enlistOrCancel(student, DEFAULT_SECTION_ID, UserAction.ENLIST);

        // Then
        // fetch a section object based on the sectionId
        verify(sectionRepository).findById(DEFAULT_SECTION_ID);
        // reconnect student to hibernate session
        verify(session).update(student);
        // have student enlist in the section
        verify(student).enlist(section);
        // save student
        verify(studentRepository).save(student);
        // save section
        verify(sectionRepository).save(section);
        // should refresh the enlist page
        assertEquals("redirect:enlist", response);
    }

    @Test
    void enlistOrCancel_cancel_student_in_section() {
        // Given an EnlistController with the logged-in student object in session
        // and a sectionID param and UserAction.CANCEL param
        EnlistController controller = new EnlistController();
        Student student = mock(Student.class);

        SectionRepository sectionRepository = mock(SectionRepository.class);
        controller.setSectionRepo(sectionRepository);

        EntityManager entityManager = mock(EntityManager.class);
        controller.setEntityManager(entityManager);
        Session session = mock(Session.class);
        when(entityManager.unwrap(Session.class)).thenReturn(session);

        Section section = newDefaultSection();

        // Assume the section is already enlisted by the student
        when(sectionRepository.findById(DEFAULT_SECTION_ID)).thenReturn(Optional.of(section));
        when(student.getSections()).thenReturn(Collections.singletonList(section)); // Simulate that the student is enlisted in this section

        StudentRepository studentRepository = mock(StudentRepository.class);
        controller.setStudentRepo(studentRepository);

        // When enlistOrCancel() method is called with the above arguments
        String response = controller.enlistOrCancel(student, DEFAULT_SECTION_ID, UserAction.CANCEL);

        // Then
        // fetch a section object based on the sectionId
        verify(sectionRepository).findById(DEFAULT_SECTION_ID);
        // reconnect student to hibernate session
        verify(session).update(student);
        // have student cancel the enlistment in the section
        verify(student).cancel(section);
        // save student
        verify(studentRepository).save(student);
        // save section
        verify(sectionRepository).save(section);
        // should refresh the enlist page
        assertEquals("redirect:enlist", response);
    }


}
