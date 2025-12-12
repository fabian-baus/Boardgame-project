package es.us.dp1.lx_yy_25_26.my_game.services;

import es.us.dp1.lx_yy_25_26.my_game.api.dto.ExploreDto;
import es.us.dp1.lx_yy_25_26.my_game.api.dto.PlacingDto;
import es.us.dp1.lx_yy_25_26.my_game.api.dto.SectorDto;
import es.us.dp1.lx_yy_25_26.my_game.api.dto.ExterminateDto;
import es.us.dp1.lx_yy_25_26.my_game.api.dto.InvasionDto;
import es.us.dp1.lx_yy_25_26.my_game.entities.GamePlayer;
import es.us.dp1.lx_yy_25_26.my_game.entities.Match;
import es.us.dp1.lx_yy_25_26.my_game.entities.BoardHex;
import es.us.dp1.lx_yy_25_26.my_game.entities.BoardSector;
import es.us.dp1.lx_yy_25_26.my_game.exceptions.AccessDeniedException;
import es.us.dp1.lx_yy_25_26.my_game.model.board.SectorTemplate;
import es.us.dp1.lx_yy_25_26.my_game.repositories.BoardHexRepository;
import es.us.dp1.lx_yy_25_26.my_game.repositories.BoardSectorRepository;
import es.us.dp1.lx_yy_25_26.my_game.user.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class BoardService {

    private final BoardHexRepository boardHexRepository;
    private final BoardSectorRepository boardSectorRepository;
    private final SectorTemplateService templateService;

    @Autowired
    public BoardService(BoardHexRepository boardHexRepository,
                        BoardSectorRepository boardSectorRepository,
                        SectorTemplateService templateService) {
        this.boardHexRepository = boardHexRepository;
        this.boardSectorRepository = boardSectorRepository;
        this.templateService = templateService;
    }
    @Transactional
    public List<BoardSector> populateStandardLayout(Match match) {
        List<SectorTemplate> allTemplates = templateService.getAllTemplates();
        List<SectorTemplate> sus = allTemplates.stream().sorted(Comparator.comparing(SectorTemplate::getName)).toList();

        List<BoardSector> createdSectors = new ArrayList<>();
        Integer[] temp = {0, 1, 2, 6, 7, 8};
        Collections.shuffle(Arrays.asList(temp));
        Integer[] boardIndexes = {temp[0], temp[1], temp[2], 3, 4, 5, temp[3], temp[4], temp[5]};


        for (int i = 0; i < 9; i++) {
            SectorTemplate templateToInstall = sus.get(i);
            BoardSector newSector = new BoardSector();
            newSector.setMatch(match);
            newSector.setBoardIndex(boardIndexes[i]);
            newSector.setTemplateName(templateToInstall.getName());
            newSector.setFlippable(templateToInstall.isFlippable());
            boardSectorRepository.save(newSector);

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
            boardHexRepository.saveAll(hexEntities);

            newSector.setHexes(hexEntities);
            createdSectors.add(newSector);
        }

        match.setSectors(createdSectors);
        return createdSectors;
    }
    @Transactional(readOnly = true)
    public BoardHex getHexById (int id){
        return boardHexRepository.getById(id);
    }

    @Transactional (readOnly = true)
    public List<BoardHex> getAllHexes(List<Integer> hexList){
        return boardHexRepository.findByIdIn(hexList);
    }
    @Transactional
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
    @Transactional
    public void placeInitalShips(Match match, PlacingDto placingDto, User user) {
        BoardHex hex = boardHexRepository.getById(placingDto.hexes().get(0).getId());
        if (hex.checkOwnerOrEmptyHex(match.getGameplayer(user)) && hex.checkOwnerSector(user, true) && (hex.getLevel() == 1)) {
            hex.placeShips(match.getGameplayer(user), 2);
            boardHexRepository.save(hex);
        } else {
            throw new AccessDeniedException("Not a valid hex selection");
        }
    }

    @Transactional //TODO to be deleted when i find out how to move the tests
    public void placeExpandShips(PlacingDto placingDto, GamePlayer player){
        for (BoardHex hex : placingDto.hexes()) {
            BoardHex hexx = boardHexRepository.getById(hex.getId());
            if (hexx.checkOwnerHex(player) && hexx.isSystemHex()) {
                hexx.placeShips(player, 1);
            } else {
                throw new AccessDeniedException("You may not add ships to this hex");
            }
        }
    }



    @Transactional
    public boolean sustainShips(Match match) {
        List<BoardHex> allHexes = match.getSectors().stream()
            .flatMap(sector -> sector.getHexes().stream())
            .collect(Collectors.toList());

        List<BoardHex> hexesToSave = new ArrayList<>();
        Set<GamePlayer> eliminatedPlayers = new HashSet<>(match.getPlayers());

        for (BoardHex hex : allHexes) {
            int sustainCapacity = 1 + hex.getLevel();

            if (hex.getOwner() != null) {
                eliminatedPlayers.remove(hex.getOwner());
            }

            if (hex.getShips() > sustainCapacity) {
                hex.setShips(sustainCapacity);
                hexesToSave.add(hex);
            }

            if (hex.getShips() > 0 && hex.getOwner() == null) {

                if (hex.getOwner() == null) {
                    hex.setOwner(null);
                }

            }
        }

        boardHexRepository.saveAll(hexesToSave);


        Map<GamePlayer, Long> shipCounts = allHexes.stream()
            .filter(h -> h.getOwner() != null)
            .collect(Collectors.groupingBy(BoardHex::getOwner, Collectors.summingLong(BoardHex::getShips)));

        boolean gameEndsEarly = match.getPlayers().stream()
            .anyMatch(player -> shipCounts.getOrDefault(player, 0L) == 0);

        return gameEndsEarly;
    }


    @Transactional(readOnly = true)
    public int scoreSector(BoardSector sector, GamePlayer player, boolean isFinalScoring) {
        int baseScore = 0;

        for (BoardHex hex : sector.getHexes()) {
            if (hex.getLevel() > 0 && hex.getOwner() != null && hex.getOwner().equals(player)) {
                baseScore += hex.getLevel();
            }
        }

        if (isFinalScoring) {
            return baseScore * 2;
        }

        return baseScore;
    }

}
