package es.us.dp1.lx_yy_25_26.my_game.statistic;

import es.us.dp1.lx_yy_25_26.my_game.user.User;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.jpatterns.jee.ModelViewController;

import java.time.LocalDateTime;

@Entity
@Table(
    name = "user_achievements",
    uniqueConstraints = {
        @UniqueConstraint(columnNames = {"user_id", "achievement_id"})
    }
)
@Data
@NoArgsConstructor
@ModelViewController.Model
public class UserAchievement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(optional = false)
    @JoinColumn(name = "achievement_id", nullable = false)
    private Achievement achievement;

    @Column(nullable = false)
    private Boolean unlocked = false;

    @Column(nullable = false)
    private Long progressValue = 0L;

    @Column(nullable = false)
    private LocalDateTime lastEvaluatedAt = LocalDateTime.now();

    @Column(nullable = true)
    private LocalDateTime unlockedAt;

    public UserAchievement(User user, Achievement achievement) {
        this.user = user;
        this.achievement = achievement;
        this.unlocked = false;
        this.progressValue = 0L;
        this.lastEvaluatedAt = LocalDateTime.now();
        this.unlockedAt = null;
    }
}