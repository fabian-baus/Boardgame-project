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

    private final List<Integer[]> fixedHexCoordinates = List.of(
        new Integer[]{1, 1},
        new Integer[]{3, 1},
        new Integer[]{1, 7},
        new Integer[]{3, 7}
    );

    private final Map<String, Integer[]> outerSectorHexLevels = Map.of(
        "SECTOR0", new Integer[]{2, 0, 1, 0, 1},
        "SECTOR1", new Integer[]{1, 0, 1, 2, 0},
        "SECTOR2", new Integer[]{1, 1, 0, 0, 2},
        "SECTOR6", new Integer[]{1, 1, 2, 0, 0},
        "SECTOR7", new Integer[]{0, 1, 2, 0, 1},
        "SECTOR8", new Integer[]{0, 0, 2, 1, 1}
    );

    private Map<String, Integer[]> middleSectorHexLevels = Map.of(
        "SECTOR5", new Integer[]{0, 1, 0, 2, 0, 1},
        "SECTOR3", new Integer[]{2, 0, 1, 0, 1, 0}
    );

    private final Set<String> originalTopSectors = Set.of("SECTOR0", "SECTOR1", "SECTOR2");
    private final Set<String> originalBottomSectors = Set.of("SECTOR6", "SECTOR7", "SECTOR8");

    public BoardBuilder(Match match, List<SectorTemplate> templates) {
        this.match = match;
        this.templates = templates;
    }

    public List<BoardSector> build() {
        List<SectorTemplate> sortedTemplates = templates.stream()
            .sorted(Comparator.comparing(SectorTemplate::getName))
            .toList();

        List<String> shuffledHexKeys = new ArrayList<>(outerSectorHexLevels.keySet());
        List<String> shuffledMiddleKeys = new ArrayList<>(middleSectorHexLevels.keySet());
        Collections.shuffle(shuffledHexKeys);
        Collections.shuffle(shuffledMiddleKeys);

        Map<String, Integer[]> shuffledMiddleKeysMap = new HashMap<>(middleSectorHexLevels);
        if (shuffledMiddleKeys.getFirst().equals("SECTOR5")){
            Collections.reverse(Arrays.asList(shuffledMiddleKeysMap.get("SECTOR5")));
            Collections.reverse(Arrays.asList(shuffledMiddleKeysMap.get("SECTOR3")));
        }

        Map<String, Integer[]> shuffledHexLevelsMap = new HashMap<>(outerSectorHexLevels);

        for (int i = 0; i < 6; i++) {
            String mapKey = shuffledHexKeys.get(i);
            if (i < 3){
                if (originalBottomSectors.contains(mapKey)){
                    Collections.reverse(Arrays.asList(shuffledHexLevelsMap.get(mapKey)));
                }
            } else {
                if (originalTopSectors.contains(mapKey)){
                    Collections.reverse(Arrays.asList(shuffledHexLevelsMap.get(mapKey)));
                }
            }
        }

        int minuxIndex = 0;
        List<BoardSector> createdSectors = new ArrayList<>();
        for (int i = 0; i < 9; i++) {
            SectorTemplate templateToInstall = sortedTemplates.get(i);

            BoardSector newSector = new BoardSector();
            newSector.setMatch(match);
            newSector.setBoardIndex(i);
            newSector.setTemplateName(templateToInstall.getName());
            newSector.setFlippable(templateToInstall.isFlippable());

            List<BoardHex> hexEntities = new ArrayList<>();

            if (templateToInstall.getName().equals("SECTOR0") || templateToInstall.getName().equals("SECTOR2") || templateToInstall.getName().equals("SECTOR6") || templateToInstall.getName().equals("SECTOR8")){
                BoardHex hex = new BoardHex();
                hex.setSector(newSector);
                hex.setLevel(0);
                hex.setOwner(null);
                if (templateToInstall.getName().equals("SECTOR0")){
                    hex.setHexDefX(fixedHexCoordinates.get(0)[0]);
                    hex.setHexDefY(fixedHexCoordinates.get(0)[1]);
                } else if (templateToInstall.getName().equals("SECTOR2")){
                    hex.setHexDefX(fixedHexCoordinates.get(1)[0]);
                    hex.setHexDefY(fixedHexCoordinates.get(1)[1]);
                } else if (templateToInstall.getName().equals("SECTOR6")){
                    hex.setHexDefX(fixedHexCoordinates.get(2)[0]);
                    hex.setHexDefY(fixedHexCoordinates.get(2)[1]);
                } else if (templateToInstall.getName().equals("SECTOR8")){
                    hex.setHexDefX(fixedHexCoordinates.get(3)[0]);
                    hex.setHexDefY(fixedHexCoordinates.get(3)[1]);
                }
                hex.setShips(0);
                hexEntities.add(hex);
            }
            if (i == 3 || i == 4 || i == 5){
                minuxIndex++;
            }
            int e = 0;
            for (SectorTemplate.HexDef hexDef : templateToInstall.getHexes()) {
                BoardHex hexEntity = new BoardHex();
                hexEntity.setSector(newSector);
                hexEntity.setHexDefX(hexDef.getX());
                hexEntity.setHexDefY(hexDef.getY());
                if (i == 4){
                    hexEntity.setLevel(hexDef.getLevel());
                } else if (i == 3){
                    hexEntity.setLevel(shuffledMiddleKeysMap.get(shuffledMiddleKeys.get(0))[e]);
                } else if (i == 5) {
                    hexEntity.setLevel(shuffledMiddleKeysMap.get(shuffledMiddleKeys.get(1))[e]);
                } else {
                    hexEntity.setLevel(shuffledHexLevelsMap.get(shuffledHexKeys.get(i - minuxIndex))[e]);
                }
                hexEntity.setShips(0);
                hexEntity.setOwner(null);
                hexEntities.add(hexEntity);
                e++;
            }
            newSector.setHexes(hexEntities);
            createdSectors.add(newSector);
        }

        return createdSectors;
    }
}
