package com.orangeandbronze.enlistment.controllers;

import com.orangeandbronze.enlistment.domain.Section;

import com.orangeandbronze.enlistment.domain.*;
import com.orangeandbronze.enlistment.domain.Period;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.*;
import org.springframework.transaction.annotation.*;
import org.springframework.ui.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.*;
import jakarta.persistence.OptimisticLockException;

import java.time.*;
import java.util.*;

@Transactional
@Controller
@RequestMapping("sections")
@SessionAttributes("admin")
class SectionsController {

    @Autowired
    private SubjectRepository subjectRepo;
    @Autowired
    private AdminRepository adminRepo;
    @Autowired
    private RoomRepository roomRepo;
    @Autowired
    private SectionRepository sectionRepo;
    @Autowired
    private FacultyRepository facultyRepository;


    public SectionsController(SubjectRepository subjectRepo, AdminRepository adminRepo, RoomRepository roomRepo, SectionRepository sectionRepo, FacultyRepository facultyRepository) {
        // no null check for easier testing
        this.subjectRepo = subjectRepo;
        this.adminRepo = adminRepo;
        this.roomRepo = roomRepo;
        this.sectionRepo = sectionRepo;
        this.facultyRepository = facultyRepository;
    }

    @ModelAttribute("admin")
    public Admin admin(Integer id) {
        return adminRepo.findById(id).orElseThrow(() -> new NoSuchElementException("no admin found for adminId " + id));
    }

    @GetMapping
    public String showPage(Model model, Integer id) {
        Admin admin = id == null ? (Admin) model.getAttribute("admin") :
                adminRepo.findById(id).orElseThrow(() -> new NoSuchElementException("no admin found for adminId " + id));
        model.addAttribute("admin", admin);
        model.addAttribute("subjects", subjectRepo.findAll());
        model.addAttribute("rooms", roomRepo.findAll());
        model.addAttribute("sections", sectionRepo.findAll());
        model.addAttribute("instructors", facultyRepository.findAll());
        return "sections";
    }

    @PostMapping
    public String createSection(@RequestParam String sectionId, @RequestParam String subjectId, @RequestParam Days days,
                                @RequestParam int facultyNumber, @RequestParam String start, @RequestParam String end,
                                @RequestParam String roomName, RedirectAttributes redirectAttrs) {

        Room room = roomRepo.findById(roomName)
                .orElseThrow(() -> new NoSuchElementException("Room not found for roomName " + roomName));
        synchronized(room) {
            Subject subject = subjectRepo.findById(subjectId)
                    .orElseThrow(() -> new NoSuchElementException("Subject not found for subjectId " + subjectId));

            LocalTime startTime = LocalTime.parse(start);
            LocalTime endTime = LocalTime.parse(end);
            Period period = new Period(startTime, endTime);
            Schedule schedule = new Schedule(days, period);

            Faculty instructor = facultyRepository.findById(facultyNumber)
                    .orElseThrow(() -> new NoSuchElementException("No faculty found for facultyNumber " + facultyNumber));

            Section section = new Section(sectionId, subject, schedule, room, instructor);

            Optional<Section> existingSection = sectionRepo.findByRoomAndSchedule(room, schedule);
            if (existingSection.isPresent()) {
                redirectAttrs.addFlashAttribute("sectionExceptionMessage", "A section with the same room and schedule already exists.");
                return "redirect:sections";
            }

            try {
                saveSectionWithRetry(section, sectionId);
                redirectAttrs.addFlashAttribute("sectionSuccessMessage", "Successfully created new section " + sectionId);
            } catch (OptimisticLockException e) {
                redirectAttrs.addFlashAttribute("sectionExceptionMessage", "Failed to create section " + sectionId + " due to concurrent updates.");
            }
        }

        return "redirect:sections";
    }

    @Retryable(value = OptimisticLockException.class, maxAttempts = 10)
    public void saveSectionWithRetry(Section section, String sectionId) {
        if (!sectionRepo.existsById(sectionId)) {
            sectionRepo.save(section);
        } else {
            throw new IllegalStateException("Section with ID " + sectionId + " already exists.");
        }
    }




    @ExceptionHandler(EnlistmentException.class)
    public String handleException(RedirectAttributes redirectAttrs, EnlistmentException e) {
        redirectAttrs.addFlashAttribute("sectionExceptionMessage", e.getMessage());
        return "redirect:sections";
    }

    public void setSectionRepo(SectionRepository sectionRepo) {
        this.sectionRepo = sectionRepo;
    }

    public void setRoomRepo(RoomRepository roomRepo) {
        this.roomRepo = roomRepo;
    }

    public void setSubjectRepo(SubjectRepository subjectRepo) {
        this.subjectRepo = subjectRepo;
    }

    public void setAdminRepo(AdminRepository adminRepo) {
        this.adminRepo = adminRepo;
    }

    public void setFacultyRepo(FacultyRepository facultyRepo) {
        this.facultyRepository = facultyRepo;
    }
}
