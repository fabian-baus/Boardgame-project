package es.us.dp1.lx_yy_25_26.my_game.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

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

import es.us.dp1.lx_yy_25_26.my_game.api.dto.FriendRequestDto;
import es.us.dp1.lx_yy_25_26.my_game.configuration.SecurityConfiguration;
import es.us.dp1.lx_yy_25_26.my_game.entities.FriendRequest;
import es.us.dp1.lx_yy_25_26.my_game.services.FriendService;
import es.us.dp1.lx_yy_25_26.my_game.user.User;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Owner;

/**
 * Test class for {@link FriendController}
 */
@Epic("Friends Module")
@Feature("Friends Management")
@Owner("DP1-team")
@WebMvcTest(controllers = FriendController.class, 
    excludeFilters = @ComponentScan.Filter(type = FilterType.ASSIGNABLE_TYPE, classes = WebSecurityConfigurer.class), 
    excludeAutoConfiguration = SecurityConfiguration.class)
class FriendControllerTest {

    private static final String BASE_URL = "/api/v1/friends";

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private FriendService friendService;

    @Autowired
    private ObjectMapper objectMapper;

    private FriendRequestDto friendRequestDto;
    private User user1;
    private User user2;

    @BeforeEach
    void setup() {
        user1 = new User();
        user1.setId(1);
        user1.setUsername("player1");

        user2 = new User();
        user2.setId(2);
        user2.setUsername("player2");

        friendRequestDto = new FriendRequestDto();
        friendRequestDto.setSenderId(1);
        friendRequestDto.setReceiverId(2);
    }

    // ---------- Send Friend Request ----------

    @Test
    @WithMockUser(username = "player1", authorities = {"PLAYER"})
    void shouldSendFriendRequest() throws Exception {
        doNothing().when(friendService).sendFriendRequest(1, 2);

        mockMvc.perform(post(BASE_URL + "/request")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(friendRequestDto)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$").value("Friend request sent."));

        verify(friendService).sendFriendRequest(1, 2);
    }

    @Test
    @WithMockUser(username = "player1", authorities = {"PLAYER"})
    void shouldReturn400WhenSendingDuplicateFriendRequest() throws Exception {
        doThrow(new IllegalArgumentException("Friend request already exists"))
            .when(friendService).sendFriendRequest(anyInt(), anyInt());

        mockMvc.perform(post(BASE_URL + "/request")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(friendRequestDto)))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$").value("Friend request already exists"));
    }

