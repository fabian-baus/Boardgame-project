<<<<<<<< HEAD:src/main/java/es/us/dp1/lx_yy_25_26/my_game/services/strategies/CommandExecution.java
package es.us.dp1.lx_yy_25_26.my_game.services.strategies;
========
package es.us.dp1.lx_yy_25_26.my_game.services.rules;
>>>>>>>> origin/PYN2175:src/main/java/es/us/dp1/lx_yy_25_26/my_game/services/rules/CommandExecution.java

import es.us.dp1.lx_yy_25_26.my_game.entities.Match;
import es.us.dp1.lx_yy_25_26.my_game.model.game.CommandType;
import es.us.dp1.lx_yy_25_26.my_game.user.User;
import org.jpatterns.gof.StrategyPattern;

<<<<<<<< HEAD:src/main/java/es/us/dp1/lx_yy_25_26/my_game/services/strategies/CommandExecution.java
@StrategyPattern.Strategy
public interface CommandExecution<T> {
    CommandType getCommandType();
    boolean executeCommand(Match match, User user, T payload);
========
import java.util.List;

public interface CommandExecution<T> {
    CommandType getCommandType();
    boolean execute(Match match, User user, T payload);
    List<T> getLegalActions(Match match, GamePlayer player);
>>>>>>>> origin/PYN2175:src/main/java/es/us/dp1/lx_yy_25_26/my_game/services/rules/CommandExecution.java
}
