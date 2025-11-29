package es.us.dp1.lx_yy_25_26.my_game.entities;

import es.us.dp1.lx_yy_25_26.my_game.entities.GamePlayer;
import es.us.dp1.lx_yy_25_26.my_game.entities.Match;
import es.us.dp1.lx_yy_25_26.my_game.entities.BoardHex;
import es.us.dp1.lx_yy_25_26.my_game.exceptions.MatchFullException;
import es.us.dp1.lx_yy_25_26.my_game.model.game.CommandType;
import es.us.dp1.lx_yy_25_26.my_game.model.game.GamePhase;
import es.us.dp1.lx_yy_25_26.my_game.user.User;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import java.util.List;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;


public class BoardSectorEntityTests{

    Match match = new Match();
    BoardSector sector = new BoardSector();

    @BeforeEach
    void setUp() {
        sector.setMatch(match);
        match.setSectors(List.of(sector));
    }

    @Test
    @DisplayName("BoardSector should be linked to Match")
    void boardSectorShouldBeLinkedToMatch() {
        assertThat(sector.getMatch()).isEqualTo(match);
        assertThat(match.getSectors()).contains(sector);
    }

}
