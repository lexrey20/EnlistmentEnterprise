package com.orangeandbronze.enlistment.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToMany;

import java.util.Collection;
import java.util.HashSet;
import java.util.Objects;

import static org.apache.commons.lang3.Validate.*;
@Entity
public class Faculty {
    @Id
    private final int facultyNumber;
    private final String firstName;
    private final String lastName;

    @ManyToMany
    private final Collection<Section> sections = new HashSet<>(); // List of sections this faculty is associated with

    Faculty(int facultyNumber, String firstName, String lastName) {
        isTrue(facultyNumber >= 0, "facultyNumber must be non-negative, was: " + facultyNumber);
        notBlank(firstName, "firstName must not be blank");
        notBlank(lastName, "lastName must not be blank");

        this.facultyNumber = facultyNumber;
        this.firstName = firstName;
        this.lastName = lastName;
    }

    public int getFacultyNumber() {
        return facultyNumber;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    void addSection(Section newSection) {
        notNull(newSection, "newSection can't be null");
        sections.forEach(currSection -> currSection.checkForInstructorScheduleConflict(newSection));
        sections.add(newSection);
    }

    @Override
    public String toString() {
        return "Faculty# " + facultyNumber + ": " + firstName + " " + lastName;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Faculty faculty = (Faculty) o;
        return facultyNumber == faculty.facultyNumber;
    }

    @Override
    public int hashCode() {
        return Objects.hash(facultyNumber, firstName, lastName);
    }

    // For JPA only!
    private Faculty() {
        facultyNumber = -1;
        firstName = null;
        lastName = null;
    }


}