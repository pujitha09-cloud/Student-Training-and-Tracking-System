package com.example.demo.Entity;

import java.time.LocalDate;

import jakarta.persistence.*;

@Entity
@Table(uniqueConstraints = @UniqueConstraint(columnNames = {"enrollment_id", "attendance_date"}))
public class AttendanceEntity {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    @ManyToOne(optional = false) @JoinColumn(name = "enrollment_id")
    private EnrollmentEntity enrollment;
    private LocalDate attendanceDate;
    private String status;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public EnrollmentEntity getEnrollment() { return enrollment; }
    public void setEnrollment(EnrollmentEntity enrollment) { this.enrollment = enrollment; }
    public LocalDate getAttendanceDate() { return attendanceDate; }
    public void setAttendanceDate(LocalDate attendanceDate) { this.attendanceDate = attendanceDate; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
