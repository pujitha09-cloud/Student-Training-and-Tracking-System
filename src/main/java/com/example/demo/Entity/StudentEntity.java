package com.example.demo.Entity;

import java.time.LocalDate;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;

@Entity
public class StudentEntity {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    private String name;
    private long phn;
    @Email
    @Column(unique = true)
    private String email;
    private String stack;
    private LocalDate joineddate;
    private String paymentdate;
    private String paymentStatus;
    private LocalDate expiredate;
    private String attendenceMode;

    @OneToMany(mappedBy = "student")
    @JsonIgnore
    private List<EnrollmentEntity> enrollments;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public long getPhn() { return phn; }
    public void setPhn(long phn) { this.phn = phn; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getStack() { return stack; }
    public void setStack(String stack) { this.stack = stack; }
    public LocalDate getJoineddate() { return joineddate; }
    public void setJoineddate(LocalDate joineddate) { this.joineddate = joineddate; }
    public String getPaymentdate() { return paymentdate; }
    public void setPaymentdate(String paymentdate) { this.paymentdate = paymentdate; }
    public String getPaymentStatus() { return paymentStatus; }
    public void setPaymentStatus(String paymentStatus) { this.paymentStatus = paymentStatus; }
    public LocalDate getExpiredate() { return expiredate; }
    public void setExpiredate(LocalDate expiredate) { this.expiredate = expiredate; }
    public String getAttendenceMode() { return attendenceMode; }
    public void setAttendenceMode(String attendenceMode) { this.attendenceMode = attendenceMode; }
    public List<EnrollmentEntity> getEnrollments() { return enrollments; }
    public void setEnrollments(List<EnrollmentEntity> enrollments) { this.enrollments = enrollments; }
}
