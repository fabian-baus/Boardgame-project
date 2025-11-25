package es.us.dp1.lx_yy_25_26.my_game.entities;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import es.us.dp1.lx_yy_25_26.my_game.model.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
@JsonIgnoreProperties(value = {"sector"})
public class BoardHex extends BaseEntity {

    private static final int[][] EVEN_ROW_OFFSETS = {
        {+1,  0}, { 0, +1}, {-1, +1},
        {-1,  0}, {-1, -1}, { 0, -1}
    };

    private static final int[][] ODD_ROW_OFFSETS = {
        {+1,  0}, {+1, +1}, { 0, +1},
        {-1,  0}, { 0, -1}, {+1, -1}
    };

    @ManyToOne
    private BoardSector sector;

    private int hexDefX;
    private int hexDefY;

    @ManyToOne
    @JoinColumn(name = "owner_player_id")
    private GamePlayer owner;

    private int ships;
    private int level;

    /**
     * Checks if the provided 'other' hex is immediately adjacent to 'this' hex.
     */
    public boolean isAdjacent(BoardHex other) {
        if (other == null) return false;
        if (this.getId() != null && this.getId().equals(other.getId())) return false;

        int distanceX = other.getHexDefX() - this.getHexDefX();
        int distanceY = other.getHexDefY() - this.getHexDefY();

        boolean isEvenRow = Math.abs(this.getHexDefY()) % 2 == 0;
        int[][] offsets = isEvenRow ? EVEN_ROW_OFFSETS : ODD_ROW_OFFSETS;

        for (int[] offset : offsets) {
            if (offset[0] == distanceX && offset[1] == distanceY) {
                return true;
            }
        }
        return false;
    }
}
