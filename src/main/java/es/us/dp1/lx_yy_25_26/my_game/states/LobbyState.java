package es.us.dp1.lx_yy_25_26.my_game.states;

import es.us.dp1.lx_yy_25_26.my_game.entities.Match;
import es.us.dp1.lx_yy_25_26.my_game.exceptions.AccessDeniedException;
import es.us.dp1.lx_yy_25_26.my_game.model.game.GamePhase;
import es.us.dp1.lx_yy_25_26.my_game.services.BoardService;
import es.us.dp1.lx_yy_25_26.my_game.user.User;
import org.jpatterns.gof.StatePattern;

import java.time.LocalDateTime;

import static es.us.dp1.lx_yy_25_26.my_game.entities.Match.MAX_PLAYERS;

@StatePattern.ConcreteState
public class LobbyState extends MatchState {
    @Override
    public GamePhase getPhase(){
        return GamePhase.LOBBY;
    }

    @Override
    public void join(Match match, User user, String password) {
        if (!match.isPasswordCorrect(password)) {
            throw new AccessDeniedException("Wrong Password");
        }
        match.addPlayer(user);
    }
    @Override
    public void leave(Match match, User user) {
        match.removePlayer(user);
    }

    @Override
    public void removePlayer(Match match, User toBeRemoved, User removingUser) {
        if (match.isHost(removingUser)) {
            leave(match, toBeRemoved);
        } else {
            throw new AccessDeniedException("You are not the host of this match");
        }
    }

    @Override
    public Match startMatch(Match match, String username, BoardService boardService) {
        if (match.getPlayers().size() != MAX_PLAYERS) {
            throw new IllegalStateException("Need exactly 3 players to start");
        }
        if (!match.getCreator().getUsername().equals(username)) {
            throw new AccessDeniedException("You are not the host of this match");
        }
        boardService.populateStandardLayout(match);
        match.setPhase(GamePhase.INITIAL_PLACING);
        match.setRound(1);
        match.setStart(LocalDateTime.now());
        return match;
    }
}
