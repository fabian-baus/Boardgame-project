package es.us.dp1.lx_yy_25_26.my_game.services.strategies;

import es.us.dp1.lx_yy_25_26.my_game.entities.Match;
import es.us.dp1.lx_yy_25_26.my_game.model.game.CommandType;
import es.us.dp1.lx_yy_25_26.my_game.user.User;
import org.jpatterns.gof.StrategyPattern;

@StrategyPattern.Strategy
public interface CommandExecution<T> {
    CommandType getCommandType();
    boolean executeCommand(Match match, User user, T payload);
}
