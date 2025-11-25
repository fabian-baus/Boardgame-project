package es.us.dp1.lx_yy_25_26.my_game.services;

import es.us.dp1.lx_yy_25_26.my_game.api.dto.ExploreDto;
import es.us.dp1.lx_yy_25_26.my_game.api.dto.PlacingDto;
import es.us.dp1.lx_yy_25_26.my_game.api.dto.SectorDto;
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

        /*SectorTemplate triPrimeTpl = null;
        List<SectorTemplate> otherTemplates = new ArrayList<>();

        for (SectorTemplate t : allTemplates) {
            if ("SECTOR4".equalsIgnoreCase(t.getName())) {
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
        Collections.shuffle(otherTemplates);*/
        // Make all sectors in order for now since flipping is not yet working
        List<SectorTemplate> sus = allTemplates.stream().sorted(Comparator.comparing(SectorTemplate::getName)).toList();

        int randomIndex = 0;
        List<BoardSector> createdSectors = new ArrayList<>();
        //allTemplates.forEach(template -> template.getName());

        Integer[] temp = {0, 1, 2, 6, 7, 8};
        Collections.shuffle(Arrays.asList(temp));
        Integer[] boardIndexes = {temp[0], temp[1], temp[2], 3, 4, 5, temp[3], temp[4], temp[5]};


        for (int i = 0; i < 9; i++) {
            SectorTemplate templateToInstall = sus.get(i);

            /*if (i == 3) {
                templateToInstall = leftMiddleTpl;
            } else if (i == 4) {
                templateToInstall = triPrimeTpl;
            } else if (i == 5) {
                templateToInstall = rightMiddleTpl;
            } else {
                templateToInstall = otherTemplates.get(randomIndex++);
            }*/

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
        if (checkOwnerOrEmptyHex(hex, match.getGameplayer(user)) && checkOwnerSector(hex, user, true) && checkHexLevel(hex)) {
            placeShips(hex, match.getGameplayer(user), 2);
        }
    }
    private boolean checkHexLevel(BoardHex hex) {
        if (hex.getLevel() == 1) {
            return true;
        }
        throw new AccessDeniedException("You can only place Ships on Level 1 Hexes in this round");
    }
    private boolean checkSystemHex(BoardHex hex){
        return (hex.getLevel() != 0);
    }
    private boolean checkOwnerSector (BoardHex hex, User user, boolean isInitialPhase) {
        BoardSector sector = hex.getSector();
        for (BoardHex sectorHex : sector.getHexes()) {
            if (sectorHex.getOwner() == null || (sectorHex.getOwner().getUser().equals(user) && !isInitialPhase)) {
                continue;
            } else {
                throw new AccessDeniedException("You are not allowed to place ships in this sector");
            }
        }
        return true;
    }

    private boolean checkOwnerOrEmptyHex(BoardHex hex, GamePlayer user){
        return (checkOwnerHex(hex, user) || hex.getOwner() == null);
    }

    private boolean checkOwnerHex(BoardHex hex, GamePlayer user) {
        return hex.getOwner() != null && hex.getOwner().equals(user);
    }
    @Transactional
    public void placeExpandShips(Match match, PlacingDto placingDto, User player){
        for (BoardHex hex : placingDto.hexes()) {
            if (checkOwnerOrEmptyHex(hex, match.getGameplayer(player)) && checkSystemHex(hex)) {
                BoardHex hexx = boardHexRepository.getById(hex.getId());
                placeShips(hexx, match.getGameplayer(player), 1);
            } else {
                throw new AccessDeniedException("You may not add ships to this hex");
            }
        }
    }
    @Transactional
    public void placeShips (BoardHex hex, GamePlayer player, int ships) {
        hex.setOwner(player);
        hex.setShips(hex.getShips() + ships);
        hex.setSector(hex.getSector());
        boardHexRepository.save(hex);
    }

    @Transactional
    public void placeExploreShips(ExploreDto movement, GamePlayer player, Match match) {
        //TODO validate that each fleet is only included in one movement per round
        List<BoardHex> boardHexes = orderHexesPath(boardHexRepository.findByIdIn(movement.path()), movement.path());
        BoardHex lastHex = boardHexes.get(boardHexes.size() - 1);
        if (!lastHex.getId().equals(movement.finalHexId())) {
            throw new IllegalArgumentException("The route must end at the specified finalHexId");
        }

        if (isValidPath(boardHexes)) {
            Map<Integer, Integer> states = movement.pathStates();
            int fleetSize = validatePathShipChanges(boardHexes, states, movement.finalHexId());
            if (fleetSize != movement.finalFleetShips() || fleetSize < 0) {
                throw new IllegalStateException("Invalid Fleet movements");
            }
            for (int i = 0; i < boardHexes.size(); i++) {
                BoardHex curHex = boardHexes.get(i);
                int shipsRemainingOnHex = states.getOrDefault(curHex.getId(), 0);
                if (i == 0) {
                    if (!checkOwnerHex(curHex, player)) {
                        throw new AccessDeniedException("You are not the Owner of the starting hex");
                    }
                }
                if (i >= 1 && !checkOwnerOrEmptyHex(curHex, player)) {
                    throw new AccessDeniedException("You may not enter a hex occupied by another player");
                }

                if (curHex.getId().equals(movement.finalHexId())) {
                    shipsRemainingOnHex += movement.finalFleetShips();
                }
                curHex.setShips(shipsRemainingOnHex);
                if (shipsRemainingOnHex > 0) {
                    curHex.setOwner(player);
                } else {
                    if (curHex.getOwner() == null) {
                        curHex.setOwner(null);
                    }
                }
            }
        } else {
            throw new IllegalArgumentException("Hexes in path are not adjacent");
        }
    }

    private int validatePathShipChanges (List<BoardHex> boardHexes, Map<Integer, Integer> states, int finalHexId){
        int fleetSize = 0;
        for (int i = 0; i < boardHexes.size(); i++) {
            BoardHex current = boardHexes.get(i);
            if (!states.containsKey(current.getId())) {
                throw new IllegalArgumentException("Missing hex state for hex on path");
            }
            int shipsRemainingOnHex = states.get(current.getId());
            if (shipsRemainingOnHex < 0) {
                throw new IllegalStateException("Cannot leave negative ships on start hex");
            }
            if (i == 0) {
                if (current.getShips() < shipsRemainingOnHex) {
                    throw new IllegalStateException("cannot add more ships to starting hex");
                }
                fleetSize = current.getShips() - shipsRemainingOnHex;

            } else {
                fleetSize += (current.getShips() - shipsRemainingOnHex);
                if (current.getId() == finalHexId){
                    return fleetSize;
                }
            }
        }
        return fleetSize;
    }
    private List<BoardHex> orderHexesPath(List<BoardHex> boardHexes, List<Integer> route) {
        Map<Integer, BoardHex> hexMap = boardHexes.stream()
            .collect(Collectors.toMap(BoardHex::getId, Function.identity()));
        List<BoardHex> path = new ArrayList<>();
        for (Integer id : route) {
            BoardHex hex = hexMap.get(id);
            if (hex == null) {
                throw new IllegalArgumentException("Invalid hex id " + id);
            }
            path.add(hex);
        }
        return path;
    }
    public boolean isValidPath(List<BoardHex> path) {
        for (int i = 1; i < path.size(); i++) {
            if (!path.get(i - 1).isAdjacent(path.get(i))){
                return false;
            }
        }
        return true;
    }
}



