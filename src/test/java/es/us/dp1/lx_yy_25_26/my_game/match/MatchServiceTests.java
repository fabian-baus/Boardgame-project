package es.us.dp1.lx_yy_25_26.my_game.match;

import es.us.dp1.lx_yy_25_26.my_game.api.dto.PlacingDto;
import es.us.dp1.lx_yy_25_26.my_game.entities.GamePlayer;
import es.us.dp1.lx_yy_25_26.my_game.entities.Match;
import es.us.dp1.lx_yy_25_26.my_game.exceptions.AccessDeniedException;
import es.us.dp1.lx_yy_25_26.my_game.exceptions.ResourceNotFoundException;
import es.us.dp1.lx_yy_25_26.my_game.model.game.CommandType;
import es.us.dp1.lx_yy_25_26.my_game.model.game.GamePhase;
import es.us.dp1.lx_yy_25_26.my_game.repositories.GamePlayerRepository;
import es.us.dp1.lx_yy_25_26.my_game.repositories.MatchRepository;
import es.us.dp1.lx_yy_25_26.my_game.services.*;
import es.us.dp1.lx_yy_25_26.my_game.services.rules.CommandExecution;
import es.us.dp1.lx_yy_25_26.my_game.services.rules.ExpandStrategy;
import es.us.dp1.lx_yy_25_26.my_game.services.rules.ExploreStrategy;
import es.us.dp1.lx_yy_25_26.my_game.services.rules.ExterminateStrategy;
import es.us.dp1.lx_yy_25_26.my_game.user.User;
import es.us.dp1.lx_yy_25_26.my_game.user.UserService;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class MatchServiceTests {
    @Mock
    private MatchRepository matchRepository;

    @Mock
    private FriendService friendService;

    @Mock
    private GamePlayerRepository gamePlayerRepository;

    @Mock
    private UserService userService;

    @Mock
    private BoardService boardService;

    private MatchService matchService;
    private Match match;
    private User user1;
    private User user2;
    private User user3;
    private int matchId;
    @BeforeEach
    void setUp() {
        String password = "password";
        matchId = 1;
        match = new Match();
        match.setId(1);
        match.setPhase(GamePhase.LOBBY);
        match.setPassword(password);

        String username = "player1";
        user1 = new User();
        user1.setId(1);
        user1.setUsername(username);

        String username2 = "player2";
        user2 = new User();
        user2.setId(2);
        user2.setUsername(username2);

        String username3 = "player3";
        user3 = new User();
        user3.setId(3);
        user3.setUsername(username3);
        ExpandStrategy realExpand = new ExpandStrategy(boardService);
        ExploreStrategy realExplore = new ExploreStrategy(boardService);
        ExterminateStrategy realExterminate = new ExterminateStrategy(boardService);

        List<CommandExecution> realStrategies = List.of(realExpand, realExplore, realExterminate);

        // 4. Create MatchService with the real strategies
        matchService = new MatchService(
            matchRepository,
            boardService,
            gamePlayerRepository,
            userService,
            realStrategies,
            friendService
        );
    }

    @Nested
    @DisplayName("Match Retrieval Tests")
    class GetMatchTests {
        @Test
        @DisplayName("Get Match Should return a match if requesting player is in match and match exists")
        void shouldReturnValidMatch() {
            fillAndStartMatchLobby();
            when(matchRepository.findById(matchId)).thenReturn(Optional.of(match));
            Match match1 = matchService.getMatchById(matchId, user1.getUsername());
            assertThat(match).isEqualTo(match1);
        }

        @Test
        @DisplayName("Get Match Should throw exception if match does not exist")
        void getMatchWithInvalidMatchId() {
            fillAndStartMatchLobby();
            when(matchRepository.findById(anyInt())).thenReturn(Optional.empty());
            assertThrows(ResourceNotFoundException.class, () -> matchService.getMatchById((matchId + 1), user1.getUsername()));
        }

        @Test
        @DisplayName("Get Match should throw exception if requesting player is not in match")
        void getMatchWithInvalidPlayer() {
            fillAndStartMatchLobby();
            when(matchRepository.findById(matchId)).thenReturn(Optional.of(match));
            User notInMatch = new User();
            notInMatch.setId(5);
            notInMatch.setUsername("player5");
            assertThrows(AccessDeniedException.class, () -> matchService.getMatchById(matchId, notInMatch.getUsername()));
        }

        @Test
        @DisplayName("Should return all matches from repository")
        void shouldReturnAllMatches() {
            Match match1 = new Match();
            Match match2 = new Match();
            List<Match> expectedMatches = List.of(match1, match2);

            when(matchRepository.findAll()).thenReturn(expectedMatches);

            List<Match> result = matchService.getAllMatches();

            assertThat(result).hasSize(2);
            assertThat(result).isEqualTo(expectedMatches);
            verify(matchRepository).findAll();
        }
        @Test
        @DisplayName("Get match by status returns all matches when called without status")
        void getMatchStatusWithoutStatus(){
            match.setStart(LocalDateTime.now());
            match.setFinish(LocalDateTime.now());
            Match match_waiting = new Match();
            Match match_playing = new Match();
            match_playing.setStart(LocalDateTime.now());
            when(matchRepository.findAll()).thenReturn(List.of(match_playing, match_waiting, match));

            List<Match> matches = matchService.getMatchByStatus("");

            assertThat(matches).hasSize(3);
            verify(matchRepository).findAll();
        }

        @Test
        @DisplayName("Get match by status returns only matches with the correct status")
        void getMatchStatusWithStatus() {
            Match waiting = new Match();
            Match playing = new Match();
            Match finished = new Match();
            finished.setStart(LocalDateTime.now());
            finished.setFinish(LocalDateTime.now());
            playing.setStart(LocalDateTime.now());

            when(matchRepository.findAll())
                .thenReturn(List.of(waiting, playing, finished));

            List<Match> result = matchService.getMatchByStatus("playing");

            assertThat(result.stream().filter(x -> (x.getStart() != null) && (x.getFinish() == null)).toList()).hasSize(1);
            verify(matchRepository).findAll();
        }
    }
    @Nested
    @DisplayName("Tests for creating, joining and leaving a game")
    class MatchAdministrativeTests {
        @Test
        @DisplayName("Should save match and return it")
        void shouldSaveMatch() {
            when(matchRepository.save(any(Match.class))).thenReturn(match);

            Match result = matchService.save(match);

            assertThat(result).isEqualTo(match);
            verify(matchRepository).save(match);
        }

        @Test
        @DisplayName("Should join match succesfully if validation passes")
        void successfullyJoinMatchAfterValidation() {
            when(matchRepository.findById(matchId)).thenReturn(Optional.of(match));
            when(userService.findUser(user1.getUsername())).thenReturn(user1);

            matchService.joinMatch(user1.getUsername(), matchId, match.getPassword());

            assertThat(match.getPlayers()).hasSize(1);
            verify(userService).findUser(user1.getUsername());
            verify(matchRepository).save(match);
        }

        @Test
        @DisplayName("Throws exception when joining match with wrong password")
        void joinMatchWithWrongPassword() {
            when(matchRepository.findById(eq(matchId))).thenReturn(Optional.of(match));
            when(userService.findUser(user1.getUsername())).thenReturn(user1);

            assertThrows(AccessDeniedException.class, () -> matchService.joinMatch(user1.getUsername(), matchId, "wrong password"));

            verify(userService).findUser(user1.getUsername());
            verify(matchRepository).findById(matchId);
        }

        @Test
        @DisplayName("Should throw exception if no match was found")
        void joinMatchthrowsResourceNotFoundException() {
            when(matchRepository.findById(matchId)).thenReturn(Optional.empty());
            assertThrows(ResourceNotFoundException.class, () -> matchService.joinMatch(user1.getUsername(), match.getId(), match.getPassword()));
            verify(matchRepository).findById(matchId);
        }

        @Test
        @DisplayName("Exit Game correctly removes player from match")
        void exitMatchRemovesPlayer() {
            when(matchRepository.findById(matchId)).thenReturn(Optional.of(match));
            when(userService.findUser(user1.getUsername())).thenReturn(user1);
            match.addPlayer(user1);

            matchService.exitGame(matchId, user1.getUsername());

            assertThat(match.getPlayers()).isEmpty();

            verify(userService).findUser(user1.getUsername());
            verify(matchRepository).findById(matchId);
            verify(matchRepository).save(match);
        }

        @Test
        @DisplayName("Remove Player correctly removes Player if requesting player is host")
        void removePlayerRemovesPlayer() {
            match.addPlayer(user1);
            match.addPlayer(user2);
            match.setCreator(user1);
            when(matchRepository.findById(matchId)).thenReturn(Optional.of(match));
            when(userService.findUser(user1.getUsername())).thenReturn(user1);
            when(userService.findUser(user2.getUsername())).thenReturn(user2);

            matchService.removePlayer(user1.getUsername(), matchId, user2);

            assertThat(match.getPlayers()).hasSize(1);
            assertThat(match.getPlayers()).extracting(GamePlayer::getUser).contains(user1);
            assertThat(match.getPlayers()).extracting(GamePlayer::getUser).doesNotContain(user2);

            verify(userService).findUser(user1.getUsername());
            verify(matchRepository, times(2)).findById(matchId);
        }

        @Test
        @DisplayName("Remove player throws exception if requesting player is not the host")
        void illegalRemovePlayerFromMatch() {
            match.addPlayer(user1);
            match.addPlayer(user2);
            match.setCreator(user1);
            when(matchRepository.findById(matchId)).thenReturn(Optional.of(match));
            when(userService.findUser(user2.getUsername())).thenReturn(user2);

            assertThrows(AccessDeniedException.class, () -> matchService.removePlayer(user2.getUsername(), matchId, user1));

            verify(userService).findUser(user2.getUsername());
            verify(matchRepository).findById(matchId);
        }

        @Test
        @DisplayName("Delete Match deletes match when requesting user is host")
        void deleteMatchWhenUserIsHost() {
            match.setCreator(user1);
            matchService.delete(match, user1.getUsername());

            verify(matchRepository).deleteById(matchId);
        }

        @Test
        @DisplayName("Delete Match throws exception when user is not host")
        void deleteMatchWhenUserIsNotHost() {
            User user2 = new User();
            user2.setUsername("notHost");
            match.setCreator(user2);

            assertThrows(AccessDeniedException.class, () -> matchService.delete(match, user1.getUsername()));
        }

        @ParameterizedTest
        @EnumSource(value = GamePhase.class, names = {"PLAN", "INITIAL_PLACING", "EXPLOIT_SUSTAIN", "EXPLOIT_SELECT", "EXPLOIT_SCORE", "FINISHED"})
        @DisplayName("Start Match throws exception with invalid starting conditions")
        void startMatchWithInvalidConditions(GamePhase phase) {
            match.setCreator(user1);
            match.setPhase(phase);
            when(matchRepository.findById(matchId)).thenReturn(Optional.of(match));

            assertThrows(IllegalStateException.class, () -> matchService.startMatch(matchId, user1.getUsername()));
        }

        @Test
        @DisplayName("Start match does not work without 3 players")
        void startMatchWithout3Players() {
            match.setPhase(GamePhase.LOBBY);
            match.setCreator(user1);
            match.addPlayer(user1);
            match.addPlayer(user2);
            when(matchRepository.findById(matchId)).thenReturn(Optional.of(match));

            assertThrows(IllegalStateException.class, () -> matchService.startMatch(matchId, user1.getUsername()));
        }

        @Test
        @DisplayName("Start match correctly starts match")
        void startMatchCorrect() {
            fillAndStartMatchLobby();
            match.setCreator(user1);
            when(matchRepository.findById(matchId)).thenReturn(Optional.of(match));
            when(matchRepository.save(match)).thenReturn(match);

            matchService.startMatch(matchId, user1.getUsername());

            assertThat(match.getStart()).isNotNull();
            assertThat(match.getFinish()).isNull();
            assertThat(match.getPhase()).isEqualTo(GamePhase.INITIAL_PLACING);
            verify(boardService).populateStandardLayout(match);
            verify(matchRepository).findById(matchId);
            verify(matchRepository).save(match);
        }
    }
    @Nested
    @DisplayName("Game Phase Tests")
    class GamePhasesTests {
        @Nested
        @DisplayName("Plan phase tests")
        class PlanPhaseTests {
            @Test
            @DisplayName("Submit plans should throw an exception when gameplayer is not in match")
            void submitPlanWithInvalidPlayer() {
                fillAndStartMatchLobby();
                match.setPhase(GamePhase.PLAN);
                when(matchRepository.findById(matchId)).thenReturn(Optional.of(match));
                when(userService.findUser(anyInt())).thenReturn(user1);
                int invalidPlayerId = 4;
                assertThrows(ResourceNotFoundException.class, () -> matchService.submitPlan(matchId, invalidPlayerId, List.of()));
            }

            @Test
            @DisplayName("Submit plans should throw exception if plans were already submitted")
            void submitPlanWithAlreadySubmitted() {
                fillAndStartMatchLobby();
                match.setPhase(GamePhase.PLAN);
                int playerId = 1;

                when(matchRepository.findById(matchId)).thenReturn(Optional.of(match));
                when(userService.findUser(playerId)).thenReturn(user1);

                match.getPlayers().get(playerId).setPlan(List.of(CommandType.EXTERMINATE, CommandType.EXPLORE, CommandType.EXPAND));

                assertThrows(IllegalArgumentException.class, () -> matchService.submitPlan(matchId, playerId, List.of()));
            }

            @Test
            @DisplayName("Submit plans should throw an exception if it is not in PLAN phase")
            void submitPlanWithNotInPLANPhase() {
                fillAndStartMatchLobby();
                lenient().when(matchRepository.findById(matchId)).thenReturn(Optional.of(match));
                when(userService.findUser(anyInt())).thenReturn(user1);
                assertThrows(IllegalStateException.class, () -> matchService.submitPlan(matchId, 1, List.of()));
            }

            @Test
            @DisplayName("Submit plans should throw an exception if a command is committed twice or more commands are commited")
            void submitPlanWithInvalidCommands() {
                fillAndStartMatchLobby();
                match.setPhase(GamePhase.PLAN);
                when(matchRepository.findById(matchId)).thenReturn(Optional.of(match));
                int playerId = 1;
                when(userService.findUser(playerId)).thenReturn(user1);
                List<CommandType> invalidCommands = List.of(CommandType.EXTERMINATE, CommandType.EXPLORE, CommandType.EXPLORE);
                assertThrows(IllegalArgumentException.class, () -> matchService.submitPlan(matchId, playerId, invalidCommands));

                List<CommandType> tooFewCommands = List.of(CommandType.EXTERMINATE, CommandType.EXPLORE);
                assertThrows(IllegalArgumentException.class, () -> matchService.submitPlan(matchId, playerId, tooFewCommands));

                List<CommandType> tooManyCommands = List.of(CommandType.EXTERMINATE, CommandType.EXPLORE, CommandType.EXPAND, CommandType.EXPLORE);
                assertThrows(IllegalArgumentException.class, () -> matchService.submitPlan(matchId, playerId, tooManyCommands));
            }

            @Test
            @DisplayName("Submit Plans correctly set plans with valid commands")
            void submitPlanWithValidCommands() {
                fillAndStartMatchLobby();
                match.setPhase(GamePhase.PLAN);
                Match spyMatch = spy(match);
                int playerId = 1;
                GamePlayer player = spyMatch.getPlayers().stream().filter(x -> x.getId().equals(playerId)).findFirst().get();
                when(matchRepository.findById(matchId)).thenReturn(Optional.of(spyMatch));
                when(gamePlayerRepository.save(player)).thenReturn(player);
                when(userService.findUser(playerId)).thenReturn(user1);
                List<CommandType> validCommands = List.of(CommandType.EXTERMINATE, CommandType.EXPLORE, CommandType.EXPAND);

                matchService.submitPlan(matchId, playerId, validCommands);

                assertThat(player.getPlan()).isEqualTo(validCommands);
                verify(gamePlayerRepository, times(1)).save(player);
                verify(spyMatch, never()).updatePlayerOrder();
            }

            @Test
            @DisplayName("Submit plan should invoke update Player order methods when all plans are submitted")
            void submitPlanwithAllPlansSubmitted() {
                fillAndStartMatchLobby();
                match.setPhase(GamePhase.PLAN);
                List<CommandType> validCommands = List.of(CommandType.EXTERMINATE, CommandType.EXPLORE, CommandType.EXPAND);
                match.getPlayers().get(1).setPlan(validCommands);
                match.getPlayers().get(2).setPlan(validCommands);
                Match spyMatch = spy(match);
                int playerId = 1;
                GamePlayer player = spyMatch.getPlayers().get(0);
                when(matchRepository.findById(matchId)).thenReturn(Optional.of(spyMatch));
                when(gamePlayerRepository.save(player)).thenReturn(player);
                when(userService.findUser(playerId)).thenReturn(user1);

                matchService.submitPlan(matchId, playerId, validCommands);

                assertThat(player.getPlan()).isEqualTo(validCommands);
                verify(gamePlayerRepository, times(1)).save(player);
                verify(spyMatch, times(1)).updatePlayerOrder();
                verify(spyMatch).updatePhase();
            }
        }

        @Nested
        @DisplayName("Initial Placement Phase")
        class InitialPlacementTests {
            @Test
            @DisplayName("Submit initial placement should throw exception when caller is not current player")
            void submitInitialPlacementWithInvalidPlayer() {
                fillAndStartMatchLobby();
                match.setPhase(GamePhase.INITIAL_PLACING);
                when(matchRepository.findById(matchId)).thenReturn(Optional.of(match));
                when(userService.findUser(user2.getUsername())).thenReturn(user2); //current user is user 1
                PlacingDto emptyPlacing = new PlacingDto(new ArrayList<>());
                assertThrows(AccessDeniedException.class, () -> matchService.submitInitialPlacement(matchId, emptyPlacing, user2.getUsername()));
                verify(boardService, never()).placeInitalShips(any(), any(), any());

            }

            @Test
            @DisplayName("Submit initial Placement should work when caller is current player and call boardService")
            void submitInitialPlacementWithValidPlayer(){
                fillAndStartMatchLobby();
                Match spyMatch = spy(match);
                spyMatch.setPhase(GamePhase.INITIAL_PLACING);
                when(matchRepository.findById(matchId)).thenReturn(Optional.of(spyMatch));
                when(userService.findUser(user1.getUsername())).thenReturn(user1); //current user is user 1
                PlacingDto emptyPlacing = new PlacingDto(new ArrayList<>());
                matchService.submitInitialPlacement(matchId, emptyPlacing, user1.getUsername());
                verify(boardService).placeInitalShips(spyMatch, emptyPlacing, user1);
                verify(spyMatch, times(1)).incrementInitialPerformIndex();
            }
        }

        @Nested
        @DisplayName("Game Phase Expand Tests")
        class GamePhaseExpandTests {

        }
    }
    private void fillAndStartMatchLobby(){
        match.addPlayer(user1);
        match.addPlayer(user2);
        match.addPlayer(user3);
        match.setCurrentPerformIndex(0);
        match.getPlayers().get(0).setId(1);
        match.getPlayers().get(1).setId(2);
        match.getPlayers().get(2).setId(3);
        match.setCreator(user1);
        match.setPhase(GamePhase.LOBBY);
    }
}
