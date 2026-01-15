package es.us.dp1.lx_yy_25_26.my_game.controller;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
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
import org.springframework.security.config.annotation.web.WebSecurityConfigurer;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import es.us.dp1.lx_yy_25_26.my_game.configuration.SecurityConfiguration;
import es.us.dp1.lx_yy_25_26.my_game.entities.Notification;
import es.us.dp1.lx_yy_25_26.my_game.entities.Notification.NotificationType;
import es.us.dp1.lx_yy_25_26.my_game.services.NotificationService;
import es.us.dp1.lx_yy_25_26.my_game.user.User;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Owner;


@Epic("Notifications Module")
@Feature("Notifications Management")
@Owner("DP1-team")
@WebMvcTest(controllers = NotificationController.class, 
    excludeFilters = @ComponentScan.Filter(type = FilterType.ASSIGNABLE_TYPE, classes = WebSecurityConfigurer.class), 
    excludeAutoConfiguration = SecurityConfiguration.class)
class NotificationControllerTest {

    private static final String BASE_URL = "/api/v1/notifications";

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private NotificationService notificationService;

    private User user;
    private Notification notification1;
    private Notification notification2;

    @BeforeEach
    void setup() {
        user = new User();
        user.setId(1);
        user.setUsername("player1");

        notification1 = new Notification();
        notification1.setId(1);
        notification1.setRecipient(user);
        notification1.setType(NotificationType.FRIEND_REQUEST);
        notification1.setTitle("New Friend Request");
        notification1.setMessage("player2 sent you a friend request");
        notification1.setLink("/friends/pending");
        notification1.setRead(false);
        notification1.setCreatedAt(LocalDateTime.now());

        notification2 = new Notification();
        notification2.setId(2);
        notification2.setRecipient(user);
        notification2.setType(NotificationType.GAME_INVITE);
        notification2.setTitle("Game Invitation");
        notification2.setMessage("You've been invited to a game");
        notification2.setLink("/games/123");
        notification2.setRead(true);
        notification2.setCreatedAt(LocalDateTime.now().minusHours(1));
    }


    @Test
    @WithMockUser(username = "player1", authorities = {"PLAYER"})
    void shouldGetMyNotifications() throws Exception {
        when(notificationService.getMyNotifications("player1"))
            .thenReturn(List.of(notification1, notification2));

        mockMvc.perform(get(BASE_URL))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.size()").value(2))
            .andExpect(jsonPath("$[0].id").value(1))
            .andExpect(jsonPath("$[0].type").value("FRIEND_REQUEST"))
            .andExpect(jsonPath("$[0].title").value("New Friend Request"))
            .andExpect(jsonPath("$[0].read").value(false))
            .andExpect(jsonPath("$[1].id").value(2))
            .andExpect(jsonPath("$[1].read").value(true));

        verify(notificationService).getMyNotifications("player1");
    }

    @Test
    @WithMockUser(username = "player1", authorities = {"PLAYER"})
    void shouldReturnEmptyNotificationsList() throws Exception {
        when(notificationService.getMyNotifications("player1"))
            .thenReturn(List.of());

        mockMvc.perform(get(BASE_URL))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.size()").value(0));
    }

    @Test
    void shouldReturn401WhenNotAuthenticatedForGetNotifications() throws Exception {
        mockMvc.perform(get(BASE_URL))
            .andExpect(status().isUnauthorized());
    }


    @Test
    @WithMockUser(username = "player1", authorities = {"PLAYER"})
    void shouldGetUnreadCount() throws Exception {
        when(notificationService.getUnreadCount("player1"))
            .thenReturn(3L);

        mockMvc.perform(get(BASE_URL + "/unread-count"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.count").value(3));

        verify(notificationService).getUnreadCount("player1");
    }

    @Test
    @WithMockUser(username = "player1", authorities = {"PLAYER"})
    void shouldGetZeroUnreadCount() throws Exception {
        when(notificationService.getUnreadCount("player1"))
            .thenReturn(0L);

        mockMvc.perform(get(BASE_URL + "/unread-count"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.count").value(0));
    }

    @Test
    void shouldReturn401WhenNotAuthenticatedForUnreadCount() throws Exception {
        mockMvc.perform(get(BASE_URL + "/unread-count"))
            .andExpect(status().isUnauthorized());
    }


    @Test
    @WithMockUser(username = "player1", authorities = {"PLAYER"})
    void shouldMarkNotificationAsRead() throws Exception {
        doNothing().when(notificationService).markAsRead("player1", 1);

        mockMvc.perform(post(BASE_URL + "/1/read")
                .with(csrf()))
            .andExpect(status().isOk());

        verify(notificationService).markAsRead("player1", 1);
    }

    @Test
    void shouldReturn401WhenNotAuthenticatedForMarkAsRead() throws Exception {
        mockMvc.perform(post(BASE_URL + "/1/read")
                .with(csrf()))
            .andExpect(status().isUnauthorized());
    }


    @Test
    @WithMockUser(username = "player1", authorities = {"PLAYER"})
    void shouldMarkAllNotificationsAsRead() throws Exception {
        doNothing().when(notificationService).markAllAsRead("player1");

        mockMvc.perform(post(BASE_URL + "/read-all")
                .with(csrf()))
            .andExpect(status().isOk());

        verify(notificationService).markAllAsRead("player1");
    }

    @Test
    void shouldReturn401WhenNotAuthenticatedForMarkAllAsRead() throws Exception {
        mockMvc.perform(post(BASE_URL + "/read-all")
                .with(csrf()))
            .andExpect(status().isUnauthorized());
    }


    @Test
    @WithMockUser(username = "player1", authorities = {"PLAYER"})
    void shouldDeleteNotification() throws Exception {
        doNothing().when(notificationService).delete("player1", 1);

        mockMvc.perform(delete(BASE_URL + "/1")
                .with(csrf()))
            .andExpect(status().isOk());

        verify(notificationService).delete("player1", 1);
    }

    @Test
    void shouldReturn401WhenNotAuthenticatedForDelete() throws Exception {
        mockMvc.perform(delete(BASE_URL + "/1")
                .with(csrf()))
            .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"ADMIN"})
    void shouldGetNotificationsAsAdmin() throws Exception {
        when(notificationService.getMyNotifications("admin"))
            .thenReturn(List.of());

        mockMvc.perform(get(BASE_URL))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.size()").value(0));

        verify(notificationService).getMyNotifications("admin");
    }
}
