package com.example.demo.controllers;

import java.util.List;
import org.springframework.web.bind.annotation.*;
import com.example.demo.Entity.AttendanceEntity;
import com.example.demo.service.AttendanceService;

@RestController
@RequestMapping("/attendance")
public class AttendanceController {
    private final AttendanceService service;
    public AttendanceController(AttendanceService service) { this.service = service; }
    @PostMapping("/{enrollmentId}/{status}")
    public AttendanceEntity mark(@PathVariable Integer enrollmentId, @PathVariable String status) {
        return service.markAttendance(enrollmentId, status);
    }
    @GetMapping public List<AttendanceEntity> getAll() { return service.getAllAttendance(); }
    @GetMapping("/{id}") public AttendanceEntity getById(@PathVariable Integer id) { return service.getAttendanceById(id); }
    @GetMapping("/student/{studentId}") public List<AttendanceEntity> byStudent(@PathVariable Integer studentId) { return service.getAttendanceByStudentId(studentId); }
    @GetMapping("/batch/{batchId}") public List<AttendanceEntity> byBatch(@PathVariable Integer batchId) { return service.getAttendanceByBatchId(batchId); }
}
