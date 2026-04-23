package com.university.registrar.controller;

import com.university.registrar.model.Course;
import com.university.registrar.model.Student;
import com.university.registrar.repository.CourseRepository;
import com.university.registrar.repository.StudentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/students")
@RequiredArgsConstructor
public class StudentController {

    private final StudentRepository studentRepository;
    private final CourseRepository courseRepository;

    @GetMapping
    public String listStudents(Model model) {
        model.addAttribute("students", studentRepository.findAll());
        return "student-list";
    }

    @GetMapping("/new")
    public String showStudentForm(Model model) {
        model.addAttribute("student", new Student());
        model.addAttribute("allCourses", courseRepository.findAll());
        model.addAttribute("enrolledCourseIds", List.of());
        return "student-form";
    }

    @PostMapping
    public String saveStudent(
            @ModelAttribute Student student,
            @RequestParam(value = "courseIds", required = false) List<String> courseIds,
            RedirectAttributes redirectAttributes) {

        if (studentRepository.existsByEmail(student.getEmail())) {
            redirectAttributes.addFlashAttribute("error", "Email '" + student.getEmail() + "' is already registered.");
            return "redirect:/students/new";
        }

        student.setCourses(courseIds != null && !courseIds.isEmpty()
                ? courseRepository.findAllById(courseIds)
                : List.of());

        studentRepository.save(student);
        redirectAttributes.addFlashAttribute("success", "Student registered successfully!");
        return "redirect:/students";
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable String id, Model model, RedirectAttributes redirectAttributes) {
        return studentRepository.findById(id).map(student -> {
            List<String> enrolledCourseIds = student.getCourses() == null ? List.of() :
                    student.getCourses().stream().map(Course::getId).toList();
            model.addAttribute("student", student);
            model.addAttribute("allCourses", courseRepository.findAll());
            model.addAttribute("enrolledCourseIds", enrolledCourseIds);
            return "student-form";
        }).orElseGet(() -> {
            redirectAttributes.addFlashAttribute("error", "Student not found.");
            return "redirect:/students";
        });
    }

    @PostMapping("/{id}/edit")
    public String updateStudent(
            @PathVariable String id,
            @ModelAttribute Student student,
            @RequestParam(value = "courseIds", required = false) List<String> courseIds,
            RedirectAttributes redirectAttributes) {

        if (studentRepository.existsByEmailAndIdNot(student.getEmail(), id)) {
            redirectAttributes.addFlashAttribute("error", "Email '" + student.getEmail() + "' is already registered.");
            return "redirect:/students/" + id + "/edit";
        }

        student.setId(id);
        student.setCourses(courseIds != null && !courseIds.isEmpty()
                ? courseRepository.findAllById(courseIds)
                : List.of());

        studentRepository.save(student);
        redirectAttributes.addFlashAttribute("success", "Student updated successfully!");
        return "redirect:/students";
    }
}