package es.us.dp1.lx_yy_25_26.my_game.services;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import es.us.dp1.lx_yy_25_26.my_game.entities.GameInvite;
import es.us.dp1.lx_yy_25_26.my_game.entities.GameInvite.GameInviteStatus;
import es.us.dp1.lx_yy_25_26.my_game.entities.Match;
import es.us.dp1.lx_yy_25_26.my_game.exceptions.ResourceNotFoundException;
import es.us.dp1.lx_yy_25_26.my_game.model.game.GamePhase;
import es.us.dp1.lx_yy_25_26.my_game.repositories.GameInviteRepository;
import es.us.dp1.lx_yy_25_26.my_game.user.User;
import es.us.dp1.lx_yy_25_26.my_game.user.UserService;

@ExtendWith(MockitoExtension.class)
class GameInviteServiceTest {

    @Mock
    private GameInviteRepository gameInviteRepository;

    @Mock
    private UserService userService;

    @Mock
    private FriendService friendService;

    @Mock
    private MatchService matchService;

    @InjectMocks
    private GameInviteService gameInviteService;

    private User sender;
    private User recipient;
    private Match match;
    private GameInvite gameInvite;

    @BeforeEach
    void setup() {
        sender = new User();
        sender.setId(1);
        sender.setUsername("player1");

        recipient = new User();
        recipient.setId(2);
        recipient.setUsername("player2");

        match = new Match();
        match.setId(100);
        match.setName("Test Match");
        match.setPhase(GamePhase.LOBBY);

        gameInvite = new GameInvite();
        gameInvite.setId(1L);
        gameInvite.setSender(sender);
        gameInvite.setRecipient(recipient);
        gameInvite.setMatch(match);
        gameInvite.setStatus(GameInviteStatus.PENDING);
        gameInvite.setCreatedAt(LocalDateTime.now());
    }


    @Test
    @DisplayName("Should send game invite successfully")
    void shouldSendGameInviteSuccessfully() {
        when(userService.findUser("player1")).thenReturn(sender);
        when(userService.findUser("player2")).thenReturn(recipient);
        when(matchService.getMatchAsPlayerById(100, "player1")).thenReturn(match);
        when(friendService.areFriends("player1", "player2")).thenReturn(true);
        when(gameInviteRepository.existsBySenderUsernameAndRecipientUsernameAndMatchIdAndStatus(
            anyString(), anyString(), anyInt(), any())).thenReturn(false);
        when(gameInviteRepository.save(any(GameInvite.class)))
            .thenAnswer(inv -> {
                GameInvite invite = inv.getArgument(0);
                invite.setId(1L);
                return invite;
            });

        GameInvite result = gameInviteService.sendInvite("player1", "player2", 100, "password");

        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getSender()).isEqualTo(sender);
        assertThat(result.getRecipient()).isEqualTo(recipient);
        assertThat(result.getMatch()).isEqualTo(match);
        assertThat(result.getStatus()).isEqualTo(GameInviteStatus.PENDING);

