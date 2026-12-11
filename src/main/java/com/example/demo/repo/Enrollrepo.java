package com.example.demo.repo;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import com.example.demo.Entity.EnrollmentEntity;
public interface Enrollrepo extends JpaRepository<EnrollmentEntity, Integer> {
    boolean existsByStudent_IdAndBatch_Id(Integer studentId, Integer batchId);
    Optional<EnrollmentEntity> findByStudent_IdAndBatch_Id(Integer studentId, Integer batchId);
    List<EnrollmentEntity> findByStudent_Id(Integer studentId);
}