    @Test
    void shouldReturn401WhenNotAuthenticatedForSendRequest() throws Exception {
        mockMvc.perform(post(BASE_URL + "/request")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(friendRequestDto)))
            .andExpect(status().isUnauthorized());
    }

    // ---------- Accept Friend Request ----------

    @Test
    @WithMockUser(username = "player1", authorities = {"PLAYER"})
    void shouldAcceptFriendRequest() throws Exception {
        doNothing().when(friendService).acceptFriendRequest(1L);

        mockMvc.perform(post(BASE_URL + "/accept")
                .with(csrf())
                .param("requestId", "1"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$").value("Friend request accepted."));

        verify(friendService).acceptFriendRequest(1L);
    }

    @Test
    @WithMockUser(username = "player1", authorities = {"PLAYER"})
    void shouldReturn400WhenAcceptingNonExistentRequest() throws Exception {
        doThrow(new IllegalArgumentException("Friend request not found"))
            .when(friendService).acceptFriendRequest(anyLong());

        mockMvc.perform(post(BASE_URL + "/accept")
                .with(csrf())
                .param("requestId", "999"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$").value("Friend request not found"));
    }

    // ---------- Decline Friend Request ----------

    @Test
    @WithMockUser(username = "player1", authorities = {"PLAYER"})
    void shouldDeclineFriendRequest() throws Exception {
        doNothing().when(friendService).declineFriendRequest(1L);

        mockMvc.perform(post(BASE_URL + "/decline")
                .with(csrf())
                .param("requestId", "1"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$").value("Friend request declined."));

        verify(friendService).declineFriendRequest(1L);
    }

    @Test
    @WithMockUser(username = "player1", authorities = {"PLAYER"})
    void shouldReturn400WhenDecliningNonExistentRequest() throws Exception {
        doThrow(new IllegalArgumentException("Friend request not found"))
            .when(friendService).declineFriendRequest(anyLong());

        mockMvc.perform(post(BASE_URL + "/decline")
                .with(csrf())
                .param("requestId", "999"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$").value("Friend request not found"));
    }

    // ---------- Get Friends List ----------

    @Test
    @WithMockUser(username = "player1", authorities = {"PLAYER"})
    void shouldGetFriendsList() throws Exception {
        when(friendService.getFriendsList(1))
            .thenReturn(List.of(user2));

        mockMvc.perform(get(BASE_URL + "/list")
                .param("userId", "1"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.size()").value(1))
            .andExpect(jsonPath("$[0].id").value(2))
            .andExpect(jsonPath("$[0].username").value("player2"));

        verify(friendService).getFriendsList(1);
    }

    @Test
    @WithMockUser(username = "player1", authorities = {"PLAYER"})
    void shouldReturnEmptyFriendsList() throws Exception {
        when(friendService.getFriendsList(1))
            .thenReturn(List.of());

        mockMvc.perform(get(BASE_URL + "/list")
                .param("userId", "1"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.size()").value(0));
    }

    @Test
    @WithMockUser(username = "player1", authorities = {"PLAYER"})
    void shouldReturn400WhenGettingFriendsListForInvalidUser() throws Exception {
        when(friendService.getFriendsList(anyInt()))
            .thenThrow(new IllegalArgumentException("User not found"));

        mockMvc.perform(get(BASE_URL + "/list")
                .param("userId", "999"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$").value("User not found"));
    }

    // ---------- Get Pending Requests ----------

    @Test
    @WithMockUser(username = "player1", authorities = {"PLAYER"})
    void shouldGetPendingRequests() throws Exception {
        FriendRequest request = new FriendRequest();
        request.setId(1L);
        request.setSender(user2);
        request.setReceiver(user1);

        when(friendService.getPendingRequests(1))
            .thenReturn(List.of(request));

        mockMvc.perform(get(BASE_URL + "/pending")
                .param("userId", "1"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.size()").value(1))
            .andExpect(jsonPath("$[0].id").value(1));

        verify(friendService).getPendingRequests(1);
    }

    @Test
    @WithMockUser(username = "player1", authorities = {"PLAYER"})
    void shouldReturnEmptyPendingRequests() throws Exception {
        when(friendService.getPendingRequests(1))
            .thenReturn(List.of());

        mockMvc.perform(get(BASE_URL + "/pending")
                .param("userId", "1"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.size()").value(0));
    }

    // ---------- Remove Friend ----------

    @Test
    @WithMockUser(username = "player1", authorities = {"PLAYER"})
    void shouldRemoveFriend() throws Exception {
        doNothing().when(friendService).removeFriend(1, 2);

        mockMvc.perform(post(BASE_URL + "/remove")
                .with(csrf())
                .param("userId", "1")
                .param("friendId", "2"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$").value("Friend removed."));

        verify(friendService).removeFriend(1, 2);
    }

    @Test
    @WithMockUser(username = "player1", authorities = {"PLAYER"})
    void shouldReturn400WhenRemovingNonExistentFriendship() throws Exception {
        doThrow(new IllegalArgumentException("Friendship not found"))
            .when(friendService).removeFriend(anyInt(), anyInt());

        mockMvc.perform(post(BASE_URL + "/remove")
                .with(csrf())
                .param("userId", "1")
                .param("friendId", "999"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$").value("Friendship not found"));
    }

    @Test
    void shouldReturn401WhenNotAuthenticatedForRemoveFriend() throws Exception {
        mockMvc.perform(post(BASE_URL + "/remove")
                .with(csrf())
                .param("userId", "1")
                .param("friendId", "2"))
            .andExpect(status().isUnauthorized());
    }
}
