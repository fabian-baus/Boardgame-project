package es.us.dp1.lx_yy_25_26.my_game.repositories.returnTypes.GamePlayer;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class LeaderboardEntry {
    private String username;
    private Long wins;
    private Long points;
}
