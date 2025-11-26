package es.us.dp1.lx_yy_25_26.my_game.api.dto;

import java.util.Map;

public record InvasionDto(
    int targetHexId,
    Map<Integer, Integer> attackingShipsPerSourceHex
) {}
