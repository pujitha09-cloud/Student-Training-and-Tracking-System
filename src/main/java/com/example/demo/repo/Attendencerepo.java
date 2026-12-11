package com.example.demo.repo;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import com.example.demo.Entity.AttendanceEntity;
public interface Attendencerepo extends JpaRepository<AttendanceEntity, Integer> {
    List<AttendanceEntity> findByEnrollment_Student_Id(Integer studentId);
    List<AttendanceEntity> findByEnrollment_Batch_Id(Integer batchId);
    boolean existsByEnrollment_IdAndAttendanceDate(Integer enrollmentId, LocalDate attendanceDate);
}
