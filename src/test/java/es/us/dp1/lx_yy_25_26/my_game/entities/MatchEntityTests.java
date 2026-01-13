package es.us.dp1.lx_yy_25_26.my_game.entities;

import es.us.dp1.lx_yy_25_26.my_game.exceptions.MatchFullException;
import es.us.dp1.lx_yy_25_26.my_game.model.game.GamePhase;
import es.us.dp1.lx_yy_25_26.my_game.user.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.ArrayList;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class MatchEntityTests {
    
    private Match match;
    private User creator;
    private User player1;
    private User player2;

    @BeforeEach
    void setUp() {
        match = new Match();
        
        creator = new User();
        creator.setId(1);
        creator.setUsername("creator");

        player1 = new User();
        player1.setId(2);
        player1.setUsername("player1");

        player2 = new User();
        player2.setId(3);
        player2.setUsername("player2");
    }

    @Test
    @DisplayName("Match should store basic properties")
    void matchShouldStoreBasicProperties() {
        match.setName("Test Match");
        match.setCreator(creator);
        match.setPassword("password123");
        match.setPhase(GamePhase.LOBBY);

        assertThat(match.getName()).isEqualTo("Test Match");
        assertThat(match.getCreator()).isEqualTo(creator);
        assertThat(match.getPassword()).isEqualTo("password123");
        assertThat(match.getPhase()).isEqualTo(GamePhase.LOBBY);
    }

    @Test
    @DisplayName("Match should store start and finish times")
    void matchShouldStoreTimestamps() {
        LocalDateTime start = LocalDateTime.now();
        LocalDateTime finish = start.plusHours(1);

        match.setStart(start);
        match.setFinish(finish);

        assertThat(match.getStart()).isEqualTo(start);
        assertThat(match.getFinish()).isEqualTo(finish);
    }

    @Test
    @DisplayName("Match should add players in LOBBY phase")
    void matchShouldAddPlayers() {
        match.setPhase(GamePhase.LOBBY);
        match.setPlayers(new ArrayList<>());

        match.addPlayer(player1);
        assertThat(match.getPlayers()).hasSize(1);
        assertThat(match.getPlayers().get(0).getUser()).isEqualTo(player1);

        match.addPlayer(player2);
        assertThat(match.getPlayers()).hasSize(2);
    }

    @Test
    @DisplayName("Match should throw exception when full")
    void matchShouldThrowExceptionWhenFull() {
        match.setPhase(GamePhase.LOBBY);
        match.setPlayers(new ArrayList<>());

        match.addPlayer(player1);
        match.addPlayer(player2);
        match.addPlayer(creator);

        User player4 = new User();
        player4.setId(4);
        player4.setUsername("player4");

        assertThrows(MatchFullException.class, () -> match.addPlayer(player4));
    }

    @Test
    @DisplayName("Match should remove players in LOBBY phase")
    void matchShouldRemovePlayers() {
        match.setPhase(GamePhase.LOBBY);
        match.setPlayers(new ArrayList<>());
        match.addPlayer(player1);
        match.addPlayer(player2);

        assertThat(match.getPlayers()).hasSize(2);

        match.removePlayer(player1);
        assertThat(match.getPlayers()).hasSize(1);
        assertThat(match.getPlayers().get(0).getUser()).isEqualTo(player2);
    }

    @Test
    @DisplayName("Match should check if user is host")
    void matchShouldCheckIfUserIsHost() {
        match.setCreator(creator);

        assertThat(match.isHost(creator)).isTrue();
        assertThat(match.isHost(player1)).isFalse();
    }

    @Test
    @DisplayName("Match should verify password correctly")
    void matchShouldVerifyPassword() {
        match.setPassword("correct123");

        assertThat(match.isPasswordCorrect("correct123")).isTrue();
        assertThat(match.isPasswordCorrect("wrong")).isFalse();

        match.setPassword(null);
        assertThat(match.isPasswordCorrect("anything")).isTrue();
    }

    @Test
    @DisplayName("Match should add viewers")
    void matchShouldAddViewers() {
        match.setViewers(new ArrayList<>());
        match.addViewer(player1);

        assertThat(match.getViewers()).hasSize(1);
        assertThat(match.checkIfUserIsViewer(player1)).isTrue();
        assertThat(match.checkIfUserIsViewer(player2)).isFalse();
    }

    @Test
    @DisplayName("Match should manage round and phase")
    void matchShouldManageRoundAndPhase() {
        match.setRound(1);
        match.setPhase(GamePhase.PLAN);

        assertThat(match.getRound()).isEqualTo(1);
        assertThat(match.getPhase()).isEqualTo(GamePhase.PLAN);
    }

    @Test
    @DisplayName("Match equals should compare by ID")
    void matchEqualsShouldCompareById() {
        Match match1 = new Match();
        match1.setId(1);

        Match match2 = new Match();
        match2.setId(1);

        Match match3 = new Match();
        match3.setId(2);

        assertThat(match1.equals(match2)).isTrue();
        assertThat(match1.equals(match3)).isFalse();
        assertThat(match1.equals(null)).isFalse();
    }

    @Test
    @DisplayName("Match should check if in perform phase")
    void matchShouldCheckIfInPerformPhase() {
        match.setPhase(GamePhase.PERFORM_EXPAND);
        assertThat(match.isInPerformPhase()).isTrue();

        match.setPhase(GamePhase.PERFORM_EXPLORE);
        assertThat(match.isInPerformPhase()).isTrue();

        match.setPhase(GamePhase.PERFORM_EXTERMINATE);
        assertThat(match.isInPerformPhase()).isTrue();

        match.setPhase(GamePhase.PLAN);
        assertThat(match.isInPerformPhase()).isFalse();
    }
}
