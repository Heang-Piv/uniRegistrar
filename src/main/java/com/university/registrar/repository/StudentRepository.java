package com.university.registrar.repository;

import com.university.registrar.model.Course;
import com.university.registrar.model.Student;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface StudentRepository extends MongoRepository<Student, String> {

    List<Student> findByCoursesContaining(Course course);

    boolean existsByEmail(String email);

    boolean existsByEmailAndIdNot(String email, String id);
}