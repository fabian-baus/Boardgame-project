package es.us.dp1.lx_yy_25_26.my_game.controller;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.http.MediaType;
import org.springframework.security.config.annotation.web.WebSecurityConfigurer;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import com.fasterxml.jackson.databind.ObjectMapper;

import es.us.dp1.lx_yy_25_26.my_game.configuration.SecurityConfiguration;
import es.us.dp1.lx_yy_25_26.my_game.controller.GameInviteController.GameInviteRequest;
import es.us.dp1.lx_yy_25_26.my_game.entities.GameInvite;
import es.us.dp1.lx_yy_25_26.my_game.entities.GameInvite.GameInviteStatus;
import es.us.dp1.lx_yy_25_26.my_game.entities.Match;
import es.us.dp1.lx_yy_25_26.my_game.services.GameInviteService;
import es.us.dp1.lx_yy_25_26.my_game.user.User;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Owner;


@Epic("Game Invites Module")
@Feature("Game Invitations Management")
@Owner("DP1-team")
@WebMvcTest(controllers = GameInviteController.class, 
    excludeFilters = @ComponentScan.Filter(type = FilterType.ASSIGNABLE_TYPE, classes = WebSecurityConfigurer.class), 
    excludeAutoConfiguration = SecurityConfiguration.class)
class GameInviteControllerTest {

    private static final String BASE_URL = "/api/v1/game-invites";

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private GameInviteService gameInviteService;

    @Autowired
    private ObjectMapper objectMapper;

    private User sender;
    private User recipient;
    private Match match;
    private GameInvite gameInvite;
    private GameInviteRequest inviteRequest;

    @BeforeEach
    void setup() {
        sender = new User();
        sender.setId(1);
        sender.setUsername("player1");

        recipient = new User();
        recipient.setId(2);
        recipient.setUsername("player2");

        match = new Match();
        match.setId(100);
        match.setName("Test Match");

        gameInvite = new GameInvite();
        gameInvite.setId(1L);
        gameInvite.setSender(sender);
        gameInvite.setRecipient(recipient);
        gameInvite.setMatch(match);
        gameInvite.setStatus(GameInviteStatus.PENDING);
        gameInvite.setCreatedAt(LocalDateTime.now());

        inviteRequest = new GameInviteRequest();
        inviteRequest.setRecipientUsername("player2");
        inviteRequest.setMatchId(100);
        inviteRequest.setPassword("password123");
    }


    @Test
    @WithMockUser(username = "player2", authorities = {"PLAYER"})
    void shouldGetMyInvites() throws Exception {
        when(gameInviteService.getMyInvites("player2"))
            .thenReturn(List.of(gameInvite));

        mockMvc.perform(get(BASE_URL))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.size()").value(1))
            .andExpect(jsonPath("$[0].id").value(1))
            .andExpect(jsonPath("$[0].senderUsername").value("player1"))
            .andExpect(jsonPath("$[0].recipientUsername").value("player2"))
            .andExpect(jsonPath("$[0].matchId").value(100))
            .andExpect(jsonPath("$[0].matchName").value("Test Match"))
            .andExpect(jsonPath("$[0].status").value("PENDING"));

        verify(gameInviteService).getMyInvites("player2");
    }

    @Test
    @WithMockUser(username = "player1", authorities = {"PLAYER"})
    void shouldReturnEmptyInvitesList() throws Exception {
        when(gameInviteService.getMyInvites("player1"))
            .thenReturn(List.of());

        mockMvc.perform(get(BASE_URL))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.size()").value(0));
    }

    @Test
    void shouldReturn401WhenNotAuthenticatedForGetInvites() throws Exception {
        mockMvc.perform(get(BASE_URL))
            .andExpect(status().isUnauthorized());
    }


