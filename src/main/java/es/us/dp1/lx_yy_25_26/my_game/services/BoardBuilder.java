package es.us.dp1.lx_yy_25_26.my_game.services;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

import org.jpatterns.gof.BuilderPattern;

import es.us.dp1.lx_yy_25_26.my_game.entities.BoardHex;
import es.us.dp1.lx_yy_25_26.my_game.entities.BoardSector;
import es.us.dp1.lx_yy_25_26.my_game.entities.Match;
import es.us.dp1.lx_yy_25_26.my_game.model.board.SectorTemplate;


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

        Integer[] tempTOP = {0, 1, 2, 6, 7, 8};
        Collections.shuffle(Arrays.asList(tempTOP));
        Integer[] tempMID = {3, 5};
        Collections.shuffle(Arrays.asList(tempMID));

        Integer[] boardIndexes = {
            tempTOP[0], tempTOP[1], tempTOP[2],
            tempMID[0], 4,          tempMID[1],
            tempTOP[3], tempTOP[4], tempTOP[5]
        };

        List<BoardSector> createdSectors = new ArrayList<>();

        List<SectorTemplate> shuffledTemplates = new ArrayList<>(sortedTemplates);
        for (int boardIndex : boardIndexes) {
            shuffledTemplates.add(sortedTemplates.get(boardIndex));
        }

        for (int i = 0; i < 9; i++) {
            // SectorTemplate templateToInstall = sortedTemplates.get(i); // we replace this by the list of shuffled indexes
            SectorTemplate templateToInstall = shuffledTemplates.get(i);

            // We nee to flip templates 3 and 5 depending on their position
            flipHexesIfNeeded(templateToInstall, i);

            BoardSector newSector = new BoardSector();
            newSector.setMatch(match);
            newSector.setBoardIndex(i);
            newSector.setTemplateName(templateToInstall.getName());
            newSector.setFlippable(templateToInstall.isFlippable()); // unnecessary now bc we cut hexes before we store sectors

            List<SectorTemplate.HexDef> hexesList = new ArrayList<>(templateToInstall.getHexes());
            // preprocess the list and remove unneeded hexes according to the board index
            // sectors with 6 hexes, only left middle removed
            if(newSector.getBoardIndex() == 0 || newSector.getBoardIndex() == 6){
                //sectors with 6 hexes
                hexesList.removeIf(hexDef -> (hexDef.getX() == 0 && hexDef.getY() == 1));
            }
            // sectors with 6 hexes, only right middle removed
            if (newSector.getBoardIndex() == 2 || newSector.getBoardIndex() == 8){
                hexesList.removeIf(hexDef -> (hexDef.getX() == 2 && hexDef.getY() == 1));
            }
            // sectors with 5 hexes, remove both middle hexes
            if (newSector.getBoardIndex() == 1 || newSector.getBoardIndex() == 7){
                hexesList.removeIf(hexDef -> (hexDef.getX() == 0 && hexDef.getY() == 1));
                hexesList.removeIf(hexDef -> (hexDef.getX() == 2 && hexDef.getY() == 1));
            }

            List<BoardHex> hexEntities = new ArrayList<>();
            for (SectorTemplate.HexDef hexDef : hexesList) {
                BoardHex hexEntity = new BoardHex();
                hexEntity.setSector(newSector);
                hexEntity.setHexDefX(hexDef.getX());
                hexEntity.setHexDefY(hexDef.getY());
                hexEntity.setHexDefGlobalX(calculateGlobalX(hexDef.getX(), hexDef.getY(), newSector.getBoardIndex(), newSector.getTemplateName()));
                hexEntity.setHexDefGlobalY(calculateGlobalY(hexDef.getY(), newSector.getBoardIndex()));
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

    private int calculateGlobalX(int localY, int localX, int boardIndex, String templateName) {
        int sectorCol = boardIndex % 3;
        int globalX = 0;
        if (sectorCol != 1) {
            globalX = sectorCol * 4 + localX * 2;
            if (calculateGlobalY(localY, boardIndex) % 2 == 1)
                {globalX = globalX - 1;}
        } else {
            if (boardIndex == 4) {
                if (localX == 0 && localY == 0) return 5;
                if (localX == 0 && localY == 1) return 4;
                if (localX == 1 && localY == 1) return 6;
                if (localX == 0 && localY == 2) return 5;
            } else if (boardIndex == 3) {
                if (templateName.equals("SECTOR3")) {
                    if (localX == 0 && localY == 0) return 1;
                    if (localX == 1 && localY == 0) return 3;
                    if (localX == 0 && localY == 1) return 0;
                    if (localX == 1 && localY == 1) return 2;
                    if (localX == 0 && localY == 2) return 1;
                    if (localX == 1 && localY == 2) return 2;
                } else if (templateName.equals("SECTOR5")) {
                    // we "flip" the sector by swapping some x positions. Local x is irrelevant nce we have globalX; the sector is flipped though
                    if (localX == 0 && localY == 0) return 3;
                    if (localX == 1 && localY == 0) return 1;
                    if (localX == 0 && localY == 1) return 2;
                    if (localX == 1 && localY == 1) return 0;
                    if (localX == 0 && localY == 2) return 3;
                    if (localX == 1 && localY == 2) return 1;
                }
            } else if (boardIndex == 5) {
                if (templateName.equals("SECTOR3")) {
                    // we "flip" the sector by swapping some x positions. Local x is irrelevant nce we have globalX; the sector is flipped though
                    if (localX == 0 && localY == 0) return 9;
                    if (localX == 1 && localY == 0) return 7;
                    if (localX == 0 && localY == 1) return 10;
                    if (localX == 1 && localY == 1) return 8;
                    if (localX == 0 && localY == 2) return 9;
                    if (localX == 1 && localY == 2) return 7;
                } else if (templateName.equals("SECTOR5")) {
                    if (localX == 0 && localY == 0) return 7;
                    if (localX == 1 && localY == 0) return 9;
                    if (localX == 0 && localY == 1) return 8;
                    if (localX == 1 && localY == 1) return 10;
                    if (localX == 0 && localY == 2) return 7;
                    if (localX == 1 && localY == 2) return 9;
                }
            }
        }
        return globalX;
    }

    private int calculateGlobalY(int localY, int boardIndex) {
        int sectorRow = boardIndex / 3;
        return sectorRow * 3 + localY;
    }

    private SectorTemplate flipHexesIfNeeded(SectorTemplate template, int boardIndex) {
        //determine if we need to flip
        if ((template.getName().equals("SECTOR3") && boardIndex == 5) ||
            (template.getName().equals("SECTOR5") && boardIndex == 3)) {
            //flip hexes in template
            List<SectorTemplate.HexDef> flippedHexes = new ArrayList<>();
            for (SectorTemplate.HexDef hexDef : template.getHexes()) {
                int flippedX = 2 - hexDef.getX();
                SectorTemplate.HexDef flippedHex = new SectorTemplate.HexDef(flippedX, hexDef.getY(), hexDef.getLevel());
                flippedHexes.add(flippedHex);
            }
            //create new template with flipped hexes
            template = new SectorTemplate(template.getName(), template.isFlippable(), flippedHexes);
        }
        return template;
    }


}
