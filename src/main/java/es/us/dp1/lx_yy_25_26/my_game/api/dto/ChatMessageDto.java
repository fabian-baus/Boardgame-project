package es.us.dp1.lx_yy_25_26.my_game.api.dto;

import java.time.LocalDateTime;

public record ChatMessageDto(
    Integer id,
    String sender,
    String recipient,
    Integer matchId,
    String content,
    LocalDateTime timestamp
) {}