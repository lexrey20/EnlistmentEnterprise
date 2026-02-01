package com.orangeandbronze.enlistment.domain;

import org.hibernate.annotations.*;

import jakarta.persistence.*;
import jakarta.persistence.Entity;
import java.util.*;
import java.util.concurrent.locks.*;

import static org.apache.commons.lang3.StringUtils.*;
import static org.apache.commons.lang3.Validate.*;

@Entity
public class Section {
    @Id
    private final String sectionId;
    @ManyToOne
    private final Subject subject;
    @Embedded
    private final Schedule schedule;
    @ManyToOne
    private final Room room;
    @ManyToOne
    private final Faculty instructor;
    private int numberOfStudents = 0;

    @Version
    @ColumnDefault("0")
    private int version = 0;

    @Transient
    private final ReentrantLock lock = new ReentrantLock();

    public Section(String sectionId, Subject subject, Schedule schedule, Room room, Faculty instructor) {
        notBlank(sectionId, "sectionId can't be null, empty or whitespace ");
        notNull(subject, "subject can't be null");
        isTrue(isAlphanumeric(sectionId), "sectionId must be alphanumeric, was: " + sectionId);
        notNull(room, "room can't be null");
        notNull(instructor, "instructor can't be null");

        // Lock the room while adding the section
        room.lock();
        try {
            this.sectionId = sectionId;
            this.subject = subject;
            this.schedule = schedule;
            this.instructor = instructor;
            this.room = room;

            room.addSection(this); // Add this section to the room
            instructor.addSection(this); // Add this section to the instructor
        } finally {
            room.unlock(); // Always unlock the room after adding the section
        }
    }

    Section(String sectionId, Subject subject, Schedule schedule, Room room, Faculty instructor, int numberOfStudents) {
        this(sectionId, subject, schedule, room, instructor);
        isTrue(numberOfStudents >= 0,
                "numberOfStudents must be non-negative, was: " + numberOfStudents);
        this.numberOfStudents = numberOfStudents;
    }

    void checkSameSubject(Section other) {
        if (this.subject.equals(other.subject)) {
            throw new SameSubjectException("This section " + this + " & other section " + other +
                    " have same subject of " + subject);
        }
    }

    void checkForScheduleConflict(Section other) {
        this.schedule.checkOverlap(other.schedule);
    }

    void checkForInstructorScheduleConflict(Section other) {
        if (this.instructor.equals(other.instructor)) {
            this.checkForScheduleConflict(other);
        }
    }

    int getNumberOfStudents() {
        return numberOfStudents;
    }

    void incrementNumberOfStudents() {
        room.checkIfAtOrOverCapacity(numberOfStudents);
        numberOfStudents++;
    }

    void decrementNumberOfStudents() {
        numberOfStudents--;
    }

    void checkPrereqs(Collection<Subject> subjectsTaken) {
        notNull(subjectsTaken, "subjectsTaken can't be null");
        Collection<Subject> copy = new HashSet<>(subjectsTaken); // sets are quicker to search through
        subject.checkPrereqs(copy);
    }

    /** Locks this object's ReentrantLock **/
    void lock() {
        lock.lock();
    }

    /** Unlock this object's ReentrantLock **/
    void unlock() {
        lock.unlock();
    }

    public String getSectionId() {
        return sectionId;
    }

    public Subject getSubject() {
        return subject;
    }

    public Schedule getSchedule() {
        return schedule;
    }

    public Room getRoom() {
        return room;
    }

    @Override
    public String toString() {
        return sectionId;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        Section section = (Section) o;

        return Objects.equals(sectionId, section.sectionId);
    }

    @Override
    public int hashCode() {
        return sectionId != null ? sectionId.hashCode() : 0;
    }

    // For JPA only. Do not call!
    private Section() {
        sectionId = null;
        subject = null;
        schedule = null;
        room = null;
        instructor = null;
    }
}
