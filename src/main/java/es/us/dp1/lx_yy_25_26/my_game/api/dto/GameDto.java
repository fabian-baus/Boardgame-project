package es.us.dp1.lx_yy_25_26.my_game.api.dto;

import es.us.dp1.lx_yy_25_26.my_game.model.game.GamePhase;

import java.util.List;
import java.util.Map;

public record GameDto(
    int gameNumber,
    GamePhase phase,
    int round,
    int startPlayerIndex,
    List<String> players,
    Map<String, Integer> scores
) {}
