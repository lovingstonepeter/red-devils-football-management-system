package com.example.thymeleaftutorial4.repository;

import com.example.thymeleaftutorial4.entity.UserEntity;
import com.example.thymeleaftutorial4.enums.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<UserEntity, Long> {

    Optional<UserEntity> findByUsername(String username);

    boolean existsByUsername(String username);

    boolean existsByUsernameAndIdNot(String username, Long id);

    List<UserEntity> findByRole(Role role);

    List<UserEntity> findByActive(boolean active);
}
