package com.university.registrar.controller;

import com.university.registrar.model.Course;
import com.university.registrar.model.Student;
import com.university.registrar.repository.CourseRepository;
import com.university.registrar.repository.StudentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/report")
@RequiredArgsConstructor
public class ReportController {

    private final CourseRepository courseRepository;
    private final StudentRepository studentRepository;

    @GetMapping
    public String showReport(
            @RequestParam(value = "courseId", required = false) String courseId,
            Model model) {

        List<Course> allCourses = courseRepository.findAll();
        model.addAttribute("allCourses", allCourses);

        if (courseId != null && !courseId.isBlank()) {
            Optional<Course> selectedCourse = courseRepository.findById(courseId);
            selectedCourse.ifPresent(course -> {
                List<Student> enrolledStudents = studentRepository.findByCoursesContaining(course);
                model.addAttribute("selectedCourse", course);
                model.addAttribute("enrolledStudents", enrolledStudents);
            });
            model.addAttribute("selectedCourseId", courseId);
        }

        return "report";
    }
}