package com.example.thymeleaftutorial4;

import com.example.thymeleaftutorial4.config.JwtService;
import com.example.thymeleaftutorial4.config.SecurityConfig;
import com.example.thymeleaftutorial4.controller.AdminUserController;
import com.example.thymeleaftutorial4.controller.AuthController;
import com.example.thymeleaftutorial4.controller.ChatController;
import com.example.thymeleaftutorial4.controller.CoachController;
import com.example.thymeleaftutorial4.controller.ContributionController;
import com.example.thymeleaftutorial4.controller.PasswordChangeController;
import com.example.thymeleaftutorial4.controller.PlayerController;
import com.example.thymeleaftutorial4.controller.SecretaryController;
import com.example.thymeleaftutorial4.controller.TeamDoctorController;
import com.example.thymeleaftutorial4.controller.TeamManagerController;
import com.example.thymeleaftutorial4.controller.TreasurerController;
import com.example.thymeleaftutorial4.exception.GlobalExceptionHandler;
import com.example.thymeleaftutorial4.repository.CoachRepository;
import com.example.thymeleaftutorial4.repository.SecretaryRepository;
import com.example.thymeleaftutorial4.repository.TeamDoctorRepository;
import com.example.thymeleaftutorial4.repository.TeamManagerRepository;
import com.example.thymeleaftutorial4.repository.TreasurerRepository;
import com.example.thymeleaftutorial4.repository.UserRepository;
import com.example.thymeleaftutorial4.security.CustomUserDetailsService;
import com.example.thymeleaftutorial4.service.AuthService;
import com.example.thymeleaftutorial4.service.ChatService;
import com.example.thymeleaftutorial4.service.CoachService;
import com.example.thymeleaftutorial4.service.ContributionService;
import com.example.thymeleaftutorial4.service.PlayerService;
import com.example.thymeleaftutorial4.service.SecretaryService;
import com.example.thymeleaftutorial4.service.TeamDoctorService;
import com.example.thymeleaftutorial4.service.TeamManagerService;
import com.example.thymeleaftutorial4.service.TreasurerService;
import com.example.thymeleaftutorial4.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest(controllers = {
        AdminUserController.class,
        AuthController.class,
        ChatController.class,
        CoachController.class,
        ContributionController.class,
        PasswordChangeController.class,
        PlayerController.class,
        SecretaryController.class,
        TeamDoctorController.class,
        TeamManagerController.class,
        TreasurerController.class
}, excludeFilters = @ComponentScan.Filter(
        type = FilterType.ASSIGNABLE_TYPE,
        classes = GlobalExceptionHandler.class
))
@Import(SecurityConfig.class)
class AuthorizationSecurityTests {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private JwtService jwtService;
    @MockitoBean
    private CustomUserDetailsService customUserDetailsService;
    @MockitoBean
    private AuthService authService;
    @MockitoBean
    private ChatService chatService;
    @MockitoBean
    private CoachService coachService;
    @MockitoBean
    private ContributionService contributionService;
    @MockitoBean
    private PlayerService playerService;
    @MockitoBean
    private SecretaryService secretaryService;
    @MockitoBean
    private TeamDoctorService teamDoctorService;
    @MockitoBean
    private TeamManagerService teamManagerService;
    @MockitoBean
    private TreasurerService treasurerService;
    @MockitoBean
    private UserService userService;
    @MockitoBean
    private CoachRepository coachRepository;
    @MockitoBean
    private TeamDoctorRepository teamDoctorRepository;
    @MockitoBean
    private TreasurerRepository treasurerRepository;
    @MockitoBean
    private SecretaryRepository secretaryRepository;
    @MockitoBean
    private TeamManagerRepository teamManagerRepository;
    @MockitoBean
    private UserRepository userRepository;

