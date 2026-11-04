package com.example.thymeleaftutorial4.repository;

import com.example.thymeleaftutorial4.entity.Treasurer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface TreasurerRepository extends JpaRepository<Treasurer, Long> {
    Optional<Treasurer> findByUsername(String username);
    boolean existsByUsername(String username);
    boolean existsByUsernameAndIdNot(String username, Long id);
}