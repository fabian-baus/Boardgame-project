package es.us.dp1.lx_yy_25_26.my_game.api.dto;

import es.us.dp1.lx_yy_25_26.my_game.model.game.GamePhase;

public record MatchDto(
    Integer matchId,
    GamePhase phase,
    int round,
    int startPlayerIndex,
    int gameNumber,
    java.util.List<String> players,
    java.util.Map<String,Integer> score
) {}
