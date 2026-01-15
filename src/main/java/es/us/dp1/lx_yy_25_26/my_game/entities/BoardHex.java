package es.us.dp1.lx_yy_25_26.my_game.entities;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import es.us.dp1.lx_yy_25_26.my_game.exceptions.AccessDeniedException;
import es.us.dp1.lx_yy_25_26.my_game.model.BaseEntity;
import es.us.dp1.lx_yy_25_26.my_game.user.User;
import jakarta.persistence.*;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Getter;
import lombok.Setter;
import org.jpatterns.jee.ModelViewController;

@Entity
@Getter
@Setter
@JsonIgnoreProperties(value = {"sector"})
@ModelViewController.Model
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

    @Min(0)
    @Max(15)
    private int ships;
    @Min(0)
    @Max(3)
    private int level;
    private int alreadyMovedShips;

    @JsonProperty("sectorId")
    public Integer getSectorId() {
        return sector.getId();
    }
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
    public boolean checkOwnerOrEmptyHex(GamePlayer user){
        return (checkOwnerHex(user) || this.owner == null);
    }

    public boolean checkOwnerHex(GamePlayer user) {
        return (this.owner != null && this.owner.equals(user));
    }

    public void placeShips (GamePlayer player, int ships) {
        this.owner = player;
        this.ships += ships;
    }

    public boolean isSystemHex(){
        return (level != 0);
    }

    public boolean checkOwnerSector (User user, boolean isInitialPhase) {
        for (BoardHex sectorHex : this.sector.getHexes()) {
            if (sectorHex.getOwner() == null || (sectorHex.getOwner().getUser().equals(user) && !isInitialPhase)) {
                continue;
            } else {
                throw new AccessDeniedException("You are not allowed to place ships in this sector");
            }
        }
        return true;
    }
}
