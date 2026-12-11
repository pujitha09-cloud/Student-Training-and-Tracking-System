package com.example.demo.Entity;

import java.time.LocalDate;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

@Entity
@Table(uniqueConstraints = @UniqueConstraint(columnNames = {"student_id", "batch_id"}))
public class EnrollmentEntity {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    @ManyToOne(optional = false) @JoinColumn(name = "student_id")
    private StudentEntity student;
    @ManyToOne(optional = false) @JoinColumn(name = "batch_id")
    private BatchEntity batch;
    private LocalDate enrollmentDate;
    private String status;
    @OneToMany(mappedBy = "enrollment")
    @JsonIgnore
    private List<AttendanceEntity> attendanceRecords;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public StudentEntity getStudent() { return student; }
    public void setStudent(StudentEntity student) { this.student = student; }
    public BatchEntity getBatch() { return batch; }
    public void setBatch(BatchEntity batch) { this.batch = batch; }
    public LocalDate getEnrollmentDate() { return enrollmentDate; }
    public void setEnrollmentDate(LocalDate enrollmentDate) { this.enrollmentDate = enrollmentDate; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public List<AttendanceEntity> getAttendanceRecords() { return attendanceRecords; }
    public void setAttendanceRecords(List<AttendanceEntity> attendanceRecords) { this.attendanceRecords = attendanceRecords; }
}
