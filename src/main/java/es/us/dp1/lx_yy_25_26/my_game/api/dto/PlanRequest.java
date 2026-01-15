package es.us.dp1.lx_yy_25_26.my_game.api.dto;

import es.us.dp1.lx_yy_25_26.my_game.model.game.CommandType;
import jakarta.validation.constraints.Size;

import java.util.List;

public record PlanRequest(int playerId, @Size(min = 3, max = 3) List<CommandType> commands) {}
