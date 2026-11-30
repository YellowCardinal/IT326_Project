package com.egg.operations;

import com.egg.model.Student;
import com.egg.repository.StudentRepository;
import org.springframework.stereotype.Component;

import java.util.Optional;

/** Student account data operations, delegated to the student repository. */
@Component
public class StudentOperations {
    private final StudentRepository studentRepository;

    public StudentOperations(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    public Optional<Student> findByEmail(String email) {
        return studentRepository.findByEmail(email);
    }

    public Student save(Student student) {
        return studentRepository.save(student);
    }
}
