package com.example.demo.service;

import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.example.demo.Entity.BatchEntity;
import com.example.demo.Entity.EnrollmentEntity;
import com.example.demo.Entity.StudentEntity;
import com.example.demo.repo.Batchrepo;
import com.example.demo.repo.Enrollrepo;
import com.example.demo.repo.studentrepo;

@Service
public class Enrollmentservice {
    private final Enrollrepo enrollments;
    private final studentrepo students;
    private final Batchrepo batches;
    public Enrollmentservice(Enrollrepo enrollments, studentrepo students, Batchrepo batches) {
        this.enrollments = enrollments; this.students = students; this.batches = batches;
    }
    @Transactional
    public EnrollmentEntity enrollStudent(Integer studentId, Integer batchId) {
        StudentEntity student = students.findById(studentId)
            .orElseThrow(() -> new IllegalArgumentException("Student not found"));
        BatchEntity batch = batches.findById(batchId)
            .orElseThrow(() -> new IllegalArgumentException("Batch not found"));
        if (enrollments.existsByStudent_IdAndBatch_Id(studentId, batchId))
            throw new IllegalArgumentException("Student is already enrolled in this batch");
        EnrollmentEntity enrollment = new EnrollmentEntity();
        enrollment.setStudent(student); enrollment.setBatch(batch);
        enrollment.setEnrollmentDate(LocalDate.now()); enrollment.setStatus("Active");
        return enrollments.save(enrollment);
    }
    public List<EnrollmentEntity> getAllEnrollments() { return enrollments.findAll(); }
    public EnrollmentEntity getById(int id) {
        return enrollments.findById(id).orElseThrow(() -> new IllegalArgumentException("Enrollment not found"));
    }
    public List<EnrollmentEntity> getByStudentId(Integer studentId) {
        return enrollments.findAll().stream().filter(e -> e.getStudent().getId() == studentId).toList();
    }
}
