package es.us.dp1.lx_yy_25_26.my_game.services;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import es.us.dp1.lx_yy_25_26.my_game.entities.Notification;
import es.us.dp1.lx_yy_25_26.my_game.entities.Notification.NotificationType;
import es.us.dp1.lx_yy_25_26.my_game.exceptions.ResourceNotFoundException;
import es.us.dp1.lx_yy_25_26.my_game.repositories.NotificationRepository;
import es.us.dp1.lx_yy_25_26.my_game.user.User;
import es.us.dp1.lx_yy_25_26.my_game.user.UserService;

@ExtendWith(MockitoExtension.class)
class NotificationServiceTest {

    @Mock
    private NotificationRepository notificationRepository;

    @Mock
    private UserService userService;

    @InjectMocks
    private NotificationService notificationService;

    private User user;
    private Notification notification;

    @BeforeEach
    void setup() {
        user = new User();
        user.setId(1);
        user.setUsername("player1");

        notification = new Notification();
        notification.setId(1);
        notification.setRecipient(user);
        notification.setType(NotificationType.FRIEND_REQUEST);
        notification.setTitle("New Friend Request");
        notification.setMessage("player2 sent you a friend request");
        notification.setLink("/friends/pending");
        notification.setRead(false);
        notification.setCreatedAt(LocalDateTime.now());
    }


    @Test
    @DisplayName("Should create notification successfully")
    void shouldCreateNotificationSuccessfully() {
        when(userService.findUser("player1")).thenReturn(user);
        when(notificationRepository.save(any(Notification.class)))
            .thenAnswer(inv -> {
                Notification n = inv.getArgument(0);
                n.setId(1);
                return n;
            });

        Notification result = notificationService.createNotification(
            "player1",
            Notification.NotificationType.FRIEND_REQUEST,
            "Test Title",
            "Test Message",
            "/test/link"
        );

        assertThat(result.getId()).isNotNull();
        assertThat(result.getRecipient()).isEqualTo(user);
        assertThat(result.getTitle()).isEqualTo("Test Title");
        assertThat(result.getMessage()).isEqualTo("Test Message");
        assertThat(result.getLink()).isEqualTo("/test/link");

        verify(userService).findUser("player1");
        verify(notificationRepository).save(any(Notification.class));
    }


    @Test
    @DisplayName("Should get my notifications")
    void shouldGetMyNotifications() {
        when(notificationRepository.findByRecipientUsernameOrderByCreatedAtDesc("player1"))
            .thenReturn(List.of(notification));

        List<Notification> result = notificationService.getMyNotifications("player1");

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getTitle()).isEqualTo("New Friend Request");
        verify(notificationRepository).findByRecipientUsernameOrderByCreatedAtDesc("player1");
    }

    @Test
    @DisplayName("Should return empty list when no notifications")
    void shouldReturnEmptyListWhenNoNotifications() {
        when(notificationRepository.findByRecipientUsernameOrderByCreatedAtDesc("player1"))
            .thenReturn(List.of());

        List<Notification> result = notificationService.getMyNotifications("player1");

        assertThat(result).isEmpty();
    }


    @Test
    @DisplayName("Should get unread count")
    void shouldGetUnreadCount() {
        when(notificationRepository.countByRecipientUsernameAndReadFalse("player1"))
            .thenReturn(3L);

        long count = notificationService.getUnreadCount("player1");

        assertThat(count).isEqualTo(3L);
        verify(notificationRepository).countByRecipientUsernameAndReadFalse("player1");
    }

    @Test
    @DisplayName("Should return zero when no unread notifications")
    void shouldReturnZeroWhenNoUnreadNotifications() {
        when(notificationRepository.countByRecipientUsernameAndReadFalse("player1"))
            .thenReturn(0L);

        long count = notificationService.getUnreadCount("player1");

        assertThat(count).isEqualTo(0L);
    }


    @Test
    @DisplayName("Should mark notification as read")
    void shouldMarkNotificationAsRead() {
        when(notificationRepository.findByIdAndRecipientUsername(1, "player1"))
            .thenReturn(Optional.of(notification));
        when(notificationRepository.save(notification))
            .thenReturn(notification);

        notificationService.markAsRead("player1", 1);

        assertThat(notification.isRead()).isTrue();
        verify(notificationRepository).findByIdAndRecipientUsername(1, "player1");
        verify(notificationRepository).save(notification);
    }

    @Test
    @DisplayName("Should throw exception when notification not found for markAsRead")
    void shouldThrowExceptionWhenNotificationNotFoundForMarkAsRead() {
        when(notificationRepository.findByIdAndRecipientUsername(anyInt(), anyString()))
            .thenReturn(Optional.empty());

        assertThatThrownBy(() -> notificationService.markAsRead("player1", 999))
            .isInstanceOf(ResourceNotFoundException.class);

        verify(notificationRepository).findByIdAndRecipientUsername(999, "player1");
    }


    @Test
    @DisplayName("Should mark all notifications as read")
    void shouldMarkAllNotificationsAsRead() {
        Notification notification2 = new Notification();
        notification2.setId(2);
        notification2.setRecipient(user);
        notification2.setType(NotificationType.GAME_INVITE);
        notification2.setTitle("Game Invite");
        notification2.setMessage("You've been invited");
        notification2.setRead(false);

        when(notificationRepository.findByRecipientUsernameOrderByCreatedAtDesc("player1"))
            .thenReturn(List.of(notification, notification2));

        notificationService.markAllAsRead("player1");

        assertThat(notification.isRead()).isTrue();
        assertThat(notification2.isRead()).isTrue();
        verify(notificationRepository).saveAll(any());
    }

    @Test
    @DisplayName("Should handle empty list when marking all as read")
    void shouldHandleEmptyListWhenMarkingAllAsRead() {
        when(notificationRepository.findByRecipientUsernameOrderByCreatedAtDesc("player1"))
            .thenReturn(List.of());

        notificationService.markAllAsRead("player1");

        verify(notificationRepository).saveAll(List.of());
    }


    @Test
    @DisplayName("Should delete notification")
    void shouldDeleteNotification() {
        when(notificationRepository.findByIdAndRecipientUsername(1, "player1"))
            .thenReturn(Optional.of(notification));

        notificationService.delete("player1", 1);

        verify(notificationRepository).findByIdAndRecipientUsername(1, "player1");
        verify(notificationRepository).delete(notification);
    }

    @Test
    @DisplayName("Should throw exception when notification not found for delete")
    void shouldThrowExceptionWhenNotificationNotFoundForDelete() {
        when(notificationRepository.findByIdAndRecipientUsername(anyInt(), anyString()))
            .thenReturn(Optional.empty());

        assertThatThrownBy(() -> notificationService.delete("player1", 999))
            .isInstanceOf(ResourceNotFoundException.class);

        verify(notificationRepository).findByIdAndRecipientUsername(999, "player1");
    }
}
