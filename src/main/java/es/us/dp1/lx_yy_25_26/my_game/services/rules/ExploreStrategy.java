package es.us.dp1.lx_yy_25_26.my_game.services.rules;

import es.us.dp1.lx_yy_25_26.my_game.api.dto.ExploreDto;
import es.us.dp1.lx_yy_25_26.my_game.entities.BoardHex;
import es.us.dp1.lx_yy_25_26.my_game.entities.GamePlayer;
import es.us.dp1.lx_yy_25_26.my_game.entities.Match;
import es.us.dp1.lx_yy_25_26.my_game.exceptions.AccessDeniedException;
import es.us.dp1.lx_yy_25_26.my_game.model.game.CommandType;
import es.us.dp1.lx_yy_25_26.my_game.services.BoardService;
import es.us.dp1.lx_yy_25_26.my_game.user.User;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static es.us.dp1.lx_yy_25_26.my_game.entities.Match.MAX_FLEET_MOVEMENTS;

@Component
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
        if (!(CommandType.EXPLORE).equals(player.getPlan().get(match.getCardIndex()))){
            throw new IllegalArgumentException("You do not have EXPAND selected");
        }
        int exploreCount = match.getCommandSize(CommandType.EXPLORE);
        if (player.getExploreMovesCommited() >= exploreCount){ throw new IllegalStateException("Invalid amount fleet movements"); }
        if (exploreDto.path().size() > MAX_FLEET_MOVEMENTS || exploreDto.pathStates().size() > MAX_FLEET_MOVEMENTS || exploreDto.pathStates().isEmpty() || exploreDto.path().isEmpty()) {throw new IllegalArgumentException("Fleet movement is invalid");}
    }

    @Override
    public boolean execute(Match match, User user, ExploreDto exploreDto) {
        GamePlayer player = match.getGameplayer(user);
        validate(match, player, exploreDto);
        boardService.placeExploreShips(exploreDto, player);
        int exploreCount = match.getCommandSize(CommandType.EXPLORE);
        if (player.getExploreMovesCommited() >= (exploreCount - 1)){
            return true;
        }
        player.incrementExploreMovesCommited();
        return false;
        }

        @Override
        public List<ExploreDto> getLegalActions(Match match, GamePlayer player) {
        
            if (player.getExploreMovesCommited() >= Match.MAX_FLEET_MOVEMENTS) {
                return List.of();
            }
        
            List<ExploreDto> actions = new ArrayList<>();
        
            List<BoardHex> allHexes = match.getSectors().stream()
                .flatMap(s -> s.getHexes().stream())
                .toList();
        
            // Start from every owned hex
            for (BoardHex start : allHexes) {
                if (!player.equals(start.getOwner())) continue;
                if (start.getShips() < 2) continue;
            
                ArrayList<Integer> path = new ArrayList<>();
                path.add(start.getId());
            
                HashMap<Integer, Integer> pathStates = new HashMap<>();
                pathStates.put(start.getId(), start.getShips());
            
                dfsExplore(
                    match,
                    player,
                    start,
                    start.getShips(),
                    path,
                    pathStates,
                    actions,
                    0
                );
            }
        
            return actions;
        }

                private void dfsExplore(
            Match match,
            GamePlayer player,
            BoardHex current,
            int shipsLeft,
            ArrayList<Integer> path,
            HashMap<Integer, Integer> pathStates,
            List<ExploreDto> actions,
            int depth
        ) {
            if (depth >= Match.MAX_FLEET_MOVEMENTS) return;
        
            for (BoardHex next : current.getAdjacentHexes(match)) {
            
                // Rule checks
                if (next.getOwner() != null) continue;
                if (path.contains(next.getId())) continue;
                if (shipsLeft <= 1) continue;
            
                int movingShips = shipsLeft - 1; // example rule
                int remainingShips = 1;
            
                // Clone state (IMPORTANT)
                ArrayList<Integer> newPath = new ArrayList<>(path);
                newPath.add(next.getId());
            
                HashMap<Integer, Integer> newStates = new HashMap<>(pathStates);
                newStates.put(current.getId(), remainingShips);
                newStates.put(next.getId(), movingShips);
            
                // Leaf action
                actions.add(
                    new ExploreDto(
                        next.getId(),
                        movingShips,
                        newStates,
                        newPath
                    )
                );
            
                // Recurse
                dfsExplore(
                    match,
                    player,
                    next,
                    movingShips,
                    newPath,
                    newStates,
                    actions,
                    depth + 1
                );
            }
        }



    }

