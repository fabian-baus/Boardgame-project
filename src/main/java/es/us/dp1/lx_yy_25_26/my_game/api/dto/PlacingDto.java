package es.us.dp1.lx_yy_25_26.my_game.api.dto;


import es.us.dp1.lx_yy_25_26.my_game.entities.BoardHex;

public record PlacingDto(
    BoardHex hex1,
    BoardHex hex2
){}
