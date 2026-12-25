package com.example.studentmanager.controller;

import com.example.studentmanager.model.Student;
import com.example.studentmanager.service.StudentService;
import jakarta.validation.Valid;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
public class StudentController {

    private static final List<String> COURSES = List.of(
            "Computer Science", "Software Engineering", "Data Science",
            "Statistics", "Information Systems");
    private final StudentService service;

    public StudentController(StudentService service) {
        this.service = service;
    }

    @ModelAttribute("courses")
    public List<String> getCourses() {
        return COURSES;
    }

    @GetMapping("/")
    public String home() {
        return "redirect:/students";
    }

    // READ: show the registration form and list.
    @GetMapping("/students")
    public String list(Model model) {
        model.addAttribute("student", new Student());
        model.addAttribute("students", service.findAll());
        return "students";
    }

    // CREATE: check input, then insert a new record.
    @PostMapping("/students")
    public String create(@Valid @ModelAttribute("student") Student student,
                         BindingResult result, Model model,
                         RedirectAttributes redirect) {
        student.setId(null);
        checkInput(student, null, result);
        if (!result.hasErrors()) {
            try {
                service.save(student);
                redirect.addFlashAttribute("success", "Student registered successfully.");
                return "redirect:/students";
            } catch (DataIntegrityViolationException ex) {
                result.rejectValue("email", "duplicate", "This email is already registered.");
            }
        }
        model.addAttribute("students", service.findAll());
        return "students";
    }

    // UPDATE: load an existing record into the edit form.
    @GetMapping("/students/{id}/edit")
    public String edit(@PathVariable Long id, Model model,
                       RedirectAttributes redirect) {
        var student = service.findById(id);
        if (student.isEmpty()) {
            return notFound(redirect);
        }
        model.addAttribute("student", student.get());
        return "edit-student";
    }

    // UPDATE: save changed fields for the requested ID.
    @PostMapping("/students/{id}/update")
    public String update(@PathVariable Long id,
                         @Valid @ModelAttribute("student") Student student,
                         BindingResult result, RedirectAttributes redirect) {
        if (service.findById(id).isEmpty()) {
            return notFound(redirect);
        }
        student.setId(id);
        checkInput(student, id, result);
        if (result.hasErrors()) {
            return "edit-student";
        }
        try {
            service.save(student);
        } catch (DataIntegrityViolationException ex) {
            result.rejectValue("email", "duplicate", "This email is already registered.");
            return "edit-student";
        }
        redirect.addFlashAttribute("success", "Student details updated successfully.");
        return "redirect:/students";
    }

    // DELETE: remove only the student identified in the URL.
    @PostMapping("/students/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirect) {
        if (service.findById(id).isEmpty()) {
            return notFound(redirect);
        }
        service.deleteById(id);
        redirect.addFlashAttribute("success", "Student deleted successfully.");
        return "redirect:/students";
    }

    private void checkInput(Student student, Long excludedId, BindingResult result) {
        if (!result.hasFieldErrors("email") && service.emailExists(student.getEmail(), excludedId)) {
            result.rejectValue("email", "duplicate", "This email is already registered.");
        }
        if (!result.hasFieldErrors("course") && !COURSES.contains(student.getCourse())) {
            result.rejectValue("course", "invalid", "Choose a listed course.");
        }
    }

    private String notFound(RedirectAttributes redirect) {
        redirect.addFlashAttribute("error", "That student could not be found.");
        return "redirect:/students";
    }
}
