package com.example.demo.Entity;

import java.time.LocalDate;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

@Entity
public class BatchEntity {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    private String batchName;
    private String technology;
    private LocalDate startDate;
    private String schedule;
    private String status;

    @OneToMany(mappedBy = "batch")
    @JsonIgnore
    private List<EnrollmentEntity> enrollments;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getBatchName() { return batchName; }
    public void setBatchName(String batchName) { this.batchName = batchName; }
    public String getTechnology() { return technology; }
    public void setTechnology(String technology) { this.technology = technology; }
    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }
    public String getSchedule() { return schedule; }
    public void setSchedule(String schedule) { this.schedule = schedule; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public List<EnrollmentEntity> getEnrollments() { return enrollments; }
    public void setEnrollments(List<EnrollmentEntity> enrollments) { this.enrollments = enrollments; }
}
