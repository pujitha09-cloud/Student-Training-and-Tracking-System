package com.example.demo.service;
import java.time.LocalDate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.example.demo.Entity.StudentEntity;
import com.example.demo.repo.studentrepo;
@Service
public class PaymentService {
    private final studentrepo students;
    public PaymentService(studentrepo students) { this.students = students; }
    @Transactional
    public StudentEntity recordPayment(Integer studentId) {
        StudentEntity student = students.findById(studentId)
            .orElseThrow(() -> new IllegalArgumentException("Student not found"));
        LocalDate today = LocalDate.now();
        student.setPaymentStatus("Paid");
        student.setPaymentdate(today.toString());
        student.setExpiredate(today.plusYears(1));
        return students.save(student);
    }
}
