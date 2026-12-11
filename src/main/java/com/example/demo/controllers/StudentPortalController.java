package com.example.demo.controllers;

import java.security.Principal;
import java.util.List;
import org.springframework.web.bind.annotation.*;
import com.example.demo.Entity.StudentEntity;
import com.example.demo.Entity.EnrollmentEntity;
import com.example.demo.Entity.AttendanceEntity;
import com.example.demo.service.StudentPortalService;
import com.example.demo.service.AttendanceService;

@RestController
@RequestMapping("/api/student/me")
public class StudentPortalController {
    private final StudentPortalService portal;
    private final AttendanceService attendance;
    public StudentPortalController(StudentPortalService portal, AttendanceService attendance) {
        this.portal = portal; this.attendance = attendance;
    }
    @GetMapping("/profile") public StudentEntity profile(Principal principal) { return portal.profile(principal.getName()); }
    @GetMapping("/batches") public List<EnrollmentEntity> batches(Principal principal) { return portal.batches(principal.getName()); }
    @GetMapping("/attendance") public List<AttendanceEntity> attendance(Principal principal) { return portal.attendance(principal.getName()); }
    @GetMapping("/validity") public boolean validity(Principal principal) { return portal.validity(principal.getName()); }
    @PostMapping("/attendance/scan/{batchId}")
    public AttendanceEntity scan(Principal principal, @PathVariable Integer batchId) {
        return attendance.markScannedAttendance(principal.getName(), batchId);
    }
}
