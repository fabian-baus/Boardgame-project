package es.us.dp1.lx_yy_25_26.my_game.match;

import es.us.dp1.lx_yy_25_26.my_game.entities.BoardHex;
import es.us.dp1.lx_yy_25_26.my_game.entities.BoardSector;
import es.us.dp1.lx_yy_25_26.my_game.entities.GamePlayer;
import es.us.dp1.lx_yy_25_26.my_game.entities.Match;
import es.us.dp1.lx_yy_25_26.my_game.exceptions.MatchFullException;
import es.us.dp1.lx_yy_25_26.my_game.model.game.CommandType;
import es.us.dp1.lx_yy_25_26.my_game.model.game.GamePhase;
import es.us.dp1.lx_yy_25_26.my_game.user.User;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import java.util.List;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;


public class MatchEntityTests{
    private Match match;
    private User user1;
    private User user2;
    private User user3;

    @BeforeEach
    void setUp() {
        match = new Match();
        match.setPhase(GamePhase.LOBBY);
        user1 = new User(); user1.setUsername("Player1"); user1.setId(1);
        user2 = new User(); user2.setUsername("Player2"); user2.setId(2);
        user3 = new User(); user3.setUsername("Player3"); user3.setId(3);
    }
    //-- TESTS FOR ADD PLAYER
    @Test
    @DisplayName("Player should be added to lobby")
    void playerShouldBeAddedToLobby() {
        match.addPlayer(user1);

        assertThat(match.getPlayers().size()).isEqualTo(1);
        GamePlayer gp = match.getPlayers().get(0);
        assertThat(gp.getName()).isEqualTo("Player1");
        assertThat(gp.getPerformIndex()).isEqualTo(0);
        assertThat(gp.getMatch()).isEqualTo(match);
    }

    @Test
    @DisplayName("Method throws exception for adding more than 3 people")
    void shouldThrowExceptionWhenFull (){
        match.addPlayer(user1);
        match.addPlayer(user2);
        match.addPlayer(user3);
        User user4 = new User();
        assertThrows(MatchFullException.class, () -> match.addPlayer(user4));
    }

    @Test
    @DisplayName("Method throws exception when adding player in wrong phase")
    void addingShouldThrowExceptionWhenNotInLobby (){
        match.setPhase(GamePhase.PLAN);
        assertThrows(IllegalStateException.class, () -> match.addPlayer(user1));
    }

    @Test
    @DisplayName("Method throws exception when adding the same player twice")
    void shouldNotAddSamePlayerTwice() {
        match.addPlayer(user1);
        assertThrows(IllegalStateException.class, () -> match.addPlayer(user1));
    }
    //-- TESTS FOR REMOVE PLAYER
    @Test
    @DisplayName("Player should removed from match")
    void playerShouldBeRemoved(){
        match.addPlayer(user1);
        match.addPlayer(user2);
        assertThat(match.getPlayers().size()).isEqualTo(2);
        match.removePlayer(user1);
        assertThat(match.getPlayers().size()).isEqualTo(1);
        assertThat(match.getPlayers())
            .extracting(GamePlayer::getUser)
            .contains(user2)
            .doesNotContain(user1);
    }

    @Test
    @DisplayName("Remove Player throws exception when removing player in wrong phase")
    void removingThrowsExceptionWhenNotInLobby (){
        match.addPlayer(user1);
        match.setPhase(GamePhase.PLAN);
        assertThrows(IllegalStateException.class, () -> match.removePlayer(user1));
    }

    @Test
    @DisplayName("Remove Player throws exception when removing nonexistent player")
    void removingNonexistentPlayerThrowsException (){
        match.addPlayer(user1);
        match.addPlayer(user2);
        assertThrows(IllegalStateException.class, () -> match.removePlayer(user3));
    }

    @Test
    @DisplayName("Get Gameplayer correctly returns gameplayer")
    void correctlyReturnsGamePlayer(){
        match.addPlayer(user1);
        assertThat(match.getGameplayer(user1).getUser()).isEqualTo(user1);
        assertThat(match.getGameplayer(user2)).isEqualTo(null);
    }

