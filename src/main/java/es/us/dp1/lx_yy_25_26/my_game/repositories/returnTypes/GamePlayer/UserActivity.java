package es.us.dp1.lx_yy_25_26.my_game.repositories.returnTypes.GamePlayer;

import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class UserActivity {
    private LocalDateTime finishDate;
    private Boolean isWinner;
}