    @Test
    @WithMockUser(username = "player1", authorities = {"PLAYER"})
    void shouldSendGameInvite() throws Exception {
        when(gameInviteService.sendInvite("player1", "player2", 100, "password123"))
            .thenReturn(gameInvite);

        mockMvc.perform(post(BASE_URL)
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(inviteRequest)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(1))
            .andExpect(jsonPath("$.senderUsername").value("player1"))
            .andExpect(jsonPath("$.recipientUsername").value("player2"))
            .andExpect(jsonPath("$.matchId").value(100))
            .andExpect(jsonPath("$.status").value("PENDING"));

        verify(gameInviteService).sendInvite("player1", "player2", 100, "password123");
    }

    @Test
    @WithMockUser(username = "player1", authorities = {"PLAYER"})
    void shouldSendGameInviteWithoutPassword() throws Exception {
        inviteRequest.setPassword(null);
        
        when(gameInviteService.sendInvite("player1", "player2", 100, null))
            .thenReturn(gameInvite);

        mockMvc.perform(post(BASE_URL)
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(inviteRequest)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(1));

        verify(gameInviteService).sendInvite("player1", "player2", 100, null);
    }

    @Test
    void shouldReturn401WhenNotAuthenticatedForSendInvite() throws Exception {
        mockMvc.perform(post(BASE_URL)
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(inviteRequest)))
            .andExpect(status().isUnauthorized());
    }


    @Test
    @WithMockUser(username = "player2", authorities = {"PLAYER"})
    void shouldAcceptGameInvite() throws Exception {
        gameInvite.setStatus(GameInviteStatus.ACCEPTED);
        
        when(gameInviteService.acceptInvite("player2", 1L))
            .thenReturn(gameInvite);

        mockMvc.perform(post(BASE_URL + "/1/accept")
                .with(csrf()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(1))
            .andExpect(jsonPath("$.status").value("ACCEPTED"));

        verify(gameInviteService).acceptInvite("player2", 1L);
    }

    @Test
    void shouldReturn401WhenNotAuthenticatedForAcceptInvite() throws Exception {
        mockMvc.perform(post(BASE_URL + "/1/accept")
                .with(csrf()))
            .andExpect(status().isUnauthorized());
    }


    @Test
    @WithMockUser(username = "player2", authorities = {"PLAYER"})
    void shouldDeclineGameInvite() throws Exception {
        gameInvite.setStatus(GameInviteStatus.DECLINED);
        
        when(gameInviteService.declineInvite("player2", 1L))
            .thenReturn(gameInvite);

        mockMvc.perform(post(BASE_URL + "/1/decline")
                .with(csrf()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(1))
            .andExpect(jsonPath("$.status").value("DECLINED"));

        verify(gameInviteService).declineInvite("player2", 1L);
    }

    @Test
    void shouldReturn401WhenNotAuthenticatedForDeclineInvite() throws Exception {
        mockMvc.perform(post(BASE_URL + "/1/decline")
                .with(csrf()))
            .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"ADMIN"})
    void shouldGetInvitesAsAdmin() throws Exception {
        when(gameInviteService.getMyInvites("admin"))
            .thenReturn(List.of());

        mockMvc.perform(get(BASE_URL))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.size()").value(0));

        verify(gameInviteService).getMyInvites("admin");
    }

    @Test
    @WithMockUser(username = "player1", authorities = {"PLAYER"})
    void shouldHandleMultipleInvites() throws Exception {
        GameInvite invite2 = new GameInvite();
        invite2.setId(2L);
        invite2.setSender(sender);
        invite2.setRecipient(recipient);
        
        Match match2 = new Match();
        match2.setId(101);
        match2.setName("Test Match 2");
        invite2.setMatch(match2);
        invite2.setStatus(GameInviteStatus.PENDING);
        invite2.setCreatedAt(LocalDateTime.now());

        when(gameInviteService.getMyInvites("player1"))
            .thenReturn(List.of(gameInvite, invite2));

        mockMvc.perform(get(BASE_URL))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.size()").value(2))
            .andExpect(jsonPath("$[0].matchId").value(100))
            .andExpect(jsonPath("$[1].matchId").value(101));
    }
}
