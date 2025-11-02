package es.us.dp1.lx_yy_25_26.my_game.api.dto;

import es.us.dp1.lx_yy_25_26.my_game.entities.BoardSector;
import es.us.dp1.lx_yy_25_26.my_game.model.board.SectorTemplate;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class SectorDto {
    List<SectorTemplate> sectorTemplates = new ArrayList<>();
    List<BoardSector> boardSectors = new ArrayList<>();
}
