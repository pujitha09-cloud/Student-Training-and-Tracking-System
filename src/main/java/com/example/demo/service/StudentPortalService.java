package com.example.demo.service;

import java.time.LocalDate;
import java.util.List;

import com.example.demo.Entity.AttendanceEntity;
import com.example.demo.Entity.EnrollmentEntity;
import com.example.demo.Entity.StudentEntity;
import com.example.demo.Entity.UserEntity;
import org.springframework.stereotype.Service;
import com.example.demo.repo.User;
import com.example.demo.repo.Attendencerepo;
import com.example.demo.repo.Enrollrepo;

@Service
public class StudentPortalService {
    private final User users;
    private final Attendencerepo attendance;
    private final Enrollrepo enrollments;
    public StudentPortalService(User users, Attendencerepo attendance, Enrollrepo enrollments) {
        this.users = users; this.attendance = attendance; this.enrollments = enrollments;
    }
    public StudentEntity profile(String email) { return studentFor(email); }
    public List<EnrollmentEntity> batches(String email) {
        StudentEntity student = studentFor(email);
        return enrollments.findByStudent_Id(student.getId());
    }
    public List<AttendanceEntity> attendance(String email) {
        StudentEntity student = studentFor(email);
        return attendance.findByEnrollment_Student_Id(student.getId());
    }
    public boolean validity(String email) {
        StudentEntity student = studentFor(email);
        return "Paid".equalsIgnoreCase(student.getPaymentStatus()) && student.getExpiredate() != null
            && !student.getExpiredate().isBefore(LocalDate.now());
    }
    private StudentEntity studentFor(String email) {
        UserEntity account = users.findByEmail(email)
            .orElseThrow(() -> new IllegalArgumentException("User account not found"));
        if (account.getStudent() == null) throw new IllegalArgumentException("Account is not linked to a student");
        return account.getStudent();
    }
}
