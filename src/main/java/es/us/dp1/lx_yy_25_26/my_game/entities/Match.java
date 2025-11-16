package es.us.dp1.lx_yy_25_26.my_game.entities;

import es.us.dp1.lx_yy_25_26.my_game.exceptions.MatchFullException;
import es.us.dp1.lx_yy_25_26.my_game.model.NamedEntity;
import es.us.dp1.lx_yy_25_26.my_game.model.game.Colour;
import es.us.dp1.lx_yy_25_26.my_game.model.game.GamePhase;
import es.us.dp1.lx_yy_25_26.my_game.user.User;
import jakarta.persistence.*;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@Entity
@EqualsAndHashCode(of = "id")
public class Match extends NamedEntity {
    LocalDateTime start;
    LocalDateTime finish;
    String password;
    @ManyToOne
    @JoinColumn(name = "creator_id")
    User creator;

    @OneToMany(mappedBy = "match", cascade = CascadeType.ALL, orphanRemoval = true)
    List<GamePlayer> players = new ArrayList<>();

    @Enumerated(EnumType.STRING)
    private GamePhase phase;
    private int round;
    private int placementRound;
    private int startPlayerIndex;
    private int currentPerformIndex;
    private int cardIndex = 0;

    @OneToMany(mappedBy = "match", cascade = CascadeType.ALL)
    @OrderBy("boardIndex ASC")
    private List<BoardSector> sectors = new ArrayList<>();

    public void addPlayer(User user) {
        if (this.phase != GamePhase.LOBBY) {
            throw new IllegalStateException("Match is not in LOBBY phase.");
        }
        if (this.players.size() >= 3) {
            throw new MatchFullException("Game already full");
        }
        if (this.players.stream().anyMatch(gp -> gp.getUser().equals(user))) {
            throw new IllegalStateException("Player already added");
        }

        GamePlayer gamePlayer = new GamePlayer();
        gamePlayer.setUser(user);
        gamePlayer.setName(user.getUsername());
        gamePlayer.setMatch(this);
        gamePlayer.setScore(0);
        gamePlayer.setColour(Colour.values()[players.size()]);
        this.players.add(gamePlayer);
    }
    public void removePlayer(User user) {
        if (this.phase != GamePhase.LOBBY) {
            throw new IllegalStateException("Match is not in LOBBY phase.");
        }
        if (this.players.stream().noneMatch(gp -> gp.getUser().equals(user))) {
            throw new IllegalStateException("Player not in match");
        }
        this.players.removeIf(gp -> gp.getUser().equals(user));
    }
    public GamePlayer getGameplayer(User user){
        if (players.stream().anyMatch(gp -> gp.getUser().equals(user))) {
            return players.stream().filter(gp -> gp.getUser().equals(user)).findFirst().get();
        } else {
            return null;
        }
    }
    public boolean isInPerformPhase(){
        return (phase.equals(GamePhase.PERFORM_EXPAND) || phase.equals(GamePhase.PERFORM_EXPLORE) || phase.equals(GamePhase.PERFORM_EXTERMINATE));
    }
    public int getPlayerIndex(GamePlayer gamePlayer){
        for (int i = 0; i < players.size(); i++) {
            if (players.get(i).getId().equals(gamePlayer.getId())) {
                return i;
            }
        }
        return -1;
    }
}
