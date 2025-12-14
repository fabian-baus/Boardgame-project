package es.us.dp1.lx_yy_25_26.my_game.entities;

import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import es.us.dp1.lx_yy_25_26.my_game.model.NamedEntity;
import es.us.dp1.lx_yy_25_26.my_game.model.game.Colour;
import es.us.dp1.lx_yy_25_26.my_game.model.game.CommandType;
import es.us.dp1.lx_yy_25_26.my_game.user.User;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OrderColumn;
import lombok.Getter;
import lombok.Setter;


@Getter
@Setter
@Entity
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
    private int performIndex;
    private int exploreMovesCommited = 0;

    public boolean equals(GamePlayer g1) {
        return (g1.getId().equals(this.getId()) && g1.getMatch().equals(this.getMatch()));
    }

    public void incrementExploreMovesCommited() {
        this.exploreMovesCommited++;
    }
}
