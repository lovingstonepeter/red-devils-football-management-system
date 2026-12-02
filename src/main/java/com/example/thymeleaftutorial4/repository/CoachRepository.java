package com.example.thymeleaftutorial4.repository;

import com.example.thymeleaftutorial4.entity.Coach;
import com.example.thymeleaftutorial4.enums.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
@Repository
public interface CoachRepository extends JpaRepository<Coach, Long> {

    Optional<Coach> findByUsername(String username);
    boolean existsByUsername(String username);
    List<Coach> findByRole(Role role);
    Optional<Coach> findByPrimaryCoach_Id(Long primaryCoachId);
}
