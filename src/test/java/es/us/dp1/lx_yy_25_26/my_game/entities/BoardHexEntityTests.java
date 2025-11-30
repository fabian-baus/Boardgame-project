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


public class BoardHexEntityTests{

    private BoardHex hex1;
    private BoardHex hex2;
    private BoardHex hex3;
    private BoardHex hex4;
    private BoardHex hex5;
    private BoardHex hex6;

    @BeforeEach
    void setUp() {
        hex1 = new BoardHex();
        hex2 = new BoardHex();
        hex3 = new BoardHex();
        hex4 = new BoardHex();
        hex5 = new BoardHex();
        hex6 = new BoardHex();

        hex1.setHexDefX(1);
        hex1.setHexDefY(0);
        hex2.setHexDefX(0);
        hex2.setHexDefY(1);
        hex3.setHexDefX(2);
        hex3.setHexDefY(1);
        hex4.setHexDefX(1);
        hex4.setHexDefY(1);
        hex5.setHexDefX(3);
        hex5.setHexDefY(1);
        hex6.setHexDefX(5);
        hex6.setHexDefY(2);

    }

    @Test
    @DisplayName("Hexes should propery tell if adjacent")
    void hexesShouldTellIfAdjacent() {
        assert(hex1.isAdjacent(hex2));
        assert(hex2.isAdjacent(hex1));
        assert(hex4.isAdjacent(hex3));
        assert(hex3.isAdjacent(hex4));
    }

    @Test
    @DisplayName("Hexes should propery tell if not adjacent")
    void hexesShouldTellIfNotAdjacent() {
        assertThat(hex1.isAdjacent(hex3)).isFalse();
        assertThat(hex3.isAdjacent(hex1)).isFalse();
        assertThat(hex2.isAdjacent(hex3)).isFalse();
        assertThat(hex3.isAdjacent(hex2)).isFalse();
        assertThat(hex5.isAdjacent(hex6)).isFalse();
        assertThat(hex6.isAdjacent(hex5)).isFalse();
        System.out.println("\nhex4(3,1), hex5(5,2)    hex5.isAdjacent(hex6): " + hex5.isAdjacent(hex6));
        System.out.println("hex5(5,2), hex4(3,1)    hex6.isAdjacent(hex5): " + hex6.isAdjacent(hex5) + "\n");
    }

    @Test
    @DisplayName("Hexes should propery tell if same hex")
    void hexesShouldTellIfSameHex() {
        assert(!hex1.isAdjacent(hex1));
        assert(!hex2.isAdjacent(hex2));
    }

    @DisplayName("Hexes should properly notify if you can place ships in this sector")
    void hexesShouldNotifyIfCanPlaceShips(){

        BoardSector sector2 = new BoardSector();
        sector2.setHexes(List.of(hex3, hex4));
        hex3.setSector(sector2);
        hex4.setSector(sector2);

        User user2 = new User();
        GamePlayer gp2 = new GamePlayer();

        hex3.setOwner(gp2);
        hex4.setOwner(null);

        assertThat(hex3.checkOwnerSector(user2, false)).isTrue();
        assertThat(hex3.checkOwnerSector(user2, true)).isTrue();

        hex4.setOwner(gp2);
        assertThat(hex4.checkOwnerSector(user2, false)).isTrue();
    }
}
