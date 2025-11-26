package es.us.dp1.lx_yy_25_26.my_game.match;

import es.us.dp1.lx_yy_25_26.my_game.entities.GamePlayer;
import es.us.dp1.lx_yy_25_26.my_game.entities.Match;
import es.us.dp1.lx_yy_25_26.my_game.exceptions.AccessDeniedException;
import es.us.dp1.lx_yy_25_26.my_game.exceptions.ResourceNotFoundException;
import es.us.dp1.lx_yy_25_26.my_game.model.game.GamePhase;
import es.us.dp1.lx_yy_25_26.my_game.repositories.MatchRepository;
import es.us.dp1.lx_yy_25_26.my_game.services.MatchService;
import es.us.dp1.lx_yy_25_26.my_game.user.User;
import es.us.dp1.lx_yy_25_26.my_game.user.UserService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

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
    private UserService userService;

    @InjectMocks
    private MatchService matchService;
    private Match match;
    private User user;
    private User user2;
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
        user = new User();
        user.setId(1);
        user.setUsername(username);

        String username2 = "player2";
        user2 = new User();
        user2.setId(2);
        user2.setUsername(username2);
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
    @DisplayName("Should save match and return it")
    void shouldSaveMatch() {
        when(matchRepository.save(any(Match.class))).thenReturn(match);

        Match result = matchService.save(match);

        assertThat(result).isEqualTo(match);
        verify(matchRepository).save(match);
    }

    @Test
    @DisplayName("Should join match succesfully if validation passes")
    void successfullyJoinMatchAfterValidation () {
        when(matchRepository.findById(matchId)).thenReturn(Optional.of(match));
        when(userService.findUser(user.getUsername())).thenReturn(user);

        matchService.joinMatch(user.getUsername(), match.getId(), match.getPassword());

        assertThat(match.getPlayers()).hasSize(1);
        verify(userService).findUser(user.getUsername());
        verify(matchRepository).save(match);
    }

    @Test
    @DisplayName("Throws exception when joining match with wrong password")
    void joinMatchWithWrongPassword() {
        when(matchRepository.findById(matchId)).thenReturn(Optional.of(match));
        when(userService.findUser(user.getUsername())).thenReturn(user);

        assertThrows(AccessDeniedException.class, () -> matchService.joinMatch(user.getUsername(), matchId, "wrong password"));

        verify(userService).findUser(user.getUsername());
        verify(matchRepository).findById(matchId);
    }

    @Test
    @DisplayName("Should throw exception if no match was found")
    void joinMatchthrowsResourceNotFoundException () {
        when(matchRepository.findById(matchId)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> matchService.joinMatch(user.getUsername(), match.getId(), match.getPassword()));
        verify(matchRepository).findById(matchId);
    }

    @Test
    @DisplayName("Exit Game correctly removes player from match")
    void removeMatchRemovesPlayer () {
        when( matchRepository.findById(matchId)).thenReturn(Optional.of(match));
        when(userService.findUser(user.getUsername())).thenReturn(user);
        match.addPlayer(user);

        matchService.exitGame(matchId, user.getUsername());

        assertThat(match.getPlayers()).isEmpty();

        verify(userService).findUser(user.getUsername());
        verify(matchRepository).findById(matchId);
        verify(matchRepository).save(match);
    }

    @Test
    @DisplayName("Remove Player correctly removes Player if requesting player is host")
    void removePlayerRemovesPlayer () {
        match.addPlayer(user);
        match.addPlayer(user2);
        match.setCreator(user);
        when(matchRepository.findById(matchId)).thenReturn(Optional.of(match));
        when(userService.findUser(user.getUsername())).thenReturn(user);
        when(userService.findUser(user2.getUsername())).thenReturn(user2);

        matchService.removePlayer(user.getUsername(), matchId, user2);

        assertThat(match.getPlayers()).hasSize(1);
        assertThat(match.getPlayers()).extracting(GamePlayer::getUser).contains(user);
        assertThat(match.getPlayers()).extracting(GamePlayer::getUser).doesNotContain(user2);

        verify(userService).findUser(user.getUsername());
        verify(matchRepository, times(2)).findById(matchId);
    }

    @Test
    @DisplayName("Remove player throws exception if requesting player is not the host")
    void illegalRemovePlayerFromMatch () {
        match.addPlayer(user);
        match.addPlayer(user2);
        match.setCreator(user);
        when(matchRepository.findById(matchId)).thenReturn(Optional.of(match));
        when(userService.findUser(user2.getUsername())).thenReturn(user2);

        assertThrows(AccessDeniedException.class, () -> matchService.removePlayer(user2.getUsername(), matchId, user));

        verify(userService).findUser(user2.getUsername());
        verify(matchRepository).findById(matchId);
    }
}
