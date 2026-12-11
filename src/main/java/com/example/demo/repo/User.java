package com.example.demo.repo;
import java.util.Optional;

import com.example.demo.Entity.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface User extends JpaRepository<UserEntity, Integer> {
    Optional<UserEntity> findByEmail(String email);
}
