package es.us.dp1.lx_yy_25_26.my_game.entities;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import es.us.dp1.lx_yy_25_26.my_game.model.BaseEntity;
import es.us.dp1.lx_yy_25_26.my_game.model.board.SystemLevel;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
@JsonIgnoreProperties(value = {"sector"})
public class BoardHex extends BaseEntity {

    @ManyToOne
    private BoardSector sector;

    private int hexDefX;
    private int hexDefY;

    @ManyToOne
    @JoinColumn(name = "owner_player_id")
    private GamePlayer owner;

    private int ships;

    @Enumerated(EnumType.STRING)
    private SystemLevel system;

    //TODO Add neighbour logic, not sure yet how to
}