    @Test
    void anonymousUsersCanRegisterAndLoginButNotChangePassword() throws Exception {
        mockMvc.perform(get("/login"))
                .andExpect(status().isOk());
        mockMvc.perform(get("/register"))
                .andExpect(status().isOk());
        mockMvc.perform(get("/auth/change-password"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
        mockMvc.perform(post("/auth/change-password")
                        .with(csrf())
                        .param("currentPassword", "old")
                        .param("newPassword", "new-password"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
        verifyNoInteractions(userService);
    }

    @Test
    void anonymousUsersCannotEnterManagementOperations() throws Exception {
        mockMvc.perform(get("/coaches/coachesManage"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
        mockMvc.perform(post("/teamDoctors/add").with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
        mockMvc.perform(post("/users/reset-password")
                        .with(csrf())
                        .param("username", "target")
                        .param("newPassword", "new-password"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
        verifyNoInteractions(coachService, teamDoctorService, userService);
    }

    @Test
    @WithMockUser(roles = "USER")
    void playerCannotAccessCoachOrDoctorAdministration() throws Exception {
        mockMvc.perform(get("/coaches/coachesManage"))
                .andExpect(status().isForbidden());
        mockMvc.perform(post("/coaches/add").with(csrf()))
                .andExpect(status().isForbidden());
        mockMvc.perform(post("/coaches/update/1").with(csrf()))
                .andExpect(status().isForbidden());
        mockMvc.perform(post("/coaches/delete/1").with(csrf()))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/teamDoctors/teamDoctorManage"))
                .andExpect(status().isForbidden());
        mockMvc.perform(post("/teamDoctors/add").with(csrf()))
                .andExpect(status().isForbidden());
        mockMvc.perform(post("/coaches/1/assistant").with(csrf()))
                .andExpect(status().isForbidden());
        mockMvc.perform(post("/teamDoctors/1/assistant").with(csrf()))
                .andExpect(status().isForbidden());
        mockMvc.perform(post("/teamDoctors/update/1").with(csrf()))
                .andExpect(status().isForbidden());
        mockMvc.perform(post("/teamDoctors/delete/1").with(csrf()))
                .andExpect(status().isForbidden());

        verifyNoInteractions(coachService, teamDoctorService);
    }

    @Test
    @WithMockUser(roles = "SPECTATOR")
    void spectatorCannotCreateOrDeleteManagedAccounts() throws Exception {
        mockMvc.perform(post("/secretaries/delete/1").with(csrf()))
                .andExpect(status().isForbidden());
        mockMvc.perform(post("/treasurers/delete/1").with(csrf()))
                .andExpect(status().isForbidden());
        mockMvc.perform(post("/teamManagers/delete/1").with(csrf()))
                .andExpect(status().isForbidden());
        mockMvc.perform(post("/secretaries/1/assistant").with(csrf()))
                .andExpect(status().isForbidden());
        mockMvc.perform(post("/teamManagers/1/assistant").with(csrf()))
                .andExpect(status().isForbidden());
        mockMvc.perform(post("/teamDoctors/1/assistant").with(csrf()))
                .andExpect(status().isForbidden());
        mockMvc.perform(post("/players/add").with(csrf()))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/users/manage"))
                .andExpect(status().isForbidden());
        mockMvc.perform(post("/users/it-handler")
                        .with(csrf())
                        .param("username", "it-handler")
                        .param("password", "initial-password"))
                .andExpect(status().isForbidden());
        verifyNoInteractions(secretaryService, treasurerService,
                teamManagerService, playerService, userRepository);
    }

    @Test
    @WithMockUser(roles = "SECRETARY")
    void secretaryCannotDeleteCampaignOrPurgeChat() throws Exception {
        mockMvc.perform(post("/contributions/campaign/delete/1").with(csrf()))
                .andExpect(status().isForbidden());
        mockMvc.perform(post("/chat/admin/purge/1").with(csrf()))
                .andExpect(status().isForbidden());
        verifyNoInteractions(contributionService, chatService);
    }

    @Test
    @WithMockUser(roles = "TREASURER")
    void treasurerCanDeleteCampaignButCannotPurgeChat() throws Exception {
        mockMvc.perform(post("/contributions/campaign/delete/1").with(csrf()))
                .andExpect(status().is3xxRedirection());
        mockMvc.perform(post("/chat/admin/purge/1").with(csrf()))
                .andExpect(status().isForbidden());
        verify(contributionService).deleteCampaign(1L);
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void adminCanManageCoachesAndDoctorsWithCsrf() throws Exception {
        mockMvc.perform(get("/coaches/coachesManage"))
                .andExpect(status().isOk());
        mockMvc.perform(post("/coaches/add")
                        .with(csrf())
                        .param("username", "coach")
                        .param("password", "password123")
                        .param("fullName", "Coach Name")
                        .param("email", "coach@example.test")
                        .param("phoneNumber", "123456789"))
                .andExpect(status().is3xxRedirection());
        mockMvc.perform(post("/coaches/update/1").with(csrf()))
                .andExpect(status().is3xxRedirection());
        mockMvc.perform(post("/coaches/delete/1").with(csrf()))
                .andExpect(status().is3xxRedirection());

        mockMvc.perform(get("/teamDoctors/teamDoctorManage"))
                .andExpect(status().isOk());
        mockMvc.perform(post("/teamDoctors/add").with(csrf()))
                .andExpect(status().is3xxRedirection());
        mockMvc.perform(post("/teamDoctors/update/1").with(csrf()))
                .andExpect(status().is3xxRedirection());
        mockMvc.perform(post("/teamDoctors/delete/1").with(csrf()))
                .andExpect(status().is3xxRedirection());
        mockMvc.perform(post("/coaches/1/assistant")
                        .with(csrf())
                        .param("username", "assistantCoach")
                        .param("fullName", "Assistant Coach")
                        .param("password", "initial-password"))
                .andExpect(status().is3xxRedirection());
        mockMvc.perform(post("/teamDoctors/1/assistant")
                        .with(csrf())
                        .param("username", "assistantDoctor")
                        .param("fullName", "Assistant Doctor")
                        .param("password", "initial-password"))
                .andExpect(status().is3xxRedirection());

        verify(coachService).addCoach(any());
        verify(coachService).updateCoachById(org.mockito.ArgumentMatchers.eq(1L), any());
        verify(coachService).deleteCoachById(1L);
        verify(teamDoctorService).addTeamDoctor(any());
        verify(teamDoctorService).updateTeamDoctorById(org.mockito.ArgumentMatchers.eq(1L), any());
        verify(teamDoctorService).deleteTeamDoctorById(1L);
        verify(coachService).addAssistant(org.mockito.ArgumentMatchers.eq(1L), any());
        verify(teamDoctorService).addAssistant(org.mockito.ArgumentMatchers.eq(1L), any());
    }

    @Test
    @WithMockUser(roles = "ASSISTANT_COACH")
    void assistantCoachDoesNotInheritAdministratorPermissions() throws Exception {
        mockMvc.perform(get("/coaches/coachesManage"))
                .andExpect(status().isForbidden());
        mockMvc.perform(post("/coaches/1/assistant").with(csrf()))
                .andExpect(status().isForbidden());
        mockMvc.perform(post("/players/add").with(csrf()))
                .andExpect(status().isForbidden());
        verifyNoInteractions(coachService, playerService);
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void adminCanExecuteOtherProtectedManagementOperations() throws Exception {
        mockMvc.perform(post("/players/add")
                        .with(csrf())
                        .param("username", "player")
                        .param("fullName", "Player Name")
                        .param("jerseynumber", "10")
                        .param("position", "Forward"))
                .andExpect(status().is3xxRedirection());
        mockMvc.perform(post("/users/delete/1").with(csrf()))
                .andExpect(status().is3xxRedirection());
        mockMvc.perform(post("/secretaries/delete/1").with(csrf()))
                .andExpect(status().is3xxRedirection());
        mockMvc.perform(post("/treasurers/delete/1").with(csrf()))
                .andExpect(status().is3xxRedirection());
        mockMvc.perform(post("/teamManagers/delete/1").with(csrf()))
                .andExpect(status().is3xxRedirection());
        mockMvc.perform(post("/secretaries/1/assistant")
                        .with(csrf())
                        .param("username", "assistantSecretary")
                        .param("fullName", "Assistant Secretary")
                        .param("password", "initial-password"))
                .andExpect(status().is3xxRedirection());
        mockMvc.perform(post("/teamManagers/1/assistant")
                        .with(csrf())
                        .param("username", "assistantManager")
                        .param("fullName", "Assistant Manager")
                        .param("password", "initial-password"))
                .andExpect(status().is3xxRedirection());
        mockMvc.perform(post("/contributions/campaign/delete/1").with(csrf()))
                .andExpect(status().is3xxRedirection());
        mockMvc.perform(post("/chat/admin/purge/1").with(csrf()))
                .andExpect(status().is3xxRedirection());
        mockMvc.perform(post("/users/it-handler")
                        .with(csrf())
                        .param("username", "it-handler")
                        .param("password", "initial-password"))
                .andExpect(status().is3xxRedirection());

        verify(playerService).addPlayer(any());
        verify(userService).deleteUserById(1L);
        verify(userService).createItHandler("it-handler", "initial-password");
        verify(secretaryService).deleteSecretaryById(1L);
        verify(treasurerService).deleteTreasurerById(1L);
        verify(teamManagerService).deleteTeamManagerById(1L);
        verify(secretaryService).addAssistant(org.mockito.ArgumentMatchers.eq(1L), any());
        verify(teamManagerService).addAssistant(org.mockito.ArgumentMatchers.eq(1L), any());
        verify(contributionService).deleteCampaign(1L);
        verify(chatService).permanentDeleteMessage(1L);
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void stateChangingOperationsRequireCsrf() throws Exception {
        mockMvc.perform(post("/coaches/delete/1"))
                .andExpect(status().isForbidden());
        mockMvc.perform(post("/auth/change-password")
                        .param("currentPassword", "old")
                        .param("newPassword", "new-password"))
                .andExpect(status().isForbidden());
        verifyNoInteractions(coachService, userService);
    }

    @Test
    void profilePhotosRemainPublicButChatUploadsRequireAuthentication() throws Exception {
        mockMvc.perform(get("/uploads/players/example.jpg"))
                .andExpect(status().isNotFound());
        mockMvc.perform(get("/uploads/chat/files/example.jpg"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    void authenticatedUsersCanReadChatUploads() throws Exception {
        mockMvc.perform(get("/uploads/chat/files/example.jpg")
                        .with(user("player").roles("USER")))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(roles = "USER")
    void authenticatedPlayerCanRequestOwnChatMessageDeletion() throws Exception {
        mockMvc.perform(post("/chat/delete/1").with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/chat"));
        verify(chatService).softDeleteMessage(1L, "user");
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void destructiveEndpointsNoLongerAcceptGetRequests() throws Exception {
        mockMvc.perform(get("/coaches/delete/1"))
                .andExpect(status().isMethodNotAllowed());
        mockMvc.perform(get("/teamDoctors/delete/1"))
                .andExpect(status().isMethodNotAllowed());
        mockMvc.perform(get("/secretaries/delete/1"))
                .andExpect(status().isMethodNotAllowed());
        mockMvc.perform(get("/treasurers/delete/1"))
                .andExpect(status().isMethodNotAllowed());
        mockMvc.perform(get("/teamManagers/delete/1"))
                .andExpect(status().isMethodNotAllowed());
        mockMvc.perform(get("/users/delete/1"))
                .andExpect(status().isMethodNotAllowed());
        mockMvc.perform(get("/contributions/campaign/delete/1"))
                .andExpect(status().isMethodNotAllowed());
        mockMvc.perform(get("/chat/delete/1"))
                .andExpect(status().isMethodNotAllowed());
        mockMvc.perform(get("/chat/admin/purge/1"))
                .andExpect(status().isMethodNotAllowed());
    }
}
