package es.us.dp1.lx_yy_25_26.my_game.states;

import es.us.dp1.lx_yy_25_26.my_game.api.dto.PlacingDto;
import es.us.dp1.lx_yy_25_26.my_game.entities.Match;
import es.us.dp1.lx_yy_25_26.my_game.exceptions.AccessDeniedException;
import es.us.dp1.lx_yy_25_26.my_game.model.game.GamePhase;
import es.us.dp1.lx_yy_25_26.my_game.services.BoardService;
import es.us.dp1.lx_yy_25_26.my_game.user.User;
import org.jpatterns.gof.StatePattern;

@StatePattern.ConcreteState
public class InitialPlacingState extends  MatchState {
    @Override
    public GamePhase getPhase() {
        return GamePhase.INITIAL_PLACING;
    }

    @Override
    public Match submitInitialPlacement(Match match, PlacingDto placing, User user, BoardService boardService) {
        User player = match.getCurrentPlayer().getUser();
        if (player.getUsername().equals(user.getUsername())) {
            boardService.placeInitalShips(match, placing, user);
            return match.incrementInitialPerformIndex();
        }
        else throw new AccessDeniedException("It is not your turn");
    }
}
