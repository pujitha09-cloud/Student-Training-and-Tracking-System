package com.example.demo.service;

import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.example.demo.Entity.AttendanceEntity;
import com.example.demo.Entity.EnrollmentEntity;
import com.example.demo.Entity.StudentEntity;
import com.example.demo.Entity.UserEntity;
import com.example.demo.repo.Attendencerepo;
import com.example.demo.repo.Enrollrepo;
import com.example.demo.repo.User;

@Service
public class AttendanceService {
    private final Attendencerepo attendance;
    private final Enrollrepo enrollments;
    private final User users;
    public AttendanceService(Attendencerepo attendance, Enrollrepo enrollments, User users) {
        this.attendance = attendance; this.enrollments = enrollments; this.users = users;
    }

    @Transactional
    public AttendanceEntity markAttendance(Integer enrollmentId, String status) {
        EnrollmentEntity enrollment = enrollments.findById(enrollmentId)
            .orElseThrow(() -> new IllegalArgumentException("Enrollment not found"));
        return saveAttendance(enrollment, status);
    }

    @Transactional
    public AttendanceEntity markScannedAttendance(String email, Integer batchId) {
        UserEntity user = users.findByEmail(email)
            .orElseThrow(() -> new IllegalArgumentException("User account not found"));
        StudentEntity student = user.getStudent();
        if (student == null) throw new IllegalArgumentException("This account is not linked to a student");
        if (!"Paid".equalsIgnoreCase(student.getPaymentStatus()) || student.getExpiredate() == null
                || student.getExpiredate().isBefore(LocalDate.now()))
            throw new IllegalArgumentException("Your membership is not valid. Please contact the Admin.");
        EnrollmentEntity enrollment = enrollments.findByStudent_IdAndBatch_Id(student.getId(), batchId)
            .orElseThrow(() -> new IllegalArgumentException("You are not enrolled in this batch"));
        if (!"Active".equalsIgnoreCase(enrollment.getStatus()))
            throw new IllegalArgumentException("Your enrollment is not active");
        return saveAttendance(enrollment, "Present");
    }

    private AttendanceEntity saveAttendance(EnrollmentEntity enrollment, String status) {
        if (status == null || !(status.equalsIgnoreCase("Present") || status.equalsIgnoreCase("Absent")))
            throw new IllegalArgumentException("Status must be Present or Absent");
        LocalDate today = LocalDate.now();
        if (attendance.existsByEnrollment_IdAndAttendanceDate(enrollment.getId(), today))
            throw new IllegalArgumentException("Attendance already marked today for this enrollment");
        AttendanceEntity record = new AttendanceEntity();
        record.setEnrollment(enrollment); record.setAttendanceDate(today);
        record.setStatus(status.substring(0, 1).toUpperCase() + status.substring(1).toLowerCase());
        return attendance.save(record);
    }
    public List<AttendanceEntity> getAllAttendance() { return attendance.findAll(); }
    public AttendanceEntity getAttendanceById(Integer id) {
        return attendance.findById(id).orElseThrow(() -> new IllegalArgumentException("Attendance record not found"));
    }
    public List<AttendanceEntity> getAttendanceByStudentId(Integer studentId) {
        return attendance.findByEnrollment_Student_Id(studentId);
    }
    public List<AttendanceEntity> getAttendanceByBatchId(Integer batchId) {
        return attendance.findByEnrollment_Batch_Id(batchId);
    }
}
