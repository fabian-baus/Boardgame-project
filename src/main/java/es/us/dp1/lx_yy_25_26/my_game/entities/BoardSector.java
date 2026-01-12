package es.us.dp1.lx_yy_25_26.my_game.entities;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import es.us.dp1.lx_yy_25_26.my_game.model.NamedEntity;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
@JsonIgnoreProperties(value = {"match"})
public class BoardSector extends NamedEntity {

    @ManyToOne
    private Board board;

    // @ManyToOne
    // private Match match;

    @OneToMany(mappedBy = "sector", cascade = CascadeType.ALL)
    private List<BoardHex> hexes;

    private String templateName;

    private int boardIndex;
    private boolean flippable;
}
