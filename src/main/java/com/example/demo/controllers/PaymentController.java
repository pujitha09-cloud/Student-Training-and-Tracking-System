package com.example.demo.controllers;
import org.springframework.web.bind.annotation.*;
import com.example.demo.Entity.StudentEntity;
import com.example.demo.service.PaymentService;
@RestController
@RequestMapping("/payments")
public class PaymentController {
    private final PaymentService service;
    public PaymentController(PaymentService service) { this.service = service; }
    @PostMapping("/{studentId}") public StudentEntity recordPayment(@PathVariable Integer studentId) { return service.recordPayment(studentId); }
}
