package es.us.dp1.lx_yy_25_26.my_game.services.strategies;

import es.us.dp1.lx_yy_25_26.my_game.api.dto.ExploreDto;
import es.us.dp1.lx_yy_25_26.my_game.entities.BoardHex;
import es.us.dp1.lx_yy_25_26.my_game.entities.GamePlayer;
import es.us.dp1.lx_yy_25_26.my_game.entities.Match;
import es.us.dp1.lx_yy_25_26.my_game.exceptions.AccessDeniedException;
import es.us.dp1.lx_yy_25_26.my_game.model.game.CommandType;
import es.us.dp1.lx_yy_25_26.my_game.services.BoardService;
import es.us.dp1.lx_yy_25_26.my_game.services.strategies.ExploreStrategy;
import es.us.dp1.lx_yy_25_26.my_game.user.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ExploreTests {

    @Mock
    private BoardService boardService;
    @Mock
    private Match match;

    @InjectMocks
    private ExploreStrategy exploreStrategy;

    private GamePlayer currentPlayer;
    private User currentUser;
    private GamePlayer otherPlayer;
    private User otherUser;

    @BeforeEach
    void setup() {
        currentUser = new User();
        currentUser.setId(1);
        currentUser.setUsername("current");

        currentPlayer = new GamePlayer();
        currentPlayer.setId(100);
        currentPlayer.setUser(currentUser);

        otherUser = new User();
        otherUser.setId(2);
        otherUser.setUsername("other");

        otherPlayer = new GamePlayer();
        otherPlayer.setId(200);
        otherPlayer.setUser(otherUser);
    }

    @Nested
    @DisplayName("Explore validation rules")
    class ValidationTests {

        @Test
        @DisplayName("Fails when user is not the current player")
        void NonCurrentPlayerRejected() {
            when(match.getGameplayer(otherUser)).thenReturn(otherPlayer);
            when(match.getCurrentPlayer()).thenReturn(currentPlayer);

            ExploreDto dto = new ExploreDto(1, 1, new HashMap<>(), new ArrayList<>());

            assertThrows(AccessDeniedException.class,
                () -> exploreStrategy.executeCommand(match, otherUser, dto)
            );
        }

        @Test
        @DisplayName("Fails when EXPLORE is not the active command")
        void InvalidCommandSelectedRejected() {
            when(match.getGameplayer(currentUser)).thenReturn(currentPlayer);
            when(match.getCurrentPlayer()).thenReturn(currentPlayer);
            when(match.isCurrentCommand(CommandType.EXPLORE)).thenReturn(false);

            ExploreDto dto = new ExploreDto(1, 1, new HashMap<>(), new ArrayList<>());

            assertThrows(IllegalArgumentException.class,
                () -> exploreStrategy.executeCommand(match, currentUser, dto)
            );
        }

        @Test
        @DisplayName("Fails when player has no remaining explore moves")
        void MovesExceededRejected() {
            when(match.getGameplayer(currentUser)).thenReturn(currentPlayer);
            when(match.getCurrentPlayer()).thenReturn(currentPlayer);
            when(match.isCurrentCommand(CommandType.EXPLORE)).thenReturn(true);
            when(match.getCommandSize(CommandType.EXPLORE)).thenReturn(2);

            currentPlayer.setMovesCommited(2);

            ExploreDto dto = new ExploreDto(1, 1, new HashMap<>(), new ArrayList<>());

            assertThrows(IllegalStateException.class,
                () -> exploreStrategy.executeCommand(match, currentUser, dto)
            );
        }

        @Test
        @DisplayName("Fails on empty or oversized path structures")
        void InvalidStructureRejected() {
            when(match.getGameplayer(currentUser)).thenReturn(currentPlayer);
            when(match.getCurrentPlayer()).thenReturn(currentPlayer);
            when(match.isCurrentCommand(CommandType.EXPLORE)).thenReturn(true);
            when(match.getCommandSize(CommandType.EXPLORE)).thenReturn(3);

            ExploreDto emptyDto = new ExploreDto(1, 1, new HashMap<>(), new ArrayList<>());
            assertThrows(IllegalArgumentException.class,
                () -> exploreStrategy.executeCommand(match, currentUser, emptyDto)
            );

            ArrayList<Integer> longPath = new ArrayList<>(List.of(1, 2, 3, 4, 5));
            ExploreDto longDto = new ExploreDto(5, 1, new HashMap<>(Map.of(1, 1)), longPath);
            assertThrows(IllegalArgumentException.class,
                () -> exploreStrategy.executeCommand(match, currentUser, longDto)
            );
        }
    }

    @Nested
    @DisplayName("Explore path validation")
    class PathLogicTests {
        private BoardHex startHex;
        private BoardHex endHex;
        private ArrayList<Integer> pathIds;
        private HashMap<Integer, Integer> pathStates;

        @BeforeEach
        void setUp() {
            startHex = mock(BoardHex.class);
            endHex = mock(BoardHex.class);

            when(startHex.getId()).thenReturn(1);
            when(endHex.getId()).thenReturn(2);

            pathIds = new ArrayList<>(List.of(1, 2));
            pathStates = new HashMap<>();

            lenient().when(match.getGameplayer(currentUser)).thenReturn(currentPlayer);
            lenient().when(match.getCurrentPlayer()).thenReturn(currentPlayer);
            lenient().when(match.isCurrentCommand(CommandType.EXPLORE)).thenReturn(true);
            lenient().when(match.getCommandSize(CommandType.EXPLORE)).thenReturn(3);

            lenient().when(startHex.isAdjacent(endHex)).thenReturn(true);
            lenient().when(boardService.getAllHexes(pathIds)).thenReturn(List.of(startHex, endHex));
        }

        @Test
        @DisplayName("Fails when path contains non-adjacent hexes")
        void NonAdjacentPathRejected() {
            when(startHex.isAdjacent(endHex)).thenReturn(false);

            pathStates.put(1, 10);
            pathStates.put(2, 5);
            ExploreDto dto = new ExploreDto(2, 5, pathStates, pathIds);

            assertThrows(IllegalArgumentException.class,
                () -> exploreStrategy.executeCommand(match, currentUser, dto)
            );
        }

        @Test
        @DisplayName("Fails when final hex does not match path end")
        void LastHexMismatchRejected() {
            pathStates.put(1, 10);
            pathStates.put(2, 5);
            ExploreDto dto = new ExploreDto(99, 5, pathStates, pathIds);

            assertThrows(IllegalArgumentException.class,
                () -> exploreStrategy.executeCommand(match, currentUser, dto)
            );
        }

        @Test
        @DisplayName("Fails when hex state is missing from DTO")
        void MissingHexStateRejected() {
            when(startHex.getShips()).thenReturn(10);

            pathStates.put(1, 10);
            ExploreDto dto = new ExploreDto(2, 5, pathStates, pathIds);

            assertThrows(IllegalArgumentException.class,
                () -> exploreStrategy.executeCommand(match, currentUser, dto)
            );
        }

        @Test
        @DisplayName("Fails when negative ships are left on start hex")
        void NegativeShipsStartRejected() {
            pathStates.put(1, -1);
            pathStates.put(2, 5);
            ExploreDto dto = new ExploreDto(2, 5, pathStates, pathIds);

            assertThrows(IllegalStateException.class,
                () -> exploreStrategy.executeCommand(match, currentUser, dto)
            );
        }

        @Test
        @DisplayName("Fails when ships are added to the start hex")
        void AddingShipsToStartRejected() {
            when(startHex.getShips()).thenReturn(5);

            pathStates.put(1, 10);
            pathStates.put(2, 5);
            ExploreDto dto = new ExploreDto(2, 5, pathStates, pathIds);

            assertThrows(IllegalStateException.class,
                () -> exploreStrategy.executeCommand(match, currentUser, dto)
            );
        }

        @Test
        @DisplayName("Fails when attempting to move exhausted ships")
        void MovingExhaustedShipsRejected() {
            when(startHex.getShips()).thenReturn(10);
            when(startHex.getAlreadyMovedShips()).thenReturn(8);

            pathStates.put(1, 5);
            pathStates.put(2, 5);
            ExploreDto dto = new ExploreDto(2, 5, pathStates, pathIds);

            assertThrows(AccessDeniedException.class,
                () -> exploreStrategy.executeCommand(match, currentUser, dto)
            );
        }

        @Test
        @DisplayName("Fails when fleet size does not match DTO declaration")
        void FleetSizeMismatchRejected() {
            when(startHex.getShips()).thenReturn(10);

            pathStates.put(1, 5);
            pathStates.put(2, 5);
            ExploreDto dto = new ExploreDto(2, 99, pathStates, pathIds);

            assertThrows(IllegalStateException.class,
                () -> exploreStrategy.executeCommand(match, currentUser, dto)
            );
        }
    }

    @Nested
    @DisplayName("Explore execution behavior")
    class ExecutionTests {
        private BoardHex startHex;
        private BoardHex endHex;
        private ArrayList<Integer> pathIds;
        private HashMap<Integer, Integer> pathStates;

        @BeforeEach
        void setUp() {
            startHex = mock(BoardHex.class);
            endHex = mock(BoardHex.class);

            when(startHex.getId()).thenReturn(1);
            when(endHex.getId()).thenReturn(2);

            pathIds = new ArrayList<>(List.of(1, 2));
            pathStates = new HashMap<>();

            lenient().when(match.getGameplayer(currentUser)).thenReturn(currentPlayer);
            lenient().when(match.getCurrentPlayer()).thenReturn(currentPlayer);
            lenient().when(match.isCurrentCommand(CommandType.EXPLORE)).thenReturn(true);
            lenient().when(match.getCommandSize(CommandType.EXPLORE)).thenReturn(3);

            lenient().when(startHex.isAdjacent(endHex)).thenReturn(true);
            lenient().when(boardService.getAllHexes(pathIds)).thenReturn(List.of(startHex, endHex));
        }

        @Test
        @DisplayName("Fails when starting hex is not owned by player")
        void StartHexNotOwnedRejected() {
            when(startHex.getShips()).thenReturn(10);
            when(startHex.checkOwnerHex(currentPlayer)).thenReturn(false);

            pathStates.put(1, 5);
            pathStates.put(2, 0);
            ExploreDto dto = new ExploreDto(2, 5, pathStates, pathIds);

            assertThrows(AccessDeniedException.class,
                () -> exploreStrategy.executeCommand(match, currentUser, dto)
            );
        }

        @Test
        @DisplayName("Fails when attempting to enter an occupied hex")
        void EnterOccupiedHexRejected() {
            when(startHex.getShips()).thenReturn(10);
            when(startHex.checkOwnerHex(currentPlayer)).thenReturn(true);
            when(endHex.getShips()).thenReturn(0);
            when(endHex.checkOwnerOrEmptyHex(currentPlayer)).thenReturn(false);

            pathStates.put(1, 5);
            pathStates.put(2, 0);
            ExploreDto dto = new ExploreDto(2, 5, pathStates, pathIds);

            assertThrows(AccessDeniedException.class,
                () -> exploreStrategy.executeCommand(match, currentUser, dto)
            );
        }

        @Test
        @DisplayName("Successful explore move updates ownership and exhaustion")
        void SuccessfulMoveExecution() {
            when(startHex.getShips()).thenReturn(10);
            when(startHex.getAlreadyMovedShips()).thenReturn(0);
            when(startHex.checkOwnerHex(currentPlayer)).thenReturn(true);
            when(endHex.checkOwnerOrEmptyHex(currentPlayer)).thenReturn(true);

            pathStates.put(1, 5);
            pathStates.put(2, 0);

            ExploreDto dto = new ExploreDto(2, 5, pathStates, pathIds);

            boolean result = exploreStrategy.executeCommand(match, currentUser, dto);

            verify(startHex).setShips(5);
            verify(endHex).setShips(5);
            verify(endHex).setAlreadyMovedShips(5);
            verify(endHex).setOwner(currentPlayer);

            assertFalse(result);
            assertEquals(1, currentPlayer.getMovesCommited());
        }

        @Test
        @DisplayName("Returns true when explore moves are exhausted")
        void SuccessfulMoveEndTurn() {
            when(startHex.getShips()).thenReturn(10);
            when(startHex.checkOwnerHex(currentPlayer)).thenReturn(true);
            when(endHex.checkOwnerOrEmptyHex(currentPlayer)).thenReturn(true);

            pathStates.put(1, 5);
            pathStates.put(2, 0);

            ExploreDto dto = new ExploreDto(2, 5, pathStates, pathIds);

            currentPlayer.setMovesCommited(2);

            boolean result = exploreStrategy.executeCommand(match, currentUser, dto);

            assertTrue(result);
        }

        @Test
        @DisplayName("Dropping ships correctly updates exhaustion state")
        void DroppingShipsUpdatesExhaustion() {
            when(startHex.getShips()).thenReturn(10);
            when(startHex.checkOwnerHex(currentPlayer)).thenReturn(true);
            when(endHex.getShips()).thenReturn(2);
            when(endHex.getAlreadyMovedShips()).thenReturn(0);
            when(endHex.checkOwnerOrEmptyHex(currentPlayer)).thenReturn(true);

            pathStates.put(1, 5);
            pathStates.put(2, 2);

            ExploreDto dto = new ExploreDto(2, 5, pathStates, pathIds);

            exploreStrategy.executeCommand(match, currentUser, dto);

            verify(endHex).setShips(7);
            verify(endHex).setAlreadyMovedShips(5);
        }
    }
}
