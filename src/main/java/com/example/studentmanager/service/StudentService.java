package com.example.studentmanager.service;

import com.example.studentmanager.model.Student;
import com.example.studentmanager.repository.StudentRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

@Service
public class StudentService {
    private final StudentRepository repository;

    public StudentService(StudentRepository repository) {
        this.repository = repository;
    }

    public List<Student> findAll() {
        return repository.findAll(Sort.by("id").ascending());
    }

    public Optional<Student> findById(Long id) {
        return repository.findById(id);
    }

    public boolean emailExists(String email, Long excludeId) {
        if (email == null || email.isBlank()) {
            return false;
        }
        String normalized = email.trim().toLowerCase(Locale.ROOT);
        if (excludeId == null) {
            return repository.existsByEmailIgnoreCase(normalized);
        }
        return repository.existsByEmailIgnoreCaseAndIdNot(normalized, excludeId);
    }

    public Student save(Student student) {
        student.setEmail(student.getEmail().trim().toLowerCase(Locale.ROOT));
        student.setFullName(student.getFullName().trim());
        return repository.saveAndFlush(student);
    }

    public void deleteById(Long id) {
        repository.deleteById(id);
    }
}
