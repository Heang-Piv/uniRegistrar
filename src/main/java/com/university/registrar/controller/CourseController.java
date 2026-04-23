package com.university.registrar.controller;

import com.university.registrar.model.Course;
import com.university.registrar.repository.CourseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/courses")
@RequiredArgsConstructor
public class CourseController {

    private final CourseRepository courseRepository;

    @GetMapping
    public String listCourses(Model model) {
        model.addAttribute("courses", courseRepository.findAll());
        return "course-list";
    }

    @GetMapping("/new")
    public String showCourseForm(Model model) {
        model.addAttribute("course", new Course());
        return "course-form";
    }

    @PostMapping
    public String saveCourse(@ModelAttribute Course course, RedirectAttributes redirectAttributes) {
        if (courseRepository.existsByCode(course.getCode())) {
            redirectAttributes.addFlashAttribute("error", "Course code '" + course.getCode() + "' already exists.");
            return "redirect:/courses/new";
        }
        if (courseRepository.existsByName(course.getName())) {
            redirectAttributes.addFlashAttribute("error", "Course name '" + course.getName() + "' already exists.");
            return "redirect:/courses/new";
        }
        courseRepository.save(course);
        redirectAttributes.addFlashAttribute("success", "Course registered successfully!");
        return "redirect:/courses";
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable String id, Model model, RedirectAttributes redirectAttributes) {
        return courseRepository.findById(id).map(course -> {
            model.addAttribute("course", course);
            return "course-form";
        }).orElseGet(() -> {
            redirectAttributes.addFlashAttribute("error", "Course not found.");
            return "redirect:/courses";
        });
    }

    @PostMapping("/{id}/edit")
    public String updateCourse(@PathVariable String id, @ModelAttribute Course course, RedirectAttributes redirectAttributes) {
        if (courseRepository.existsByCodeAndIdNot(course.getCode(), id)) {
            redirectAttributes.addFlashAttribute("error", "Course code '" + course.getCode() + "' already exists.");
            return "redirect:/courses/" + id + "/edit";
        }
        if (courseRepository.existsByNameAndIdNot(course.getName(), id)) {
            redirectAttributes.addFlashAttribute("error", "Course name '" + course.getName() + "' already exists.");
            return "redirect:/courses/" + id + "/edit";
        }
        course.setId(id);
        courseRepository.save(course);
        redirectAttributes.addFlashAttribute("success", "Course updated successfully!");
        return "redirect:/courses";
    }
}