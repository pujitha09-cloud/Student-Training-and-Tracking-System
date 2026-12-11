package com.example.demo.controllers;

import java.util.List;
import org.springframework.web.bind.annotation.*;
import com.example.demo.Entity.StudentEntity;
import com.example.demo.service.StudentService;

@RestController
@RequestMapping("/students")
public class Studentcontroller {
    private final StudentService service;
    public Studentcontroller(StudentService service) { this.service = service; }
    @PostMapping
    public StudentEntity create(@RequestBody StudentEntity student) { return service.save(student); }
    @PostMapping("/savestudent")
    public StudentEntity saveLegacy(@RequestBody StudentEntity student) { return service.save(student); }
    @GetMapping
    public List<StudentEntity> getAll() { return service.getAll(); }
    @GetMapping("/getAll")
    public List<StudentEntity> getAllLegacy() { return service.getAll(); }
    @GetMapping("/{id}")
    public StudentEntity getById(@PathVariable int id) { return service.getById(id); }
    @PutMapping("/{id}")
    public StudentEntity update(@PathVariable int id, @RequestBody StudentEntity student) { return service.updateStudent(id, student); }
    @DeleteMapping("/{id}")
    public void delete(@PathVariable int id) { service.deleteStudent(id); }
    @GetMapping("/{id}/validity")
    public boolean validity(@PathVariable int id) { return service.isMembershipValid(service.getById(id)); }
}