    @ParameterizedTest
    @EnumSource(value = GamePhase.class, names = {"PERFORM_EXPAND", "PERFORM_EXPLORE", "PERFORM_EXTERMINATE"})
    @DisplayName("In Perform Phase Should return true for all Perform phases")
    void shouldReturnTrueForPerformPhases(GamePhase phase) {
        match.setPhase(phase);
        assertThat(match.isInPerformPhase()).isTrue();
    }
    @ParameterizedTest
    @EnumSource(value = GamePhase.class, names = {"LOBBY", "PLAN", "INITIAL_PLACING", "EXPLOIT_SUSTAIN", "EXPLOIT_SELECT", "EXPLOIT_SCORE", "FINISHED"}) // names is optional, can exclude others
    @DisplayName("In Perform Phase Should return false for non-Perform phases")
    void shouldReturnFalseForNonPerformPhases(GamePhase phase) {
        match.setPhase(phase);
        assertThat(match.isInPerformPhase()).isFalse();
    }

    @Test
    @DisplayName("UpdatePlayerOrder correctly orders turns of players given their plans with all different commands")
    void calculatesCorrectPlayerOrderWithDifferentCommands(){
        fillAndStartMatch();
        match.setCardIndex(0);
        match.updatePlayerOrder();

        assertThat(match.getPlayers().get(0).getPerformIndex()).isEqualTo(0);
        assertThat(match.getPlayers().get(1).getPerformIndex()).isEqualTo(1);
        assertThat(match.getPlayers().get(2).getPerformIndex()).isEqualTo(2);
    }

    @Test
    @DisplayName("Update Player Order correctly orders turns of players given equal commands")
    void calculatesCorrectPlayerOrderWithSameCommands(){
        fillAndStartMatch();
        match.setCardIndex(1);
        match.updatePlayerOrder();

        assertThat(match.getPlayers().get(0).getPerformIndex()).isEqualTo(2);
        assertThat(match.getPlayers().get(1).getPerformIndex()).isEqualTo(0);
        assertThat(match.getPlayers().get(2).getPerformIndex()).isEqualTo(1);
    }

    @Test
    @DisplayName("Update Player Order throws exception given invalid card index")
    void throwsExceptionWhenInvalidCardIndex(){
        fillAndStartMatch();
        match.setCardIndex(3);
        assertThrows(IllegalStateException.class, () -> match.updatePlayerOrder());
    }

    @Test
    @DisplayName("Update Phase correctly updates phase")
    void updatesPhasesCorrectly(){
        fillAndStartMatch();
        match.setCardIndex(0);
        match.updatePlayerOrder();
        match.updatePhase();
        assertThat(match.getPhase()).isEqualTo(GamePhase.PERFORM_EXPAND);
        match.setCardIndex(2);
        match.updatePlayerOrder();
        match.updatePhase();
        assertThat(match.getPhase()).isEqualTo(GamePhase.PERFORM_EXPLORE);
    }

    @Test
    @DisplayName("Get Current Player gets correct player")
    void getCurrentPlayerCorrectPlayer(){
        fillAndStartMatch();
        match.setCardIndex(0);

        match.updatePlayerOrder();

        assertThat(match.getCurrentPlayer()).extracting(GamePlayer::getUser).isEqualTo(user1);

        match.setCardIndex(1);
        match.updatePlayerOrder();

        assertThat(match.getCurrentPlayer()).extracting(GamePlayer::getUser).isEqualTo(user2);
    }

    @Test
    @DisplayName("Get current player throws exception when not finding a player")
    void throwsExceptionWhenNotFindingPlayer(){
        fillAndStartMatch();
        match.setCurrentPerformIndex(3);
        match.setCardIndex(0);
        match.updatePlayerOrder();

        assertThrows(IllegalStateException.class, () -> match.getCurrentPlayer());
    }
    @Test
    @DisplayName("Update Perform Index increments index correctly within same round")
    void shouldIncrementPerformIndexWithinRound() {
        fillAndStartMatch();
        match.setRound(1);
        match.setCurrentPerformIndex(0);
        match.setCardIndex(0);
        match.updatePlayerOrder();

        match.updatePerformIndex();

        assertThat(match.getCurrentPerformIndex()).isEqualTo(1);
        assertThat(match.getRound()).isEqualTo(1);
        assertThat(match.getPhase()).isEqualTo(GamePhase.PERFORM_EXPLORE);
    }

