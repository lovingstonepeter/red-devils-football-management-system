package com.example.thymeleaftutorial4.repository;

import com.example.thymeleaftutorial4.entity.TeamDoctor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
@Repository
public interface TeamDoctorRepository
        extends JpaRepository<TeamDoctor, Long> {

    Optional<TeamDoctor> findByUsername(String username);
    boolean existsByUsername(String username);
}
