package es.us.dp1.lx_yy_25_26.my_game.services.strategies;

import es.us.dp1.lx_yy_25_26.my_game.api.dto.ExterminateDto;
import es.us.dp1.lx_yy_25_26.my_game.api.dto.InvasionDto;
import es.us.dp1.lx_yy_25_26.my_game.entities.BoardHex;
import es.us.dp1.lx_yy_25_26.my_game.entities.BoardSector;
import es.us.dp1.lx_yy_25_26.my_game.entities.GamePlayer;
import es.us.dp1.lx_yy_25_26.my_game.entities.Match;
import es.us.dp1.lx_yy_25_26.my_game.exceptions.AccessDeniedException;
import es.us.dp1.lx_yy_25_26.my_game.model.game.CommandType;
import es.us.dp1.lx_yy_25_26.my_game.services.BoardService;
import es.us.dp1.lx_yy_25_26.my_game.services.strategies.ExterminateStrategy;
import es.us.dp1.lx_yy_25_26.my_game.user.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ExterminateTests {

    @Mock
    private BoardService boardService;
    @Mock
    private Match match;

    @InjectMocks
    private ExterminateStrategy exterminateStrategy;

    private GamePlayer currentPlayer;
    private User currentUser;
    private GamePlayer otherPlayer;
    private User otherUser;

    // Helper objects for hex validation
    private BoardSector validSector;

    @BeforeEach
    void setup() {
        currentUser = new User();
        currentUser.setId(1);
        currentUser.setUsername("Attacker");

        currentPlayer = new GamePlayer();
        currentPlayer.setId(100);
        currentPlayer.setUser(currentUser);

        otherUser = new User();
        otherUser.setId(2);
        otherUser.setUsername("Defender");

        otherPlayer = new GamePlayer();
        otherPlayer.setId(200);
        otherPlayer.setUser(otherUser);

        validSector = mock(BoardSector.class);
        lenient().when(validSector.getMatch()).thenReturn(match);
        lenient().when(match.getId()).thenReturn(999);
    }

    @Test
    @DisplayName("Get Command Type returns EXTERMINATE")
    void checkCommandType() {
        assertEquals(CommandType.EXTERMINATE, exterminateStrategy.getCommandType());
    }

    @Nested
    @DisplayName("Pre-Flight Validation Tests")
    class ValidationTests {

        @Test
        @DisplayName("Rejects if player is null (not in match)")
        void PlayerNullRejected() {
            when(match.getGameplayer(currentUser)).thenReturn(null);
            ExterminateDto dto = new ExterminateDto(List.of());

            assertThrows(IllegalStateException.class,
                () -> exterminateStrategy.executeCommand(match, currentUser, dto));
        }

        @Test
        @DisplayName("Rejects if not current player")
        void NotCurrentPlayerRejected() {
            when(match.getGameplayer(currentUser)).thenReturn(currentPlayer);
            when(match.getCurrentPlayer()).thenReturn(otherPlayer);

            ExterminateDto dto = new ExterminateDto(List.of());

            assertThrows(AccessDeniedException.class,
                () -> exterminateStrategy.executeCommand(match, currentUser, dto));
        }

        @Test
        @DisplayName("Rejects if EXTERMINATE card not active")
        void WrongCommandRejected() {
            when(match.getGameplayer(currentUser)).thenReturn(currentPlayer);
            when(match.getCurrentPlayer()).thenReturn(currentPlayer);
            when(match.isCurrentCommand(CommandType.EXTERMINATE)).thenReturn(false);

            ExterminateDto dto = new ExterminateDto(List.of());

            assertThrows(AccessDeniedException.class,
                () -> exterminateStrategy.executeCommand(match, currentUser, dto));
        }

        @Test
        @DisplayName("Rejects Null or Empty Invasions")
        void EmptyInvasionsRejected() {
            when(match.getGameplayer(currentUser)).thenReturn(currentPlayer);
            when(match.getCurrentPlayer()).thenReturn(currentPlayer);
            when(match.isCurrentCommand(CommandType.EXTERMINATE)).thenReturn(true);
            when(match.getCommandSize(CommandType.EXTERMINATE)).thenReturn(2);

            ExterminateDto nullList = new ExterminateDto(null);
            assertThrows(IllegalArgumentException.class,
                () -> exterminateStrategy.executeCommand(match, currentUser, nullList));

            ExterminateDto emptyList = new ExterminateDto(List.of());
            assertThrows(IllegalArgumentException.class,
                () -> exterminateStrategy.executeCommand(match, currentUser, emptyList));
        }

        @Test
        @DisplayName("Rejects if invasion count exceeds command size")
        void TooManyInvasionsRejected() {
            when(match.getGameplayer(currentUser)).thenReturn(currentPlayer);
            when(match.getCurrentPlayer()).thenReturn(currentPlayer);
            when(match.isCurrentCommand(CommandType.EXTERMINATE)).thenReturn(true);
            when(match.getCommandSize(CommandType.EXTERMINATE)).thenReturn(1);

            // 2 Invasions vs Limit 1
            ExterminateDto dto = new ExterminateDto(List.of(
                new InvasionDto(1, Map.of()),
                new InvasionDto(2, Map.of())
            ));

            assertThrows(IllegalStateException.class,
                () -> exterminateStrategy.executeCommand(match, currentUser, dto));
        }
    }

    @Nested
    @DisplayName("Invasion Target Validation")
    class TargetValidationTests {
        private InvasionDto invasionDto;

        @BeforeEach
        void setUpTarget() {
            lenient().when(match.getGameplayer(currentUser)).thenReturn(currentPlayer);
            lenient().when(match.getCurrentPlayer()).thenReturn(currentPlayer);
            lenient().when(match.isCurrentCommand(CommandType.EXTERMINATE)).thenReturn(true);
            lenient().when(match.getCommandSize(CommandType.EXTERMINATE)).thenReturn(5);

            // Basic invasion setup
            invasionDto = new InvasionDto(10, Map.of(1, 1));
        }

        @Test
        @DisplayName("Rejects if target hex not found")
        void TargetNotFound() {
            when(boardService.getHexById(10)).thenReturn(null);
            ExterminateDto dto = new ExterminateDto(List.of(invasionDto));

            assertThrows(IllegalArgumentException.class,
                () -> exterminateStrategy.executeCommand(match, currentUser, dto));
        }

        @Test
        @DisplayName("Rejects if target hex is in a different match")
        void TargetWrongMatch() {
            BoardHex target = mock(BoardHex.class);
            BoardSector otherSector = mock(BoardSector.class);
            Match otherMatch = mock(Match.class);

            when(boardService.getHexById(10)).thenReturn(target);
            when(target.getSector()).thenReturn(otherSector);
            when(otherSector.getMatch()).thenReturn(otherMatch);
            when(otherMatch.getId()).thenReturn(12345); // Differs from match id 999

            ExterminateDto dto = new ExterminateDto(List.of(invasionDto));

            assertThrows(AccessDeniedException.class,
                () -> exterminateStrategy.executeCommand(match, currentUser, dto));
        }

        @Test
        @DisplayName("Rejects if target is not a system (level <= 0)")
        void TargetNotSystem() {
            BoardHex target = mock(BoardHex.class);
            when(boardService.getHexById(10)).thenReturn(target);
            when(target.getSector()).thenReturn(validSector);
            when(target.getLevel()).thenReturn(0); // Not a system

            ExterminateDto dto = new ExterminateDto(List.of(invasionDto));

            assertThrows(IllegalArgumentException.class,
                () -> exterminateStrategy.executeCommand(match, currentUser, dto));
        }

        @Test
        @DisplayName("Rejects self-invasion")
        void TargetOwnedBySelf() {
            BoardHex target = mock(BoardHex.class);
            when(boardService.getHexById(10)).thenReturn(target);
            when(target.getSector()).thenReturn(validSector);
            when(target.getLevel()).thenReturn(1);
            when(target.getOwner()).thenReturn(currentPlayer); // Self

            ExterminateDto dto = new ExterminateDto(List.of(invasionDto));

            assertThrows(AccessDeniedException.class,
                () -> exterminateStrategy.executeCommand(match, currentUser, dto));
        }
    }

    @Nested
    @DisplayName("Invasion Source Validation")
    class SourceValidationTests {
        private BoardHex targetHex;

        @BeforeEach
        void setUpSource() {
            lenient().when(match.getGameplayer(currentUser)).thenReturn(currentPlayer);
            lenient().when(match.getCurrentPlayer()).thenReturn(currentPlayer);
            lenient().when(match.isCurrentCommand(CommandType.EXTERMINATE)).thenReturn(true);
            lenient().when(match.getCommandSize(CommandType.EXTERMINATE)).thenReturn(5);

            targetHex = mock(BoardHex.class);
            when(boardService.getHexById(10)).thenReturn(targetHex);
            lenient().when(targetHex.getSector()).thenReturn(validSector);
            lenient().when(targetHex.getLevel()).thenReturn(1);
            lenient().when(targetHex.getOwner()).thenReturn(otherPlayer); // Valid target
        }

        @Test
        @DisplayName("Rejects if source map is empty")
        void NoAttackingShips() {
            InvasionDto dto = new InvasionDto(10, Map.of());
            ExterminateDto extDto = new ExterminateDto(List.of(dto));

            assertThrows(IllegalArgumentException.class,
                () -> exterminateStrategy.executeCommand(match, currentUser, extDto));
        }

        @Test
        @DisplayName("Skips sources with 0 ships sent, but rejects if total is 0")
        void TotalAttackZeroIgnoresLogic() {
            // Source is valid but sending 0 ships
            InvasionDto dto = new InvasionDto(10, Map.of(1, 0));
            ExterminateDto extDto = new ExterminateDto(List.of(dto));

            boolean result = exterminateStrategy.executeCommand(match, currentUser, extDto);
            assertFalse(result);

            verify(targetHex, never()).setOwner(any());
        }

        @Test
        @DisplayName("Rejects if source hex not found")
        void SourceNotFound() {
            InvasionDto dto = new InvasionDto(10, Map.of(99, 1));
            ExterminateDto extDto = new ExterminateDto(List.of(dto));

            when(boardService.getHexById(99)).thenReturn(null);

            assertThrows(IllegalArgumentException.class,
                () -> exterminateStrategy.executeCommand(match, currentUser, extDto));
        }

        @Test
        @DisplayName("Rejects if source hex not in match")
        void SourceWrongMatch() {
            InvasionDto dto = new InvasionDto(10, Map.of(1, 1));
            ExterminateDto extDto = new ExterminateDto(List.of(dto));

            BoardHex source = mock(BoardHex.class);
            BoardSector otherSector = mock(BoardSector.class);
            when(boardService.getHexById(1)).thenReturn(source);
            when(source.getSector()).thenReturn(otherSector);
            when(otherSector.getMatch()).thenReturn(null); // No match linkage

            assertThrows(AccessDeniedException.class,
                () -> exterminateStrategy.executeCommand(match, currentUser, extDto));
        }

        @Test
        @DisplayName("Rejects if source not owned by attacker")
        void SourceNotOwned() {
            InvasionDto dto = new InvasionDto(10, Map.of(1, 1));
            ExterminateDto extDto = new ExterminateDto(List.of(dto));

            BoardHex source = mock(BoardHex.class);
            when(boardService.getHexById(1)).thenReturn(source);
            when(source.getSector()).thenReturn(validSector);
            when(source.getOwner()).thenReturn(otherPlayer); // Enemy hex

            assertThrows(AccessDeniedException.class,
                () -> exterminateStrategy.executeCommand(match, currentUser, extDto));
        }

        @Test
        @DisplayName("Rejects if not enough ships on source")
        void NotEnoughShips() {
            InvasionDto dto = new InvasionDto(10, Map.of(1, 10)); // Sending 10
            ExterminateDto extDto = new ExterminateDto(List.of(dto));

            BoardHex source = mock(BoardHex.class);
            when(boardService.getHexById(1)).thenReturn(source);
            when(source.getSector()).thenReturn(validSector);
            when(source.getOwner()).thenReturn(currentPlayer);
            when(source.getShips()).thenReturn(5); // Only 5 available

            assertThrows(IllegalArgumentException.class,
                () -> exterminateStrategy.executeCommand(match, currentUser, extDto));
        }
    }

    @Nested
    @DisplayName("Combat Resolution Tests")
    class CombatResolutionTests {
        private BoardHex targetHex;
        private BoardHex sourceHex;

        @BeforeEach
        void setUpCombat() {
            lenient().when(match.getGameplayer(currentUser)).thenReturn(currentPlayer);
            lenient().when(match.getCurrentPlayer()).thenReturn(currentPlayer);
            lenient().when(match.isCurrentCommand(CommandType.EXTERMINATE)).thenReturn(true);
            lenient().when(match.getCommandSize(CommandType.EXTERMINATE)).thenReturn(5);

            // Target Setup
            targetHex = mock(BoardHex.class);
            when(boardService.getHexById(10)).thenReturn(targetHex);
            lenient().when(targetHex.getSector()).thenReturn(validSector);
            lenient().when(targetHex.getLevel()).thenReturn(1);

            // Source Setup
            sourceHex = mock(BoardHex.class);
            when(boardService.getHexById(1)).thenReturn(sourceHex);
            lenient().when(sourceHex.getSector()).thenReturn(validSector);
            lenient().when(sourceHex.getOwner()).thenReturn(currentPlayer);
            lenient().when(sourceHex.getShips()).thenReturn(10);
        }

        @Test
        @DisplayName("Invade Empty System: Immediate Win")
        void InvadeEmptyWin() {
            when(targetHex.getOwner()).thenReturn(null);
            when(targetHex.getShips()).thenReturn(0);

            InvasionDto dto = new InvasionDto(10, Map.of(1, 5));
            ExterminateDto extDto = new ExterminateDto(List.of(dto));

            exterminateStrategy.executeCommand(match, currentUser, extDto);

            verify(sourceHex).setShips(5);

            verify(targetHex).setOwner(currentPlayer);
            verify(targetHex).setShips(5);
        }

        @Test
        @DisplayName("Invade Occupied: Attacker Wins (5 vs 3)")
        void InvadeAttackerWins() {
            when(targetHex.getOwner()).thenReturn(otherPlayer);
            when(targetHex.getShips()).thenReturn(3);

            InvasionDto dto = new InvasionDto(10, Map.of(1, 5));
            ExterminateDto extDto = new ExterminateDto(List.of(dto));

            exterminateStrategy.executeCommand(match, currentUser, extDto);

            verify(sourceHex).setShips(5);

            verify(targetHex).setOwner(currentPlayer);
            verify(targetHex).setShips(2);
        }

        @Test
        @DisplayName("Invade Occupied: Defender Wins (5 vs 8)")
        void InvadeDefenderWins() {

            when(targetHex.getOwner()).thenReturn(otherPlayer);
            when(targetHex.getShips()).thenReturn(8);

            InvasionDto dto = new InvasionDto(10, Map.of(1, 5));
            ExterminateDto extDto = new ExterminateDto(List.of(dto));

            exterminateStrategy.executeCommand(match, currentUser, extDto);

            verify(targetHex).setOwner(otherPlayer);
            verify(targetHex).setShips(3);
        }

        @Test
        @DisplayName("Invade Occupied: Mutual Destruction (5 vs 5)")
        void InvadeMutualDestruction() {
            when(targetHex.getOwner()).thenReturn(otherPlayer);
            when(targetHex.getShips()).thenReturn(5);

            InvasionDto dto = new InvasionDto(10, Map.of(1, 5));
            ExterminateDto extDto = new ExterminateDto(List.of(dto));

            exterminateStrategy.executeCommand(match, currentUser, extDto);

            verify(targetHex).setOwner(null);
            verify(targetHex).setShips(0);
        }

        @Test
        @DisplayName("Multiple Source Hexes Summing Up")
        void MultipleSourcesAttack() {
            BoardHex source2 = mock(BoardHex.class);
            when(boardService.getHexById(2)).thenReturn(source2);
            when(source2.getSector()).thenReturn(validSector);
            when(source2.getOwner()).thenReturn(currentPlayer);
            when(source2.getShips()).thenReturn(10);

            when(targetHex.getOwner()).thenReturn(otherPlayer);
            when(targetHex.getShips()).thenReturn(8);

            InvasionDto dto = new InvasionDto(10, Map.of(1, 5, 2, 4));
            ExterminateDto extDto = new ExterminateDto(List.of(dto));

            exterminateStrategy.executeCommand(match, currentUser, extDto);

            verify(sourceHex).setShips(5);
            verify(source2).setShips(6);

            verify(targetHex).setOwner(currentPlayer);
            verify(targetHex).setShips(1);
        }
    }

    @Nested
    @DisplayName("Turn Execution Logic")
    class TurnLogicTests {
        @Test
        @DisplayName("Increments moves if limit not reached")
        void IncrementMoves() {
            when(match.getGameplayer(currentUser)).thenReturn(currentPlayer);
            when(match.getCurrentPlayer()).thenReturn(currentPlayer);
            when(match.isCurrentCommand(CommandType.EXTERMINATE)).thenReturn(true);
            when(match.getCommandSize(CommandType.EXTERMINATE)).thenReturn(3);

            currentPlayer.setMovesCommited(0);

            BoardHex target = mock(BoardHex.class);
            BoardHex source = mock(BoardHex.class);
            when(boardService.getHexById(10)).thenReturn(target);
            when(target.getSector()).thenReturn(validSector);
            when(target.getLevel()).thenReturn(1);

            when(boardService.getHexById(1)).thenReturn(source);
            when(source.getSector()).thenReturn(validSector);
            when(source.getOwner()).thenReturn(currentPlayer);
            when(source.getShips()).thenReturn(10);

            InvasionDto dto = new InvasionDto(10, Map.of(1, 1));
            ExterminateDto extDto = new ExterminateDto(List.of(dto));

            boolean endTurn = exterminateStrategy.executeCommand(match, currentUser, extDto);

            assertFalse(endTurn);
            assertEquals(1, currentPlayer.getMovesCommited());
        }

        @Test
        @DisplayName("Returns True (End Turn) if limit reached")
        void EndTurn() {
            when(match.getGameplayer(currentUser)).thenReturn(currentPlayer);
            when(match.getCurrentPlayer()).thenReturn(currentPlayer);
            when(match.isCurrentCommand(CommandType.EXTERMINATE)).thenReturn(true);
            when(match.getCommandSize(CommandType.EXTERMINATE)).thenReturn(3);

            currentPlayer.setMovesCommited(2);

            BoardHex target = mock(BoardHex.class);
            BoardHex source = mock(BoardHex.class);
            when(boardService.getHexById(10)).thenReturn(target);
            when(target.getSector()).thenReturn(validSector);
            when(target.getLevel()).thenReturn(1);

            when(boardService.getHexById(1)).thenReturn(source);
            when(source.getSector()).thenReturn(validSector);
            when(source.getOwner()).thenReturn(currentPlayer);
            when(source.getShips()).thenReturn(10);

            InvasionDto dto = new InvasionDto(10, Map.of(1, 1));
            ExterminateDto extDto = new ExterminateDto(List.of(dto));

            boolean endTurn = exterminateStrategy.executeCommand(match, currentUser, extDto);

            assertTrue(endTurn);
        }
    }
}