    @Test
    @DisplayName("Update Perform Index throws exception when round exceeds max")
    void throwsExceptionWhenRoundExceedsMax() {
        fillAndStartMatch();
        match.setRound(10);
        match.setCurrentPerformIndex(0);
        assertThrows(IllegalStateException.class, () -> match.updatePerformIndex());
    }

    @Test
    @DisplayName("Update Perform Index throws exception when index exceeds max")
    void throwsExceptionWhenIndexExceedsMax() {
        fillAndStartMatch();
        match.setRound(1);
        match.setCurrentPerformIndex(3);
        assertThrows(IllegalStateException.class, () -> match.updatePerformIndex());
    }

    @Test
    @DisplayName("Increment initial perform index cannot be called in invalid phase")
    void incrementPerformIndexInvalidPhase(){
        match.setPhase(GamePhase.LOBBY);
        assertThrows(IllegalStateException.class, () -> match.incrementInitialPerformIndex());
    }

    @Test
    @DisplayName("Increment initial perform index throws exception for invalid states")
    void incrementInitialPerformIndexInvalidStates(){
        match.setCurrentPerformIndex(Match.MAX_PERFORM_INDEX + 1);
        assertThrows(IllegalStateException.class, () -> match.incrementInitialPerformIndex());
        match.setCurrentPerformIndex(0);
        match.setPlacementRound(Match.MAX_INITIAL_ROUNDS);
        assertThrows(IllegalStateException.class, () -> match.incrementInitialPerformIndex());
    }

    @Test
    @DisplayName("Increment initial perform index increments perform index for first round")
    void incrementInitialPerformIndexFirstPlacementRound(){
        match.setPhase(GamePhase.INITIAL_PLACING);
        match.setPlacementRound(0);
        match.setCurrentPerformIndex(0);

        match.incrementInitialPerformIndex();

        assertThat(match.getCurrentPerformIndex()).isEqualTo(1);
        assertThat(match.getPlacementRound()).isEqualTo(0);
    }

    @Test
    @DisplayName("Increment initial Perorm index decrements perform index for second round")
    void incrementInitialPerformIndexSecondPlacementRound(){
        match.setPhase(GamePhase.INITIAL_PLACING);
        match.setPlacementRound(1);
        match.setCurrentPerformIndex(Match.MAX_PERFORM_INDEX);

        match.incrementInitialPerformIndex();

        assertThat(match.getCurrentPerformIndex()).isEqualTo(Match.MAX_PERFORM_INDEX-1);
        assertThat(match.getPlacementRound()).isEqualTo(1);
    }

    @Test
    @DisplayName("Increment initial Perform index sets phase to PLAN when setup both rounds completed")
    void incrementInitialPerformIndexCompletedPlacementRound(){
        match.setPhase(GamePhase.INITIAL_PLACING);
        match.setPlacementRound(1);
        match.setCurrentPerformIndex(0);

        match.incrementInitialPerformIndex();

        assertThat(match.getPhase()).isEqualTo(GamePhase.PLAN);
    }
    private void fillAndStartMatch(){
        match.addPlayer(user1);
        match.addPlayer(user2);
        match.addPlayer(user3);
        match.getPlayers().get(0).setId(1);
        match.getPlayers().get(1).setId(2);
        match.getPlayers().get(2).setId(3);
        match.setPhase(GamePhase.PLAN);
        match.getPlayers().get(0).setPlan(List.of(CommandType.EXPAND, CommandType.EXPLORE, CommandType.EXTERMINATE));
        match.getPlayers().get(1).setPlan(List.of(CommandType.EXPLORE, CommandType.EXPAND, CommandType.EXTERMINATE));
        match.getPlayers().get(2).setPlan(List.of(CommandType.EXTERMINATE, CommandType.EXPAND, CommandType.EXPLORE));
    }