        verify(gameInviteRepository).save(any(GameInvite.class));
    }

    @Test
    @DisplayName("Should throw exception when inviting self")
    void shouldThrowExceptionWhenInvitingSelf() {
        when(userService.findUser("player1")).thenReturn(sender);
        when(userService.findUser("player1")).thenReturn(sender); // same user

        assertThatThrownBy(() -> gameInviteService.sendInvite("player1", "player1", 100, null))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessage("Cannot invite yourself");
    }

    @Test
    @DisplayName("Should throw exception when users are not friends")
    void shouldThrowExceptionWhenUsersAreNotFriends() {
        when(userService.findUser("player1")).thenReturn(sender);
        when(userService.findUser("player2")).thenReturn(recipient);
        when(matchService.getMatchAsPlayerById(100, "player1")).thenReturn(match);
        when(friendService.areFriends("player1", "player2")).thenReturn(false);

        assertThatThrownBy(() -> gameInviteService.sendInvite("player1", "player2", 100, null))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessage("Can only invite friends");
    }

    @Test
    @DisplayName("Should throw exception when match not in LOBBY phase")
    void shouldThrowExceptionWhenMatchNotInLobbyPhase() {
        match.setPhase(GamePhase.PLAN);
        
        when(userService.findUser("player1")).thenReturn(sender);
        when(userService.findUser("player2")).thenReturn(recipient);
        when(matchService.getMatchAsPlayerById(100, "player1")).thenReturn(match);
        when(friendService.areFriends("player1", "player2")).thenReturn(true);

        assertThatThrownBy(() -> gameInviteService.sendInvite("player1", "player2", 100, null))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessage("Match is not in LOBBY phase");
    }

    @Test
    @DisplayName("Should throw exception when invite already sent")
    void shouldThrowExceptionWhenInviteAlreadySent() {
        when(userService.findUser("player1")).thenReturn(sender);
        when(userService.findUser("player2")).thenReturn(recipient);
        when(matchService.getMatchAsPlayerById(100, "player1")).thenReturn(match);
        when(friendService.areFriends("player1", "player2")).thenReturn(true);
        when(gameInviteRepository.existsBySenderUsernameAndRecipientUsernameAndMatchIdAndStatus(
            "player1", "player2", 100, GameInviteStatus.PENDING)).thenReturn(true);

        assertThatThrownBy(() -> gameInviteService.sendInvite("player1", "player2", 100, null))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessage("Invite already sent");
    }


    @Test
    @DisplayName("Should get my invites")
    void shouldGetMyInvites() {
        when(gameInviteRepository.findByRecipientUsernameOrderByCreatedAtDesc("player2"))
            .thenReturn(List.of(gameInvite));

        List<GameInvite> result = gameInviteService.getMyInvites("player2");

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getSender().getUsername()).isEqualTo("player1");
        verify(gameInviteRepository).findByRecipientUsernameOrderByCreatedAtDesc("player2");
    }

    @Test
    @DisplayName("Should return empty list when no invites")
    void shouldReturnEmptyListWhenNoInvites() {
        when(gameInviteRepository.findByRecipientUsernameOrderByCreatedAtDesc("player2"))
            .thenReturn(List.of());

        List<GameInvite> result = gameInviteService.getMyInvites("player2");

        assertThat(result).isEmpty();
    }


    @Test
    @DisplayName("Should accept game invite")
    void shouldAcceptGameInvite() {
        when(gameInviteRepository.findByIdAndRecipientUsername(1L, "player2"))
            .thenReturn(Optional.of(gameInvite));
        when(gameInviteRepository.save(gameInvite))
            .thenReturn(gameInvite);

        GameInvite result = gameInviteService.acceptInvite("player2", 1L);

        assertThat(result.getStatus()).isEqualTo(GameInviteStatus.ACCEPTED);
        assertThat(result.getRespondedAt()).isNotNull();
        
        verify(matchService).joinMatch("player2", 100, gameInvite.getPassword());
        verify(gameInviteRepository).save(gameInvite);
    }

    @Test
    @DisplayName("Should throw exception when accepting non-existent invite")
    void shouldThrowExceptionWhenAcceptingNonExistentInvite() {
        when(gameInviteRepository.findByIdAndRecipientUsername(anyLong(), anyString()))
            .thenReturn(Optional.empty());

        assertThatThrownBy(() -> gameInviteService.acceptInvite("player2", 999L))
            .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    @DisplayName("Should throw exception when accepting non-pending invite")
    void shouldThrowExceptionWhenAcceptingNonPendingInvite() {
        gameInvite.setStatus(GameInviteStatus.ACCEPTED);
        
        when(gameInviteRepository.findByIdAndRecipientUsername(1L, "player2"))
            .thenReturn(Optional.of(gameInvite));

        assertThatThrownBy(() -> gameInviteService.acceptInvite("player2", 1L))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessage("Invite is not pending");
    }


    @Test
    @DisplayName("Should decline game invite")
    void shouldDeclineGameInvite() {
        when(gameInviteRepository.findByIdAndRecipientUsername(1L, "player2"))
            .thenReturn(Optional.of(gameInvite));
        when(gameInviteRepository.save(gameInvite))
            .thenReturn(gameInvite);

        GameInvite result = gameInviteService.declineInvite("player2", 1L);

        assertThat(result.getStatus()).isEqualTo(GameInviteStatus.DECLINED);
        assertThat(result.getRespondedAt()).isNotNull();
        verify(gameInviteRepository).save(gameInvite);
    }

    @Test
    @DisplayName("Should throw exception when declining non-existent invite")
    void shouldThrowExceptionWhenDecliningNonExistentInvite() {
        when(gameInviteRepository.findByIdAndRecipientUsername(anyLong(), anyString()))
            .thenReturn(Optional.empty());

        assertThatThrownBy(() -> gameInviteService.declineInvite("player2", 999L))
            .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    @DisplayName("Should throw exception when declining non-pending invite")
    void shouldThrowExceptionWhenDecliningNonPendingInvite() {
        gameInvite.setStatus(GameInviteStatus.DECLINED);
        
        when(gameInviteRepository.findByIdAndRecipientUsername(1L, "player2"))
            .thenReturn(Optional.of(gameInvite));

        assertThatThrownBy(() -> gameInviteService.declineInvite("player2", 1L))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessage("Invite is not pending");
    }
}
