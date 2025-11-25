package es.us.dp1.lx_yy_25_26.my_game.api.dto;


import es.us.dp1.lx_yy_25_26.my_game.entities.BoardHex;

import java.util.List;

public record PlacingDto(
    List<BoardHex> hexes
){}
