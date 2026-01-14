package es.us.dp1.lx_yy_25_26.my_game.services;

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
import es.us.dp1.lx_yy_25_26.my_game.entities.Board;
import org.jpatterns.jee.ModelViewController;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import es.us.dp1.lx_yy_25_26.my_game.services.BoardBuilder;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@ModelViewController.Model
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
    public List<BoardSector> populateStandardLayout(Board board) {

        // This function generates a standard board layout by selecting and placing sector templates in a randomized order.
        // first we retrieve all sector templates.
        List<SectorTemplate> allTemplates = templateService.getAllTemplates();
        List<SectorTemplate> sus = allTemplates.stream().sorted(Comparator.comparing(SectorTemplate::getName)).toList();

        // we generate a list of the sectors to be created.
        List<BoardSector> createdSectors = new ArrayList<>();

        // we interchange the outer sectors randomly
        Integer[] outerSectors = {0, 1, 2, 6, 7, 8};
        Collections.shuffle(Arrays.asList(outerSectors));

        // we interchange the middle sectors randomly
        Integer[] middleSectors = {3, 5};
        Collections.shuffle(Arrays.asList(middleSectors));

        Integer[] boardIndexes = {outerSectors[0], outerSectors[1], outerSectors[2], middleSectors[0], 4, middleSectors[1], outerSectors[3], outerSectors[4], outerSectors[5]};


        for (int i = 0; i < 9; i++) {
            SectorTemplate templateToInstall = sus.get(i);
            BoardSector newSector = new BoardSector();
            newSector.setBoard(board);
            newSector.setBoardIndex(boardIndexes[i]);
            newSector.setTemplateName(templateToInstall.getName());
            newSector.setFlippable(templateToInstall.isFlippable());
            boardSectorRepository.save(newSector);

            List<BoardHex> hexEntities = new ArrayList<>();

            List<SectorTemplate.HexDef> hexesList = new ArrayList<>(templateToInstall.getHexes());
            // preprocess the list and remove unneeded hexes according to the board index
            // sectors with 6 hexes, only left middle removed
            if(newSector.getBoardIndex() == 0 || newSector.getBoardIndex() == 5 || newSector.getBoardIndex() == 6){
                //sectors with 6 hexes
                hexesList.removeIf(hexDef -> (hexDef.getX() == 1 && hexDef.getY() == 0));
            }
            // sectors with 6 hexes, only right middle removed
            if (newSector.getBoardIndex() == 2 || newSector.getBoardIndex() == 3 || newSector.getBoardIndex() == 8){
                hexesList.removeIf(hexDef -> (hexDef.getX() == 1 && hexDef.getY() ==2));
            }
            // sectors with 5 hexes, remove both middle hexes
            if (newSector.getBoardIndex() == 1 || newSector.getBoardIndex() == 7){
                hexesList.removeIf(hexDef -> (hexDef.getX() == 1 && hexDef.getY() == 0) || (hexDef.getX() == 1 && hexDef.getY() ==2));
            }

            for (SectorTemplate.HexDef hexDef : hexesList) {
                BoardHex hexEntity = new BoardHex();
                hexEntity.setSector(newSector);
                // this has to be fixed to the global coordinates and saved to the board, the local coordinates are only for the template and technially not needed
                // ------------------------
                hexEntity.setHexDefX(hexDef.getX());
                hexEntity.setHexDefY(hexDef.getY());
                //---------------------------------
                hexEntity.setHexDefXGlobal(calculateGlobalX(hexDef.getX(), boardIndexes[i]));
                hexEntity.setHexDefYGlobal(calculateGlobalY(hexDef.getY(),hexDef.getX(), boardIndexes[i]));
                //---------------------------------

                hexEntity.setLevel(hexDef.getLevel());
                hexEntity.setShips(0);
                hexEntity.setOwner(null);
                hexEntities.add(hexEntity);
            }
            boardHexRepository.saveAll(hexEntities);

            newSector.setHexes(hexEntities);
            createdSectors.add(newSector);
        }

        board.setSectors(createdSectors);
        return createdSectors;
    }

    public int calculateGlobalX(int localX, int boardIndex) {
        int sectorRow = boardIndex / 3;
        return sectorRow * 3 + localX;
    }

    public int calculateGlobalY(int localY, int localX, int boardIndex) {
        // this logic has to be implemented yet
        int sectorCol = boardIndex % 3;
        int baseY = sectorCol * 4 + localY * 2;
        if (calculateGlobalX(localX, boardIndex) % 2 == 1)
            {baseY = baseY - 1;}
        return baseY;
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

    @Transactional(readOnly = true)
    public List<PlacingDto> getLegalInitialPlacements(Board board, GamePlayer player) {
    
        if (!player.equals(board.getMatch().getCurrentPlayer())) return List.of();
    
        List<BoardHex> allHexes = board.getSectors().stream()
            .flatMap(s -> s.getHexes().stream())
            .toList();
    
        return allHexes.stream()
            .filter(h -> h.getLevel() == 1)
            .filter(h -> h.checkOwnerOrEmptyHex(player))
            .filter(h -> h.checkOwnerSector(player.getUser(), true))
            .map(h -> new PlacingDto(List.of(h)))
            .toList();
    }


    @Transactional
    public void placeExploreShips(ExploreDto movement, GamePlayer player) {
        List<BoardHex> boardHexes = orderHexesPath(boardHexRepository.findByIdIn(movement.path()), movement.path());
        BoardHex lastHex = boardHexes.get(boardHexes.size() - 1);
        if (!lastHex.getId().equals(movement.finalHexId())) {
            throw new IllegalArgumentException("The route must end at the specified finalHexId");
        }

        if (isValidPath(boardHexes)) {
            Map<Integer, Integer> states = movement.pathStates();
            int fleetSize = validatePathShipChanges(boardHexes, states, movement.finalHexId());
            if (fleetSize != movement.finalFleetShips() || fleetSize < 0) {
                throw new IllegalStateException("Invalid Fleet movements " + fleetSize + " vs " + movement.finalFleetShips());
            }
            for (int i = 0; i < boardHexes.size(); i++) {
                BoardHex curHex = boardHexes.get(i);
                int shipsRemainingOnHex = states.getOrDefault(curHex.getId(), 0);
                if (i == 0) {
                    if (!curHex.checkOwnerHex(player)) {
                        throw new AccessDeniedException("You are not the Owner of the starting hex");
                    }
                }
                if (i >= 1 && !curHex.checkOwnerOrEmptyHex(player)) {
                    throw new AccessDeniedException("You may not enter a hex occupied by another player");
                }

                if (curHex.getId().equals(movement.finalHexId())) {
                    shipsRemainingOnHex += movement.finalFleetShips();
                    int newExhaustedCount = curHex.getAlreadyMovedShips() + movement.finalFleetShips();
                    curHex.setAlreadyMovedShips(Math.min(newExhaustedCount, shipsRemainingOnHex));
                } else {
                    if (shipsRemainingOnHex > curHex.getShips()) {
                        int droppedShips = shipsRemainingOnHex - curHex.getShips();
                        curHex.setAlreadyMovedShips(curHex.getAlreadyMovedShips() + droppedShips);
                    }
                    if (curHex.getAlreadyMovedShips() > shipsRemainingOnHex) {
                        curHex.setAlreadyMovedShips(shipsRemainingOnHex);
                    }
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

            int shipsLeaving = current.getShips() - shipsRemainingOnHex;
            if (shipsLeaving > 0) {
                int availableShips = current.getShips() - current.getAlreadyMovedShips();
                if (shipsLeaving > availableShips) {
                    throw new AccessDeniedException("Cannot move exhausted ships");
                }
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

    @Transactional
    public void resolveExterminateInvasions(Match match, GamePlayer attacker, ExterminateDto exterminateDto) {
        if (exterminateDto == null || exterminateDto.invasions() == null || exterminateDto.invasions().isEmpty()) {
            throw new IllegalArgumentException("No invasions provided");
        }
        for (InvasionDto invasion : exterminateDto.invasions()) {
            resolveSingleInvasion(match, attacker, invasion);
        }
    }

    private void resolveSingleInvasion(Match match, GamePlayer attacker, InvasionDto invasion) {

        BoardHex target = boardHexRepository.getById(invasion.targetHexId());
        if (target == null) {
            throw new IllegalArgumentException("Target hex not found");
        }
        if (target.getSector() == null || target.getSector().getBoard().getMatch() == null
            || !target.getSector().getBoard().getMatch().getId().equals(match.getId())) {
            throw new AccessDeniedException("Target hex does not belong to this match");
        }
        if (target.getLevel() <= 0) {
            throw new IllegalArgumentException("Target hex is not a system");
        }
        if (target.getOwner() != null && target.getOwner().equals(attacker)) {
            throw new AccessDeniedException("You cannot invade a system you already control");
        }

        Map<Integer, Integer> attackersByHex = invasion.attackingShipsPerSourceHex();
        if (attackersByHex == null || attackersByHex.isEmpty()) {
            throw new IllegalArgumentException("No attacking ships provided");
        }

        int totalAttack = 0;
        List<BoardHex> sourceHexes = new ArrayList<>();

        for (Map.Entry<Integer, Integer> entry : attackersByHex.entrySet()) {
            Integer sourceHexId = entry.getKey();
            int shipsToSend = entry.getValue();
            if (shipsToSend <= 0) {
                continue;
            }

            BoardHex source = boardHexRepository.getById(sourceHexId);
            if (source == null) {
                throw new IllegalArgumentException("Source hex not found");
            }
            if (source.getSector() == null || source.getSector().getBoard().getMatch() == null
                || !source.getSector().getBoard().getMatch().getId().equals(match.getId())) {
                throw new AccessDeniedException("Source hex does not belong to this match");
            }
            if (source.getOwner() == null || !source.getOwner().equals(attacker)) {
                throw new AccessDeniedException("You do not control one of the attacking hexes");
            }
            if (source.getShips() < shipsToSend) {
                throw new IllegalArgumentException("Not enough ships in one of the attacking hexes");
            }

            source.setShips(source.getShips() - shipsToSend);
            sourceHexes.add(source);
            totalAttack += shipsToSend;
        }

        if (totalAttack == 0) {
            return;
        }

        GamePlayer defenderOwner = target.getOwner();
        int defenderShips = target.getShips();

        if (defenderOwner == null || defenderShips == 0) {
            target.setOwner(attacker);
            target.setShips(totalAttack);
        } else {
            int casualties = Math.min(totalAttack, defenderShips);
            totalAttack -= casualties;
            defenderShips -= casualties;

            if (totalAttack == 0 && defenderShips == 0) {
                target.setOwner(null);
                target.setShips(0);
            } else if (totalAttack > 0) {
                target.setOwner(attacker);
                target.setShips(totalAttack);
            } else {
                target.setOwner(defenderOwner);
                target.setShips(defenderShips);
            }
        }

    }



    @Transactional
    public boolean sustainShips(Board board) {
        List<BoardHex> allHexes = board.getSectors().stream()
            .flatMap(sector -> sector.getHexes().stream())
            .collect(Collectors.toList());

        List<BoardHex> hexesToSave = new ArrayList<>();
        Set<GamePlayer> eliminatedPlayers = new HashSet<>(board.getMatch().getPlayers());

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

        boolean gameEndsEarly = board.getMatch().getPlayers().stream()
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
