package com.egg.repository;

import com.egg.model.Student;
import java.util.List;
import java.util.Optional;

/** Data access operations for student documents in the students collection. */
public abstract class StudentRepository {

    public abstract Student save(Student student);

    public abstract Optional<Student> findById(String id);

    public abstract Optional<Student> findByEmail(String email);

    public abstract List<Student> findAll();

    public abstract long deleteById(String id);

    public abstract long deleteByEmail(String email);

    public abstract long setBannedByEmail(String email, boolean banned);
}
