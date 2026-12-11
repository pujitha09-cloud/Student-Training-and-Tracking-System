package com.example.demo.service;
import java.util.List;
import org.springframework.stereotype.Service;
import com.example.demo.Entity.BatchEntity;
import com.example.demo.repo.Batchrepo;
@Service
public class Batchservice {
    private final Batchrepo repository;
    public Batchservice(Batchrepo repository) { this.repository = repository; }
    public BatchEntity saveBatch(BatchEntity batch) {
        if (batch.getStatus() == null) batch.setStatus("Active");
        return repository.save(batch);
    }
    public List<BatchEntity> getAllBatches() { return repository.findAll(); }
    public BatchEntity getById(Integer id) {
        return repository.findById(id).orElseThrow(() -> new IllegalArgumentException("Batch not found"));
    }
    public void delete(Integer id) { repository.delete(getById(id)); }
}
