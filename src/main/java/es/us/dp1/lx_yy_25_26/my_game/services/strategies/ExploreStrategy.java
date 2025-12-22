package es.us.dp1.lx_yy_25_26.my_game.services.strategies;

import es.us.dp1.lx_yy_25_26.my_game.api.dto.ExploreDto;
import es.us.dp1.lx_yy_25_26.my_game.entities.BoardHex;
import es.us.dp1.lx_yy_25_26.my_game.entities.GamePlayer;
import es.us.dp1.lx_yy_25_26.my_game.entities.Match;
import es.us.dp1.lx_yy_25_26.my_game.exceptions.AccessDeniedException;
import es.us.dp1.lx_yy_25_26.my_game.model.game.CommandType;
import es.us.dp1.lx_yy_25_26.my_game.services.BoardService;
import es.us.dp1.lx_yy_25_26.my_game.user.User;
import org.jpatterns.gof.StrategyPattern;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import static es.us.dp1.lx_yy_25_26.my_game.entities.Match.MAX_FLEET_MOVEMENTS;

@Component
@StrategyPattern.ConcreteStrategy
public class ExploreStrategy implements CommandExecution<ExploreDto> {
    private final BoardService boardService;

    public ExploreStrategy(BoardService boardService) {
        this.boardService = boardService;
    }

    @Override
    public CommandType getCommandType() {
        return CommandType.EXPLORE;
    }
    private void validate(Match match, GamePlayer player, ExploreDto exploreDto) {
        if (!player.equals(match.getCurrentPlayer())){
            throw new AccessDeniedException("You are not the current player");
        }
        if (!match.isCurrentCommand(CommandType.EXPLORE)){
            throw new IllegalArgumentException("You do not have EXPAND selected");
        }
        int exploreCount = match.getCommandSize(CommandType.EXPLORE);
        if (player.getMovesCommited() >= exploreCount){ throw new IllegalStateException("Invalid amount fleet movements"); }
        if (exploreDto.path().size() > MAX_FLEET_MOVEMENTS || exploreDto.pathStates().size() > MAX_FLEET_MOVEMENTS || exploreDto.pathStates().isEmpty() || exploreDto.path().isEmpty()) {throw new IllegalArgumentException("Fleet movement is invalid");}
    }

    @Override
    public boolean executeCommand(Match match, User user, ExploreDto exploreDto) {
        GamePlayer player = match.getGameplayer(user);
        validate(match, player, exploreDto);
        placeExploreShips(exploreDto, player);
        int exploreCount = match.getCommandSize(CommandType.EXPLORE);
        if (player.getMovesCommited() >= (exploreCount - 1)){
            return true;
        }
        player.incrementMovesCommited();
        return false;
        }

    private void placeExploreShips(ExploreDto movement, GamePlayer player) {
        List<BoardHex> boardHexes = orderHexesPath(boardService.getAllHexes(movement.path()), movement.path());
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

}

