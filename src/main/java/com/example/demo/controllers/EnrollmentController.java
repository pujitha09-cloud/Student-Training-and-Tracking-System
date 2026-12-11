package com.example.demo.controllers;

import java.util.List;
import org.springframework.web.bind.annotation.*;
import com.example.demo.Entity.EnrollmentEntity;
import com.example.demo.service.Enrollmentservice;

@RestController
@RequestMapping("/enrollments")
public class EnrollmentController {
    private final Enrollmentservice service;
    public EnrollmentController(Enrollmentservice service) { this.service = service; }
    @PostMapping("/{studentId}/{batchId}")
    public EnrollmentEntity enroll(@PathVariable Integer studentId, @PathVariable Integer batchId) {
        return service.enrollStudent(studentId, batchId);
    }
    @GetMapping public List<EnrollmentEntity> getAll() { return service.getAllEnrollments(); }
    @GetMapping("/{id}") public EnrollmentEntity getById(@PathVariable int id) { return service.getById(id); }
}
