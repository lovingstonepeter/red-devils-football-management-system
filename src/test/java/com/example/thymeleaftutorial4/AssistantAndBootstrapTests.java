package com.example.thymeleaftutorial4;

import com.example.thymeleaftutorial4.config.DataInitializer;
import com.example.thymeleaftutorial4.dto.AssistantAccountRequest;
import com.example.thymeleaftutorial4.entity.Coach;
import com.example.thymeleaftutorial4.entity.UserEntity;
import com.example.thymeleaftutorial4.enums.Role;
import com.example.thymeleaftutorial4.repository.CoachRepository;
import com.example.thymeleaftutorial4.repository.PlayerRepository;
import com.example.thymeleaftutorial4.repository.SecretaryRepository;
import com.example.thymeleaftutorial4.repository.TeamDoctorRepository;
import com.example.thymeleaftutorial4.repository.TeamManagerRepository;
import com.example.thymeleaftutorial4.repository.TreasurerRepository;
import com.example.thymeleaftutorial4.repository.UserRepository;
import com.example.thymeleaftutorial4.service.CoachService;
import com.example.thymeleaftutorial4.service.ImageStorageService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AssistantAndBootstrapTests {

    @Mock private CoachRepository coachRepository;
    @Mock private PlayerRepository playerRepository;
    @Mock private TeamDoctorRepository teamDoctorRepository;
    @Mock private TreasurerRepository treasurerRepository;
    @Mock private SecretaryRepository secretaryRepository;
    @Mock private TeamManagerRepository teamManagerRepository;
    @Mock private UserRepository userRepository;
    @Mock private ImageStorageService imageStorageService;

    private PasswordEncoder passwordEncoder;
    private CoachService coachService;

    @BeforeEach
    void setUp() {
        passwordEncoder = new BCryptPasswordEncoder();
        coachService = new CoachService(
                coachRepository,
                playerRepository,
                teamDoctorRepository,
                treasurerRepository,
                secretaryRepository,
                teamManagerRepository,
                userRepository,
                passwordEncoder,
                imageStorageService
        );
    }

    @Test
    void provisionsLinkedAssistantCoachWithRestrictedRoleAndEncodedPassword() {
        Coach primary = new Coach();
        primary.setId(7L);
        primary.setRole(Role.COACH);
        when(coachRepository.findById(7L)).thenReturn(Optional.of(primary));
        when(userRepository.findByUsername("assistant")).thenReturn(Optional.empty());
        when(playerRepository.findByUsername("assistant")).thenReturn(Optional.empty());
        when(treasurerRepository.findByUsername("assistant")).thenReturn(Optional.empty());
        when(secretaryRepository.findByUsername("assistant")).thenReturn(Optional.empty());
        when(teamManagerRepository.findByUsername("assistant")).thenReturn(Optional.empty());
        when(teamDoctorRepository.findByUsername("assistant")).thenReturn(Optional.empty());
        when(coachRepository.findByUsername("assistant")).thenReturn(Optional.empty());
        when(coachRepository.save(any(Coach.class))).thenAnswer(call -> call.getArgument(0));

        AssistantAccountRequest request = new AssistantAccountRequest();
        request.setUsername("assistant");
        request.setFullName("Assistant Coach");
        request.setPassword("initial-password");

        coachService.addAssistant(7L, request);

        ArgumentCaptor<Coach> captor = ArgumentCaptor.forClass(Coach.class);
        verify(coachRepository).save(captor.capture());
        Coach assistant = captor.getValue();
        assertEquals(Role.ASSISTANT_COACH, assistant.getRole());
        assertSame(primary, assistant.getPrimaryCoach());
        assertTrue(assistant.isMustChangePassword());
        assertTrue(passwordEncoder.matches("initial-password", assistant.getPassword()));
    }

    @Test
    void rejectsSecondAssistantForPrimaryCoach() {
        Coach primary = new Coach();
        primary.setId(7L);
        primary.setRole(Role.COACH);
        primary.setAssistantCoach(new Coach());
        when(coachRepository.findById(7L)).thenReturn(Optional.of(primary));

        AssistantAccountRequest request = new AssistantAccountRequest();
        request.setUsername("assistant");
        request.setFullName("Assistant Coach");
        request.setPassword("initial-password");

        assertThrows(IllegalStateException.class, () -> coachService.addAssistant(7L, request));
        verify(coachRepository, never()).save(any(Coach.class));
    }

    @Test
    void disabledAdminBootstrapDoesNotQueryOrWriteAccounts() throws Exception {
        new DataInitializer().seedUser(userRepository, passwordEncoder, false, "", "").run();
        verifyNoInteractions(userRepository);
    }

    @Test
    void adminBootstrapIsIdempotentAndDoesNotResetExistingAdmin() throws Exception {
        UserEntity existingAdmin = new UserEntity();
        existingAdmin.setUsername("admin-current");
        existingAdmin.setPassword("existing-encoded-password");
        when(userRepository.findByRole(Role.ADMIN)).thenReturn(List.of(existingAdmin));

        new DataInitializer().seedUser(
                userRepository,
                passwordEncoder,
                true,
                "new-admin",
                "bootstrap-password"
        ).run();

        assertEquals("existing-encoded-password", existingAdmin.getPassword());
        verify(userRepository, never()).save(any(UserEntity.class));
    }

    @Test
    void enabledAdminBootstrapCreatesAnEncodedAdminOnlyWhenNoneExists() throws Exception {
        when(userRepository.findByRole(Role.ADMIN)).thenReturn(List.of());
        when(userRepository.existsByUsername("club-admin")).thenReturn(false);
        when(userRepository.save(any(UserEntity.class))).thenAnswer(call -> call.getArgument(0));

        new DataInitializer().seedUser(
                userRepository,
                passwordEncoder,
                true,
                "club-admin",
                "secure-bootstrap-password"
        ).run();

        ArgumentCaptor<UserEntity> captor = ArgumentCaptor.forClass(UserEntity.class);
        verify(userRepository).save(captor.capture());
        UserEntity admin = captor.getValue();
        assertEquals("club-admin", admin.getUsername());
        assertEquals(Role.ADMIN, admin.getRole());
        assertTrue(passwordEncoder.matches("secure-bootstrap-password", admin.getPassword()));
    }

    @Test
    void enabledAdminBootstrapRequiresExplicitCredentials() {
        assertThrows(IllegalStateException.class, () ->
                new DataInitializer().seedUser(userRepository, passwordEncoder, true, "", "")
                        .run());
    }
}
