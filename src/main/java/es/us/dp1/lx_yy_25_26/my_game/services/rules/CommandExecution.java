package es.us.dp1.lx_yy_25_26.my_game.services.rules;

import es.us.dp1.lx_yy_25_26.my_game.entities.GamePlayer;
import es.us.dp1.lx_yy_25_26.my_game.entities.Match;
import es.us.dp1.lx_yy_25_26.my_game.model.game.CommandType;
import es.us.dp1.lx_yy_25_26.my_game.user.User;

import java.util.List;

public interface CommandExecution<T> {
    CommandType getCommandType();
    boolean execute(Match match, User user, T payload);
    List<T> getLegalActions(Match match, GamePlayer player);
}
