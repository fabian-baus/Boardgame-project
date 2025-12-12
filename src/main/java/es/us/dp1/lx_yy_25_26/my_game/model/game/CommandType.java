package es.us.dp1.lx_yy_25_26.my_game.model.game;

public enum CommandType {
    EXPAND(GamePhase.PERFORM_EXPAND),
    EXPLORE(GamePhase.PERFORM_EXPLORE),
    EXTERMINATE(GamePhase.PERFORM_EXTERMINATE);

    private final GamePhase associatedPhase;

    CommandType(GamePhase phase) {
        this.associatedPhase = phase;
    }

    public GamePhase getPhase() {
        return associatedPhase;
    }
}