    //-- TESTS FOR VIEWERS
    @Test
    @DisplayName("Viewer should be added to match")
    void viewerShouldBeAdded() {
        match.addViewer(user1);
        assertThat(match.getViewers()).contains(user1);
        assertThat(match.checkIfUserIsViewer(user1)).isTrue();
    }

    @Test
    @DisplayName("Adding duplicate viewer throws exception")
    void addingDuplicateViewerThrowsException() {
        match.addViewer(user1);
        assertThrows(IllegalStateException.class, () -> match.addViewer(user1));
    }

    @Test
    @DisplayName("Check if user is viewer returns false for non-viewers")
    void shouldReturnFalseForNonViewer() {
        assertThat(match.checkIfUserIsViewer(user1)).isFalse();
    }

    //-- TESTS FOR HOST & PASSWORD
    @Test
    @DisplayName("Is Host returns true for creator")
    void isHostReturnsTrueForCreator() {
        match.setCreator(user1);
        assertThat(match.isHost(user1)).isTrue();
    }

    @Test
    @DisplayName("Is Host returns false for non-creator")
    void isHostReturnsFalseForNonCreator() {
        match.setCreator(user1);
        assertThat(match.isHost(user2)).isFalse();
    }

    @Test
    @DisplayName("Password check returns true for correct password")
    void passwordCheckReturnsTrueForCorrect() {
        match.setPassword("secret");
        assertThat(match.isPasswordCorrect("secret")).isTrue();
    }

    @Test
    @DisplayName("Password check returns false for incorrect password")
    void passwordCheckReturnsFalseForIncorrect() {
        match.setPassword("secret");
        assertThat(match.isPasswordCorrect("wrong")).isFalse();
    }

    @Test
    @DisplayName("Password check returns true if match has no password")
    void passwordCheckReturnsTrueForNullPassword() {
        match.setPassword(null);
        assertThat(match.isPasswordCorrect("anything")).isTrue();
    }

    //-- TESTS FOR COMMANDS & PLANS
    @Test
    @DisplayName("Get Command Size calculates correct size based on plans")
    void getCommandSizeCalculatesCorrectly() {
        fillAndStartMatch(); // All 3 players added
        // user1 plan: EXPAND, EXPLORE, EXTERMINATE
        // user2 plan: EXPLORE, EXPAND, EXTERMINATE
        // user3 plan: EXTERMINATE, EXPAND, EXPLORE

        match.setCardIndex(0);
        // Index 0: EXPAND (u1), EXPLORE (u2), EXTERMINATE (u3)
        // Count for EXPAND = 1. Formula: 4 - 1 = 3.
        assertThat(match.getCommandSize(CommandType.EXPAND)).isEqualTo(3);

        match.setCardIndex(1);
        // Index 1: EXPLORE (u1), EXPAND (u2), EXPAND (u3)
        // Count for EXPAND = 2. Formula: 4 - 2 = 2.
        assertThat(match.getCommandSize(CommandType.EXPAND)).isEqualTo(2);
    }

    @Test
    @DisplayName("Is Current Command returns true if it matches current player's plan")
    void isCurrentCommandReturnsTrueIfMatching() {
        fillAndStartMatch();
        match.setCardIndex(0);
        match.updatePlayerOrder();
        // Order at index 0: EXPAND(u1) -> EXPLORE(u2) -> EXTERMINATE(u3)
        // Current player is u1 (PerformIndex 0)

        assertThat(match.isCurrentCommand(CommandType.EXPAND)).isTrue();
        assertThat(match.isCurrentCommand(CommandType.EXPLORE)).isFalse();
    }

    @Test
    @DisplayName("All plans submitted returns true only when all players have plans")
    void allPlansSubmittedChecksCorrectly() {
        match.addPlayer(user1);
        match.addPlayer(user2);

        match.getPlayers().get(0).setPlan(List.of(CommandType.EXPAND));
        assertThat(match.allPlansSubmitted()).isFalse();

        match.getPlayers().get(1).setPlan(List.of(CommandType.EXPAND));
        assertThat(match.allPlansSubmitted()).isTrue();
    }

