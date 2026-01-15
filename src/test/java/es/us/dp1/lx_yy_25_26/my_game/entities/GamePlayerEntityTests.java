package es.us.dp1.lx_yy_25_26.my_game.entities;

import es.us.dp1.lx_yy_25_26.my_game.model.game.Colour;
import es.us.dp1.lx_yy_25_26.my_game.model.game.CommandType;
import es.us.dp1.lx_yy_25_26.my_game.user.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

public class GamePlayerEntityTests {
    
    private GamePlayer gamePlayer;
    private User user;
    private Match match;

    @BeforeEach
    void setUp() {
        gamePlayer = new GamePlayer();
        
        user = new User();
        user.setId(1);
        user.setUsername("player1");

        match = new Match();
        match.setId(1);
        match.setName("Test Match");
    }

    @Test
    @DisplayName("GamePlayer should store user and match correctly")
    void gamePlayerShouldStoreUserAndMatch() {
        gamePlayer.setUser(user);
        gamePlayer.setMatch(match);
        gamePlayer.setName("player1");

        assertThat(gamePlayer.getUser()).isEqualTo(user);
        assertThat(gamePlayer.getMatch()).isEqualTo(match);
        assertThat(gamePlayer.getName()).isEqualTo("player1");
    }

    @Test
    @DisplayName("GamePlayer should store score correctly")
    void gamePlayerShouldStoreScore() {
        gamePlayer.setScore(0);
        assertThat(gamePlayer.getScore()).isEqualTo(0);

        gamePlayer.setScore(10);
        assertThat(gamePlayer.getScore()).isEqualTo(10);
    }

    @Test
    @DisplayName("GamePlayer should store colour correctly")
    void gamePlayerShouldStoreColour() {
        gamePlayer.setColour(Colour.RED);
        assertThat(gamePlayer.getColour()).isEqualTo(Colour.RED);

        gamePlayer.setColour(Colour.BLUE);
        assertThat(gamePlayer.getColour()).isEqualTo(Colour.BLUE);
    }

    @Test
    @DisplayName("GamePlayer should manage plan list")
    void gamePlayerShouldManagePlan() {
        List<CommandType> plan = new ArrayList<>();
        plan.add(CommandType.EXPAND);
        plan.add(CommandType.EXPLORE);
        plan.add(CommandType.EXTERMINATE);

        gamePlayer.setPlan(plan);

        assertThat(gamePlayer.getPlan()).hasSize(3);
        assertThat(gamePlayer.getPlan()).containsExactly(
            CommandType.EXPAND, 
            CommandType.EXPLORE, 
            CommandType.EXTERMINATE
        );
    }

    @Test
    @DisplayName("GamePlayer should increment moves committed")
    void gamePlayerShouldIncrementMovesCommited() {
        gamePlayer.setMovesCommited(0);
        assertThat(gamePlayer.getMovesCommited()).isEqualTo(0);

        gamePlayer.incrementMovesCommited();
        assertThat(gamePlayer.getMovesCommited()).isEqualTo(1);

        gamePlayer.incrementMovesCommited();
        assertThat(gamePlayer.getMovesCommited()).isEqualTo(2);
    }

    @Test
    @DisplayName("GamePlayer should reset moves committed")
    void gamePlayerShouldResetMovesCommited() {
        gamePlayer.setMovesCommited(5);
        gamePlayer.resetMovesCommited();

        assertThat(gamePlayer.getMovesCommited()).isEqualTo(0);
    }

    @Test
    @DisplayName("GamePlayer should store winner status")
    void gamePlayerShouldStoreWinnerStatus() {
        gamePlayer.setWinner(false);
        assertThat(gamePlayer.isWinner()).isFalse();

        gamePlayer.setWinner(true);
        assertThat(gamePlayer.isWinner()).isTrue();
    }

    @Test
    @DisplayName("GamePlayer equals should compare by ID")
    void gamePlayerEqualsShouldCompareById() {
        GamePlayer gp1 = new GamePlayer();
        gp1.setId(1);

        GamePlayer gp2 = new GamePlayer();
        gp2.setId(1);

        GamePlayer gp3 = new GamePlayer();
        gp3.setId(2);

        assertThat(gp1.equals(gp2)).isTrue();
        assertThat(gp1.equals(gp3)).isFalse();
        assertThat(gp1.equals(null)).isFalse();
    }

    @Test
    @DisplayName("GamePlayer should detect if TriPrime controller")
    void gamePlayerShouldDetectTriPrimeController() {
        gamePlayer.setMatch(null);
        assertThat(gamePlayer.isTriPrimeController()).isFalse();
    }

    @Test
    @DisplayName("GamePlayer should store perform index")
    void gamePlayerShouldStorePerformIndex() {
        gamePlayer.setPerformIndex(0);
        assertThat(gamePlayer.getPerformIndex()).isEqualTo(0);

        gamePlayer.setPerformIndex(2);
        assertThat(gamePlayer.getPerformIndex()).isEqualTo(2);
    }
}
