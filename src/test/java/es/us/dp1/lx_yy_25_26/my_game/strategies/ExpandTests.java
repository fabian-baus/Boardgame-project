package es.us.dp1.lx_yy_25_26.my_game.strategies;

import es.us.dp1.lx_yy_25_26.my_game.api.dto.PlacingDto;
import es.us.dp1.lx_yy_25_26.my_game.entities.BoardHex;
import es.us.dp1.lx_yy_25_26.my_game.entities.GamePlayer;
import es.us.dp1.lx_yy_25_26.my_game.entities.Match;
import es.us.dp1.lx_yy_25_26.my_game.exceptions.AccessDeniedException;
import es.us.dp1.lx_yy_25_26.my_game.model.game.CommandType;
import es.us.dp1.lx_yy_25_26.my_game.services.BoardService;
import es.us.dp1.lx_yy_25_26.my_game.services.strategies.ExpandStrategy;
import es.us.dp1.lx_yy_25_26.my_game.user.User;
import jdk.jfr.Description;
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

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ExpandTests {

    @Mock
    private BoardService boardService;

    @Mock
    private Match match;

    @Mock
    private GamePlayer currentPlayer;

    @Mock
    private GamePlayer otherPlayer;

    @Mock
    private BoardHex hex;

    @InjectMocks
    private ExpandStrategy expandStrategy;

    private User currentUser;
    private User otherUser;
    private PlacingDto placingDto;

    @BeforeEach
    void setup() {
        currentUser = new User();
        currentUser.setId(1);
        currentUser.setUsername("current");

        otherUser = new User();
        otherUser.setId(2);
        otherUser.setUsername("other");

        placingDto = new PlacingDto(List.of(hex));
    }

    @Nested
    @DisplayName("Tests for the validation logic (Pre-Flight)")
    class ValidationTests {

        @Test
        void NonCurrentPlayerRejected() {
            when(match.getGameplayer(otherUser)).thenReturn(otherPlayer);
            when(match.getCurrentPlayer()).thenReturn(currentPlayer);

            assertThrows(
                AccessDeniedException.class,
                () -> expandStrategy.executeCommand(match, otherUser, placingDto)
            );
        }

        @Test
        void InvalidCommandsRejected() {
            when(match.getGameplayer(currentUser)).thenReturn(currentPlayer);
            when(match.getCurrentPlayer()).thenReturn(currentPlayer);
            when(match.isCurrentCommand(CommandType.EXPAND)).thenReturn(false);

            assertThrows(
                IllegalArgumentException.class,
                () -> expandStrategy.executeCommand(match, currentUser, placingDto)
            );
        }

        @Test
        void CommandSizeExceededRejected() {
            when(match.isCurrentCommand(CommandType.EXPAND)).thenReturn(true);
            when(match.getCommandSize(CommandType.EXPAND)).thenReturn(2);
            when(match.getGameplayer(currentUser)).thenReturn(currentPlayer);
            when(match.getCurrentPlayer()).thenReturn(currentPlayer);

            assertThrows(
                IllegalStateException.class,
                () -> expandStrategy.executeCommand(match, currentUser, placingDto)
            );
        }
    }

    @Nested
    @Description("Tests for Placing Logic")
    class PlacingTests {

        @BeforeEach
        void setUp() {
            when(match.isCurrentCommand(CommandType.EXPAND)).thenReturn(true);
            when(match.getGameplayer(currentUser)).thenReturn(currentPlayer);
            when(match.getCurrentPlayer()).thenReturn(currentPlayer);
            when(hex.getId()).thenReturn(1);
        }
        //Zero hex tests not necessary due to command size validation
        @Test
        @DisplayName("Valid Single Hex")
        void ValidExpandPlacement_Single() {
            when(match.getCommandSize(CommandType.EXPAND)).thenReturn(1);
            when(boardService.getHexById(hex.getId())).thenReturn(hex);
            when(hex.checkOwnerHex(currentPlayer)).thenReturn(true);
            when(hex.isSystemHex()).thenReturn(true);

            expandStrategy.executeCommand(match, currentUser, placingDto);

            verify(hex, times(1)).placeShips(currentPlayer, 1);
        }

        @Test
        @DisplayName("Valid multiple hexes for placement")
        void ValidExpandPlacementMultipleHexes() {
            BoardHex hex2 = mock(BoardHex.class);
            when(hex2.getId()).thenReturn(2);
            when(hex2.checkOwnerHex(currentPlayer)).thenReturn(true);
            when(hex2.isSystemHex()).thenReturn(true);
            when(match.getCommandSize(CommandType.EXPAND)).thenReturn(2);
            PlacingDto multiDto = new PlacingDto(List.of(hex, hex2));
            when(boardService.getHexById(1)).thenReturn(hex);
            when(boardService.getHexById(2)).thenReturn(hex2);

            when(hex.checkOwnerHex(currentPlayer)).thenReturn(true);
            when(hex.isSystemHex()).thenReturn(true);

            expandStrategy.executeCommand(match, currentUser, multiDto);

            verify(hex, times(1)).placeShips(currentPlayer, 1);
            verify(hex2, times(1)).placeShips(currentPlayer, 1);
        }

        @Test
        @DisplayName("Rejects Hex not owned by player")
        void LoopValidation_NotOwnedRejected() {
            when(match.getCommandSize(CommandType.EXPAND)).thenReturn(1);
            when(boardService.getHexById(hex.getId())).thenReturn(hex);
            when(hex.checkOwnerHex(currentPlayer)).thenReturn(false);

            assertThrows(AccessDeniedException.class, () ->
                expandStrategy.executeCommand(match, currentUser, placingDto)
            );
            verify(hex, never()).placeShips(any(), anyInt());
        }

        @Test
        @DisplayName("Rejects Non-System Hex")
        void LoopValidationNotSystemHexRejected() {
            when(match.getCommandSize(CommandType.EXPAND)).thenReturn(1);
            when(boardService.getHexById(hex.getId())).thenReturn(hex);
            when(hex.checkOwnerHex(currentPlayer)).thenReturn(true);
            when(hex.isSystemHex()).thenReturn(false);

            assertThrows(AccessDeniedException.class, () ->
                expandStrategy.executeCommand(match, currentUser, placingDto)
            );
            verify(hex, never()).placeShips(any(), anyInt());
        }
    }
}
