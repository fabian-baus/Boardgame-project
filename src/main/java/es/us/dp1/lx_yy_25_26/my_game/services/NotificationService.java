package es.us.dp1.lx_yy_25_26.my_game.services;

import es.us.dp1.lx_yy_25_26.my_game.entities.Notification;
import es.us.dp1.lx_yy_25_26.my_game.exceptions.ResourceNotFoundException;
import es.us.dp1.lx_yy_25_26.my_game.repositories.NotificationRepository;
import es.us.dp1.lx_yy_25_26.my_game.user.User;
import es.us.dp1.lx_yy_25_26.my_game.user.UserRepository;
import es.us.dp1.lx_yy_25_26.my_game.user.UserService;
import lombok.RequiredArgsConstructor;
import org.jpatterns.jee.ModelViewController;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@ModelViewController.Model
public class NotificationService {
    private final NotificationRepository notificationRepository;
    private final UserService userService;
    private static final Logger log = LoggerFactory.getLogger(NotificationService.class);

    @Transactional
    public Notification createNotification(String recipientUsername, Notification.NotificationType type, String title, String message, String link) {
        User recipient = userService.findUser(recipientUsername);

        Notification notification = new Notification();
        notification.setRecipient(recipient);
        notification.setType(type);
        notification.setTitle(title);
        notification.setMessage(message);
        notification.setLink(link);

        log.info("Notification of type {} sent to user {}", type,  recipientUsername);
        return notificationRepository.save(notification);
    }

    @Transactional(readOnly = true)
    public List<Notification> getMyNotifications(String username) {
        return notificationRepository.findByRecipientUsernameOrderByCreatedAtDesc(username);
    }

    @Transactional(readOnly = true)
    public long getUnreadCount(String username) {
        return notificationRepository.countByRecipientUsernameAndReadFalse(username);
    }

    @Transactional
    public void markAsRead(String username, Integer notificationId) {
        Notification notification = notificationRepository.findByIdAndRecipientUsername(notificationId, username)
            .orElseThrow(() -> new ResourceNotFoundException("Notification", "id", notificationId));
        notification.setRead(true);
        notificationRepository.save(notification);
    }

    @Transactional
    public void markAllAsRead(String username) {
        List<Notification> notifications = notificationRepository.findByRecipientUsernameOrderByCreatedAtDesc(username);
        notifications.forEach(n -> n.setRead(true));
        notificationRepository.saveAll(notifications);
    }

    @Transactional
    public void delete(String username, Integer notificationId) {
        Notification notification = notificationRepository.findByIdAndRecipientUsername(notificationId, username)
            .orElseThrow(() -> new ResourceNotFoundException("Notification", "id", notificationId));
        notificationRepository.delete(notification);
    }
}
