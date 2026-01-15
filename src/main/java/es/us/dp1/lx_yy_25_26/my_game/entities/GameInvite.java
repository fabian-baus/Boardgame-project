package es.us.dp1.lx_yy_25_26.my_game.entities;

import es.us.dp1.lx_yy_25_26.my_game.user.User;
import jakarta.annotation.Nullable;
import jakarta.persistence.*;
import lombok.Data;
import org.jpatterns.jee.ModelViewController;

import java.time.LocalDateTime;

@Entity
@Data
@Table(name = "game_invites")
@ModelViewController.Model
public class GameInvite {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "sender_id", nullable = false)
    private User sender;

    @ManyToOne
    @JoinColumn(name = "recipient_id", nullable = false)
    private User recipient;

    @ManyToOne
    @JoinColumn(name = "match_id", nullable = false)
    private Match match;

    @Enumerated(EnumType.STRING)
    private GameInviteStatus status;

    @Nullable
    private String password;

    private LocalDateTime createdAt = LocalDateTime.now();

    private LocalDateTime respondedAt;

    public enum GameInviteStatus {
        PENDING,
        ACCEPTED,
        DECLINED
    }
}
