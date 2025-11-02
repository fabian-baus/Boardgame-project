package es.us.dp1.lx_yy_25_26.my_game.services;

import es.us.dp1.lx_yy_25_26.my_game.api.dto.SectorDto;
import es.us.dp1.lx_yy_25_26.my_game.entities.Match;
import es.us.dp1.lx_yy_25_26.my_game.entities.BoardHex;
import es.us.dp1.lx_yy_25_26.my_game.entities.BoardSector;
import es.us.dp1.lx_yy_25_26.my_game.model.board.SectorTemplate;
import es.us.dp1.lx_yy_25_26.my_game.repositories.BoardHexRepository;
import es.us.dp1.lx_yy_25_26.my_game.repositories.BoardSectorRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public final class BoardService {

    private final BoardHexRepository boardHexRepository;
    private final BoardSectorRepository boardSectorRepository;
    private final SectorTemplateService templateService;

    @Autowired
    private BoardService(BoardHexRepository boardHexRepository,
                         BoardSectorRepository boardSectorRepository,
                         SectorTemplateService templateService) {
        this.boardHexRepository = boardHexRepository;
        this.boardSectorRepository = boardSectorRepository;
        this.templateService = templateService;
    }

    public List<BoardSector> populateStandardLayout(Match match) {
        List<SectorTemplate> allTemplates = templateService.getAllTemplates();

        SectorTemplate triPrimeTpl = null;
        List<SectorTemplate> otherTemplates = new ArrayList<>();

        for (SectorTemplate t : allTemplates) {
            if ("TRI_PRIME".equalsIgnoreCase(t.getName())) {
                triPrimeTpl = t;
            } else {
                otherTemplates.add(t);
            }
        }

        if (triPrimeTpl == null) {
            throw new IllegalStateException("TRI_PRIME template missing");
        }
        if (otherTemplates.size() < 8) {
            throw new IllegalStateException("Not enough non-TRI_PRIME templates. Need 8, found " + otherTemplates.size());
        }

        SectorTemplate leftMiddleTpl = otherTemplates.remove(3);
        SectorTemplate rightMiddleTpl = otherTemplates.remove(4);
        Collections.shuffle(otherTemplates);

        int randomIndex = 0;
        List<BoardSector> createdSectors = new ArrayList<>();

        for (int i = 0; i < 9; i++) {
            SectorTemplate templateToInstall;

            if (i == 3) {
                templateToInstall = leftMiddleTpl;
            } else if (i == 4) {
                templateToInstall = triPrimeTpl;
            } else if (i == 5) {
                templateToInstall = rightMiddleTpl;
            } else {
                templateToInstall = otherTemplates.get(randomIndex++);
            }

            BoardSector newSector = new BoardSector();
            newSector.setMatch(match);
            newSector.setBoardIndex(i);
            newSector.setTemplateName(templateToInstall.getName());
            newSector.setFlippable(templateToInstall.isFlippable());
            boardSectorRepository.save(newSector);

            List<BoardHex> hexEntities = new ArrayList<>();
            for (SectorTemplate.HexDef hexDef : templateToInstall.getHexes()) {
                BoardHex hexEntity = new BoardHex();
                hexEntity.setSector(newSector);
                hexEntity.setHexDefX(hexDef.getX());
                hexEntity.setHexDefY(hexDef.getY());
                hexEntity.setShips(0);
                hexEntity.setOwner(null);
                hexEntities.add(hexEntity);
            }
            boardHexRepository.saveAll(hexEntities);

            newSector.setHexes(hexEntities);
            createdSectors.add(newSector);
        }

        match.setSectors(createdSectors);
        return createdSectors;
    }

    public SectorDto getMatchSectorOrdering(int matchId, SectorDto sectorDto) {
        List<BoardSector> boardSectors = boardSectorRepository.findByMatchIdOrderByBoardIndexAsc(matchId);

        Map<String, SectorTemplate> templateMap = templateService.getAllTemplates().stream()
            .collect(Collectors.toMap(SectorTemplate::getName, Function.identity()));

        List<SectorTemplate> orderedTemplates = new ArrayList<>();
        for (BoardSector boardSector : boardSectors) {
            String templateName = boardSector.getTemplateName();
            SectorTemplate matchingTemplate = templateMap.get(templateName);
            orderedTemplates.add(matchingTemplate);
        }

        sectorDto.setBoardSectors(boardSectors);
        sectorDto.setSectorTemplates(orderedTemplates);
        return sectorDto;
    }
}
