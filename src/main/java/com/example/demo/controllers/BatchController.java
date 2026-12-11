package com.example.demo.controllers;

import java.util.List;
import org.springframework.web.bind.annotation.*;
import com.example.demo.Entity.BatchEntity;
import com.example.demo.service.Batchservice;

@RestController
@RequestMapping("/batches")
public class BatchController {
    private final Batchservice service;
    public BatchController(Batchservice service) { this.service = service; }
    @PostMapping public BatchEntity addBatch(@RequestBody BatchEntity batch) { return service.saveBatch(batch); }
    @GetMapping public List<BatchEntity> getAllBatches() { return service.getAllBatches(); }
    @GetMapping("/{id}") public BatchEntity getById(@PathVariable Integer id) { return service.getById(id); }
    @DeleteMapping("/{id}") public void delete(@PathVariable Integer id) { service.delete(id); }
}
