package es.us.dp1.lx_yy_25_26.my_game.states;

import es.us.dp1.lx_yy_25_26.my_game.entities.Match;
import es.us.dp1.lx_yy_25_26.my_game.model.game.CommandType;
import es.us.dp1.lx_yy_25_26.my_game.model.game.GamePhase;

import java.util.List;

public class PlanState extends MatchState{
    @Override
    public GamePhase getPhase() {
        return GamePhase.PLAN;
    }

    @Override
    public void submitPlan(Match match, int playerId, List<CommandType> commands) {
        match.submitPlans(playerId, commands);
    }
}
