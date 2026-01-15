package es.us.dp1.lx_yy_25_26.my_game.repositories.returnTypes.GamePlayer;

import es.us.dp1.lx_yy_25_26.my_game.model.game.Colour;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class GlobalColourStatistics {
    private Colour colour;
    private Long wins;
    private Long total;
}
