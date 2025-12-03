package es.us.dp1.lx_yy_25_26.my_game.services;

import es.us.dp1.lx_yy_25_26.my_game.api.dto.ExterminateDto;
import es.us.dp1.lx_yy_25_26.my_game.entities.GamePlayer;
import es.us.dp1.lx_yy_25_26.my_game.entities.Match;
import es.us.dp1.lx_yy_25_26.my_game.exceptions.AccessDeniedException;
import es.us.dp1.lx_yy_25_26.my_game.model.game.CommandType;
import es.us.dp1.lx_yy_25_26.my_game.user.User;
import org.springframework.stereotype.Component;

@Component
public class ExterminateStrategy implements CommandExecution<ExterminateDto> {
    private final BoardService boardService;
    public ExterminateStrategy(BoardService boardService) {
        this.boardService = boardService;
    }
    @Override
    public CommandType getCommandType() {
        return CommandType.EXTERMINATE;
    }
    private void validate(Match match, ExterminateDto exterminateDto, GamePlayer player) {
        if (player == null) {
            throw new IllegalStateException("Player not in match");
        }
        boolean isCurrentPlayer = player.equals(match.getCurrentPlayer());
        boolean hasExterminateCard =
            CommandType.EXTERMINATE.equals(player.getPlan().get(match.getCardIndex()));

        if (!isCurrentPlayer || !hasExterminateCard) {
            throw new AccessDeniedException("Game is not in EXTERMINATE phase for this player");
        }
        int exterminateCount = match.getCommandSize(CommandType.EXTERMINATE);
        if (exterminateDto == null || exterminateDto.invasions() == null || exterminateDto.invasions().isEmpty()) {
            throw new IllegalArgumentException("No invasions provided");
        }
        if (exterminateDto.invasions().size() > exterminateCount) {
            throw new IllegalStateException("Too many invasions for this command");
        }
    }

    @Override
    public boolean execute(Match match, User user, ExterminateDto exterminateDto) {
        GamePlayer player = match.getGameplayer(user);
        validate(match, exterminateDto, player);
        boardService.resolveExterminateInvasions(match, player, exterminateDto);
        return true; //Not correct since i would need to count aswell
    }
}
