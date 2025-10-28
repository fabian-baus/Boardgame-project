package es.us.dp1.lx_yy_25_26.my_game.api.dto;

import es.us.dp1.lx_yy_25_26.my_game.model.game.CommandType;
import java.util.List;

public record PlanRequest(String playerId, List<CommandType> commands) {}
