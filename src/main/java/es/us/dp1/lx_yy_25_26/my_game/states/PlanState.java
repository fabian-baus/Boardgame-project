package es.us.dp1.lx_yy_25_26.my_game.states;

import es.us.dp1.lx_yy_25_26.my_game.entities.GamePlayer;
import es.us.dp1.lx_yy_25_26.my_game.entities.Match;
import es.us.dp1.lx_yy_25_26.my_game.exceptions.ResourceNotFoundException;
import es.us.dp1.lx_yy_25_26.my_game.model.game.CommandType;
import es.us.dp1.lx_yy_25_26.my_game.model.game.GamePhase;
import org.jpatterns.gof.StatePattern;

import java.util.List;

import static es.us.dp1.lx_yy_25_26.my_game.entities.Match.COMMAND_COUNT;

@StatePattern.ConcreteState
public class PlanState extends MatchState{
    @Override
    public GamePhase getPhase() {
        return GamePhase.PLAN;
    }

    @Override
    public void submitPlan(Match match, int playerId, List<CommandType> commands) {
        GamePlayer gamePlayer = match.getPlayers().stream().filter(p -> p.getUser().getId() == playerId).findAny()
            .orElseThrow(() -> new ResourceNotFoundException("Player not found"));
        if (gamePlayer.getPlan().size() == COMMAND_COUNT) {
            throw new IllegalStateException("Already submitted plans for this round");
        }
        if (commands.size() != COMMAND_COUNT || commands.stream().distinct().count() != COMMAND_COUNT) {
            throw new IllegalArgumentException("Each command can only be chosen once");
        }
        gamePlayer.setPlan(commands);
        if (match.allPlansSubmitted()) {
            match.updatePlayerOrder();
            match.updatePhase();
        }
    }
}
