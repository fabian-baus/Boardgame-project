package es.us.dp1.lx_yy_25_26.my_game.entities;

import java.time.LocalDateTime;

import es.us.dp1.lx_yy_25_26.my_game.user.User;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;
import org.jpatterns.jee.ModelViewController;


@Entity
@Data
@Table(name = "friendships", uniqueConstraints={
    @UniqueConstraint(columnNames = {"user_id", "friend_id"})
})

@Getter
@Setter
@ModelViewController.Model
public class Friendship {
    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional=false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne
    @JoinColumn(name = "friend_id")
    private User friend;

    private LocalDateTime friendsSince = LocalDateTime.now();

    protected Friendship() {}

    public Friendship(User user, User friend) {
        this.user = user;
        this.friend = friend;
    }
}
