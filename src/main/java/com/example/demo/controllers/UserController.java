package com.example.demo.controllers;
import org.springframework.web.bind.annotation.*;
import com.example.demo.service.UserService;
@RestController
@RequestMapping("/users")
public class UserController {
    private final UserService service;
    public UserController(UserService service) { this.service = service; }
    public record StudentLoginRequest(String password) { }
    @PostMapping("/student/{studentId}")
    public String createStudentUser(@PathVariable Integer studentId, @RequestBody StudentLoginRequest request) {
        service.createStudentUser(studentId, request.password());
        return "Student login created successfully";
    }
}
