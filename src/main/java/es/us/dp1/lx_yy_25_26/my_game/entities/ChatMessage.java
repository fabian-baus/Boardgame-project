package es.us.dp1.lx_yy_25_26.my_game.entities;

import es.us.dp1.lx_yy_25_26.my_game.entities.Match;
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
@ModelViewController.Model
public class ChatMessage extends BaseEntity {

    @ManyToOne
    private User sender;

    private String content;

    private LocalDateTime timestamp;

    @ManyToOne
    @JoinColumn(name = "match_id")
    private Match match;

    @ManyToOne
    @JoinColumn(name = "recipient_id")
    private User recipient;

    private boolean isPrivate;

}
