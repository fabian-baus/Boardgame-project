package es.us.dp1.lx_yy_25_26.my_game.states;

import es.us.dp1.lx_yy_25_26.my_game.model.game.GamePhase;
import org.jpatterns.gof.FactoryMethodPattern;

@FactoryMethodPattern.Creator
public class MatchStateFactory {
    public static MatchState getState(GamePhase phase) {
        return switch (phase) {
            case LOBBY -> new LobbyState();
            case INITIAL_PLACING -> new InitialPlacingState();
            case PLAN -> new PlanState();
            case PERFORM_EXPAND -> new PerformState(GamePhase.PERFORM_EXPAND);
            case PERFORM_EXPLORE -> new PerformState(GamePhase.PERFORM_EXPLORE);
            case PERFORM_EXTERMINATE -> new PerformState(GamePhase.PERFORM_EXTERMINATE);
            case EXPLOIT_SUSTAIN -> new ExploitSustainState();
            case EXPLOIT_SELECT -> new ExploitSelectState();
            case EXPLOIT_SCORE -> new ExploitScoreState();
            // to be done the other states
            default -> throw new IllegalArgumentException("Unknown phase: " + phase);
        };
    }
}

