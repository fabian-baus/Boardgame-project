package es.us.dp1.lx_yy_25_26.my_game.services;

import es.us.dp1.lx_yy_25_26.my_game.entities.BoardHex;
import es.us.dp1.lx_yy_25_26.my_game.entities.BoardSector;
import es.us.dp1.lx_yy_25_26.my_game.entities.Match;
import es.us.dp1.lx_yy_25_26.my_game.model.board.SectorTemplate;
import org.jpatterns.gof.BuilderPattern;

import java.util.*;


@BuilderPattern.Builder
public class BoardBuilder {
    private final Match match;
    private final List<SectorTemplate> templates;

    public BoardBuilder(Match match, List<SectorTemplate> templates) {
        this.match = match;
        this.templates = templates;
    }

    public List<BoardSector> build() {
        List<SectorTemplate> sortedTemplates = templates.stream()
            .sorted(Comparator.comparing(SectorTemplate::getName))
            .toList();

        Integer[] temp = {0, 1, 2, 6, 7, 8};
        Collections.shuffle(Arrays.asList(temp));

        Integer[] boardIndexes = {
            temp[0], temp[1], temp[2],
            3, 4, 5,
            temp[3], temp[4], temp[5]
        };

        List<BoardSector> createdSectors = new ArrayList<>();

        for (int i = 0; i < 9; i++) {
            SectorTemplate templateToInstall = sortedTemplates.get(i);

            BoardSector newSector = new BoardSector();
            newSector.setMatch(match);
            newSector.setBoardIndex(boardIndexes[i]);
            newSector.setTemplateName(templateToInstall.getName());
            newSector.setFlippable(templateToInstall.isFlippable());

            List<BoardHex> hexEntities = new ArrayList<>();
            for (SectorTemplate.HexDef hexDef : templateToInstall.getHexes()) {
                BoardHex hexEntity = new BoardHex();
                hexEntity.setSector(newSector);
                hexEntity.setHexDefX(hexDef.getX());
                hexEntity.setHexDefY(hexDef.getY());
                hexEntity.setLevel(hexDef.getLevel());
                hexEntity.setShips(0);
                hexEntity.setOwner(null);
                hexEntities.add(hexEntity);
            }
            newSector.setHexes(hexEntities);
            createdSectors.add(newSector);
        }

        return createdSectors;
    }
}