    //-- TESTS FOR ROUND TRANSITIONS
    @Test
    @DisplayName("Update Perform Index transitions to EXPLOIT_SUSTAIN when cards finished")
    void updatePerformIndexTransitionsToSustain() {
        fillAndStartMatch();
        match.setRound(1);
        match.setCardIndex(Match.COMMAND_COUNT - 1); // Last card (index 2)
        match.setCurrentPerformIndex(Match.MAX_PERFORM_INDEX); // Last player (index 2)

        match.updatePerformIndex();

        assertThat(match.getPhase()).isEqualTo(GamePhase.EXPLOIT_SUSTAIN);
        assertThat(match.getCurrentPerformIndex()).isEqualTo(0);
        assertThat(match.getCardIndex()).isEqualTo(0);
    }

    @Test
    @DisplayName("Start New Round resets indices and rotates start player")
    void startNewRoundResetsStateCorrectly() {
        fillAndStartMatch();
        match.setRound(1);
        match.setStartPlayerIndex(0);
        match.getScoredSectorIds().add(99);

        match.startNewRound();

        assertThat(match.getRound()).isEqualTo(2);
        assertThat(match.getCardIndex()).isEqualTo(0);
        assertThat(match.getPhase()).isEqualTo(GamePhase.PLAN);
        assertThat(match.getScoredSectorIds()).isEmpty();

        assertThat(match.getStartPlayerIndex()).isEqualTo(1);
        assertThat(match.getCurrentPerformIndex()).isEqualTo(1);

        assertThat(match.getPlayers().get(0).getPlan()).isEmpty();
    }

    @Test
    @DisplayName("Start New Round throws exception if max round reached")
    void startNewRoundThrowsExceptionIfMaxReached() {
        match.setRound(es.us.dp1.lx_yy_25_26.my_game.entities.Match.MAX_ROUND);
        assertThrows(IllegalStateException.class, () -> match.startNewRound());
    }

    //-- TESTS FOR TRI-PRIME & UTILS
    @Test
    @DisplayName("Is TriPrime Sector identifies sector with level 3 hex")
    void isTriPrimeSectorIdentifiesCorrectly() {
        BoardSector sector = new BoardSector();
        BoardHex hex = new BoardHex();
        hex.setLevel(3);
        sector.setHexes(List.of(hex));

        assertThat(match.isTriPrimeSector(sector)).isTrue();
    }

    @Test
    @DisplayName("Get TriPrime Controller returns correct owner")
    void getTriPrimeControllerReturnsOwner() {
        match.addPlayer(user1);
        GamePlayer player1 = match.getGameplayer(user1);

        BoardSector sector = new BoardSector();
        BoardHex hex = new BoardHex();
        hex.setLevel(3);
        hex.setOwner(player1);
        hex.setShips(5);
        sector.setHexes(List.of(hex));

        match.setSectors(List.of(sector));

        assertThat(match.getTriPrimeController()).isEqualTo(player1);
    }

    @Test
    @DisplayName("Get TriPrime Controller returns null if no ships present")
    void getTriPrimeControllerReturnsNullIfNoShips() {
        match.addPlayer(user1);
        GamePlayer player1 = match.getGameplayer(user1);

        BoardSector sector = new BoardSector();
        BoardHex hex = new BoardHex();
        hex.setLevel(3);
        hex.setOwner(player1);
        hex.setShips(0);
        sector.setHexes(List.of(hex));

        match.setSectors(List.of(sector));

        assertThat(match.getTriPrimeController()).isNull();
    }

    @Test
    @DisplayName("Check if player in match returns correct boolean")
    void checkIfPlayerInMatchReturnsCorrectly() {
        match.addPlayer(user1);
        assertThat(match.checkIfPlayerInMatch("Player1")).isTrue();
        assertThat(match.checkIfPlayerInMatch("Player2")).isFalse();
    }

    @Test
    @DisplayName("Get Start Player returns correct player based on index")
    void getStartPlayerReturnsCorrectPlayer() {
        fillAndStartMatch();
        match.setStartPlayerIndex(1);
        GamePlayer startPlayer = match.getStartPlayer();
        assertThat(startPlayer.getUser()).isEqualTo(user2);
    }
}
