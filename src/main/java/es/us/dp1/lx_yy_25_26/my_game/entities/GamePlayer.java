package es.us.dp1.lx_yy_25_26.my_game.entities;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import es.us.dp1.lx_yy_25_26.my_game.model.NamedEntity;
import es.us.dp1.lx_yy_25_26.my_game.model.game.Colour;
import es.us.dp1.lx_yy_25_26.my_game.model.game.CommandType;
import es.us.dp1.lx_yy_25_26.my_game.user.User;
import jakarta.persistence.*;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;


@Getter
@Setter
@Entity
@EqualsAndHashCode(of = {"match_id", "user_id"})
@JsonIgnoreProperties(value = {"match"})
public class GamePlayer extends NamedEntity {

    @ManyToOne
    @JoinColumn(name = "match_id")
    private Match match;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;
    private int score;
    @Enumerated(EnumType.STRING)
    private Colour colour;
    @ElementCollection(targetClass = CommandType.class)
    @CollectionTable(name = "game_player_plans", joinColumns = @JoinColumn(name = "game_player_id"))
    @Column(name = "command")
    @OrderColumn
    @Enumerated(EnumType.STRING)
    private List<CommandType> plan = new ArrayList<>();
}
