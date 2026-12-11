package com.example.demo.service;

import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.example.demo.Entity.StudentEntity;
import com.example.demo.repo.studentrepo;

@Service
public class StudentService {
    private final studentrepo repository;
    public StudentService(studentrepo repository) { this.repository = repository; }

    public StudentEntity save(StudentEntity student) {
        if (student.getJoineddate() == null) student.setJoineddate(LocalDate.now());
        if (student.getPaymentStatus() == null) student.setPaymentStatus("Unpaid");
        return repository.save(student);
    }
    public List<StudentEntity> getAll() { return repository.findAll(); }
    public StudentEntity getById(int id) {
        return repository.findById(id).orElseThrow(() -> new IllegalArgumentException("Student not found"));
    }
    @Transactional
    public StudentEntity updateStudent(int id, StudentEntity update) {
        StudentEntity current = getById(id);
        current.setName(update.getName());
        current.setPhn(update.getPhn());
        current.setEmail(update.getEmail());
        current.setStack(update.getStack());
        current.setAttendenceMode(update.getAttendenceMode());
        return repository.save(current);
    }
    public void deleteStudent(int id) {
        StudentEntity student = getById(id);
        repository.delete(student);
    }
    public boolean isMembershipValid(StudentEntity student) {
        return "Paid".equalsIgnoreCase(student.getPaymentStatus())
            && student.getExpiredate() != null
            && !student.getExpiredate().isBefore(LocalDate.now());
    }
}
