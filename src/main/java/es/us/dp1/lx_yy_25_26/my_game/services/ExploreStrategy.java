package es.us.dp1.lx_yy_25_26.my_game.services;

import es.us.dp1.lx_yy_25_26.my_game.api.dto.ExploreDto;
import es.us.dp1.lx_yy_25_26.my_game.entities.GamePlayer;
import es.us.dp1.lx_yy_25_26.my_game.entities.Match;
import es.us.dp1.lx_yy_25_26.my_game.exceptions.AccessDeniedException;
import es.us.dp1.lx_yy_25_26.my_game.model.game.CommandType;
import es.us.dp1.lx_yy_25_26.my_game.user.User;
import org.springframework.stereotype.Component;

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
    }

