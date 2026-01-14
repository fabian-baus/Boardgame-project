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
import org.jpatterns.jee.ModelViewController;

@Entity
@Getter
@Setter
@JsonIgnoreProperties(value = {"match"})
@ModelViewController.Model
public class BoardSector extends NamedEntity {

    @ManyToOne
    private Board board;

    // @ManyToOne
    // private Match match;

    // Every sector shoudl have 7 hexes at the beginning, but they can be removed once the board gets generated
    @OneToMany(mappedBy = "sector", cascade = CascadeType.ALL)
    private List<BoardHex> hexes;

    private String templateName;

    private int boardIndex;
    // depending on the bord index, the sector owns either 5 or 6 hexes.
    // At the beginning every sector is initialized with 7 hexes, but some hexes will be removed later to fit the board shape.
    private boolean flippable;
}
