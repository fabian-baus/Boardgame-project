package es.us.dp1.lx_yy_25_26.my_game.match;


import es.us.dp1.lx_yy_25_26.my_game.model.NamedEntity;
import es.us.dp1.lx_yy_25_26.my_game.user.User;
import jakarta.persistence.*;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Getter
@Setter
@Entity
@EqualsAndHashCode(of = "id")
public class Match extends NamedEntity {
    String name;
    LocalDateTime start;
    LocalDateTime finish;
    String password;
    @ManyToOne
    @JoinColumn(name = "creator_id")
    User creator;
    @ManyToMany
        @JoinTable(
            name = "match_players",
            joinColumns = @JoinColumn(name = "match_id"),
            inverseJoinColumns = @JoinColumn(name = "player_id")
        )
    Set<User> players = new HashSet<>();
}
