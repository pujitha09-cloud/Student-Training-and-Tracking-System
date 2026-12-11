package com.example.demo.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.example.demo.Entity.StudentEntity;
import com.example.demo.Entity.UserEntity;
import com.example.demo.repo.User;
import com.example.demo.repo.studentrepo;

@Service
public class UserService {
    private final User users;
    private final studentrepo students;
    private final PasswordEncoder encoder;
    public UserService(User users, studentrepo students, PasswordEncoder encoder) {
        this.users = users; this.students = students; this.encoder = encoder;
    }
    @Transactional
    public UserEntity createStudentUser(Integer studentId, String rawPassword) {
        if (rawPassword == null || rawPassword.length() < 8)
            throw new IllegalArgumentException("Password must contain at least 8 characters");
        StudentEntity student = students.findById(studentId)
            .orElseThrow(() -> new IllegalArgumentException("Student not found"));
        if (users.findByEmail(student.getEmail()).isPresent())
            throw new IllegalArgumentException("A login already exists for this student email");
        UserEntity user = new UserEntity();
        user.setEmail(student.getEmail()); user.setPassword(encoder.encode(rawPassword));
        user.setRole("STUDENT"); user.setStudent(student);
        return users.save(user);
    }
}
