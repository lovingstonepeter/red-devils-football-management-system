package com.example.thymeleaftutorial4.repository;

import com.example.thymeleaftutorial4.entity.Secretary;
import com.example.thymeleaftutorial4.enums.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface SecretaryRepository extends JpaRepository<Secretary, Long> {
    Optional<Secretary> findByUsername(String username);
    boolean existsByUsername(String username);
    boolean existsByUsernameAndIdNot(String username, Long id);
    List<Secretary> findByRole(Role role);
    Optional<Secretary> findByPrimarySecretary_Id(Long primarySecretaryId);
}