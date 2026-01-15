package es.us.dp1.lx_yy_25_26.my_game.entities;

import es.us.dp1.lx_yy_25_26.my_game.model.BaseEntity;
import es.us.dp1.lx_yy_25_26.my_game.user.User;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.jpatterns.jee.ModelViewController;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "notifications")
@ModelViewController.Model
public class Notification extends BaseEntity {

    @ManyToOne
    @JoinColumn(name = "recipient_id", nullable = false)
    private User recipient;

    @Enumerated(EnumType.STRING)
    private NotificationType type;

    private String title;

    private String message;

    private String link;

    private boolean read = false;

    private LocalDateTime createdAt = LocalDateTime.now();

    public enum NotificationType {
        FRIEND_REQUEST,
        FRIEND_ACCEPTED,
        GAME_INVITE,
        SYSTEM
    }
}
