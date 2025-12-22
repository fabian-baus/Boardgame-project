package es.us.dp1.lx_yy_25_26.my_game.states;


import es.us.dp1.lx_yy_25_26.my_game.entities.Match;
import es.us.dp1.lx_yy_25_26.my_game.exceptions.AccessDeniedException;
import es.us.dp1.lx_yy_25_26.my_game.model.game.CommandType;
import es.us.dp1.lx_yy_25_26.my_game.model.game.GamePhase;
import es.us.dp1.lx_yy_25_26.my_game.services.BoardService;
import es.us.dp1.lx_yy_25_26.my_game.services.strategies.CommandExecution;
import es.us.dp1.lx_yy_25_26.my_game.user.User;
import org.jpatterns.gof.StatePattern;

import java.util.Map;

@StatePattern.ConcreteState
public class PerformState extends MatchState {
    private final GamePhase myPhase;

    public PerformState(GamePhase phase) { this.myPhase = phase; }

    @Override
    public GamePhase getPhase() { return myPhase; }

    @Override
    public <T> void executeCommand(Match match, User user, T payload, CommandType commandType, Map<CommandType, CommandExecution> commandStrategies, BoardService boardService) {
        if (commandType.getPhase() != myPhase) {
            throw new IllegalArgumentException("Command " + commandType + " not valid in phase " + myPhase);
        }

        CommandExecution<T> strategy = commandStrategies.get(commandType);
        if (strategy == null) {
            throw new UnsupportedOperationException("No strategy implemented for " + commandType);
        }
        boolean endOfTurn = strategy.executeCommand(match, user, payload);
        if (endOfTurn) {
            match.updatePerformIndex();
        }

    }

    @Override
    public void skipTurn(Match match, User user) {
        if (!match.getCurrentPlayer().getUser().equals(user)) {
            throw new AccessDeniedException("It is not your turn to skip.");
        }
        match.updatePerformIndex();
    }
}
