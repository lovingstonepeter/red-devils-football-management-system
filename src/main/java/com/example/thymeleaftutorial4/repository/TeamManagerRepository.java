package com.example.thymeleaftutorial4.repository;

import com.example.thymeleaftutorial4.entity.TeamManager;
import com.example.thymeleaftutorial4.enums.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface TeamManagerRepository extends JpaRepository<TeamManager, Long> {
    Optional<TeamManager> findByUsername(String username);
    boolean existsByUsername(String username);
    boolean existsByUsernameAndIdNot(String username, Long id);
    List<TeamManager> findByRole(Role role);
    Optional<TeamManager> findByPrimaryTeamManager_Id(Long primaryTeamManagerId);
}