package es.us.dp1.lx_yy_25_26.my_game.entities;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import es.us.dp1.lx_yy_25_26.my_game.model.NamedEntity;
import es.us.dp1.lx_yy_25_26.my_game.model.game.Colour;
import es.us.dp1.lx_yy_25_26.my_game.model.game.CommandType;
import es.us.dp1.lx_yy_25_26.my_game.user.User;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.jpatterns.jee.ModelViewController;

import java.util.ArrayList;
import java.util.List;


@Getter
@Setter
@Entity
@JsonIgnoreProperties(value = {"match"})
@ModelViewController.Model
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
    private int movesCommited = 0;
    private boolean isWinner = false;

    @JsonProperty("isTriPrimeController")
    public boolean isTriPrimeController() {
        if (this.match == null) return false;
        GamePlayer controller = this.match.getTriPrimeController();
        return this.equals(controller);
    }

    public boolean equals(GamePlayer g1) {
        if (g1 == null) return false;
        return (g1.getId().equals(this.getId()) && g1.getMatch().equals(this.getMatch()));
    }

    public void incrementMovesCommited() {
        this.movesCommited++;
    }
    public void resetMovesCommited(){
        this.movesCommited = 0;
    }
}
