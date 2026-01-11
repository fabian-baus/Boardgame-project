package es.us.dp1.lx_yy_25_26.my_game.services.engine;

import es.us.dp1.lx_yy_25_26.my_game.model.game.CommandType;


public record BotAction(
    CommandType commandType,
    Object payload
) {
    public static BotAction none() {
        return new BotAction(null, null);
    }
}

