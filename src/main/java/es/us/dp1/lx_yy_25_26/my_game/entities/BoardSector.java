package es.us.dp1.lx_yy_25_26.my_game.entities;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import es.us.dp1.lx_yy_25_26.my_game.model.NamedEntity;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import lombok.Getter;
import lombok.Setter;
import org.jpatterns.jee.ModelViewController;

import java.util.List;

@Entity
@Getter
@Setter
@JsonIgnoreProperties(value = {"match"})
@ModelViewController.Model
public class BoardSector extends NamedEntity {

    @ManyToOne
    private Match match;

    @OneToMany(mappedBy = "sector", cascade = CascadeType.ALL)
    private List<BoardHex> hexes;

    private String templateName;

    private int boardIndex;
    private boolean flippable;
}
