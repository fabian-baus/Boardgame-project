package es.us.dp1.lx_yy_25_26.my_game.services.rules;

import es.us.dp1.lx_yy_25_26.my_game.api.dto.ExterminateDto;
import es.us.dp1.lx_yy_25_26.my_game.api.dto.InvasionDto;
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
import java.util.Map;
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

    @Override
    public List<ExterminateDto> getLegalActions(Match match, GamePlayer player) {

        // Phase / turn safety (important for UI & bots)
        if (!player.equals(match.getCurrentPlayer())) return List.of();
        if (!CommandType.EXTERMINATE.equals(
                player.getPlan().get(match.getCardIndex()))) {
            return List.of();
        }

        int maxInvasions = match.getCommandSize(CommandType.EXTERMINATE);
        if (maxInvasions <= 0) return List.of();

        List<BoardHex> allHexes = match.getSectors().stream()
            .flatMap(s -> s.getHexes().stream())
            .toList();

        // Source hexes: owned, with ships
        List<BoardHex> sources = allHexes.stream()
            .filter(h -> player.equals(h.getOwner()))
            .filter(h -> h.getShips() > 1) // must leave at least 1 ship
            .toList();

        // Target hexes: enemy-owned
        List<BoardHex> targets = allHexes.stream()
            .filter(h -> h.getOwner() != null)
            .filter(h -> !player.equals(h.getOwner()))
            .filter(h -> h.getShips() > 0)
            .toList();

        List<ExterminateDto> actions = new ArrayList<>();

        // Build single-invasion actions
        for (BoardHex target : targets) {

            Map<Integer, Integer> shipsPerSource = new HashMap<>();

            for (BoardHex src : sources) {
                if (src.isAdjacent(target)) {
                    shipsPerSource.put(src.getId(), 1);
                }
            }

            if (shipsPerSource.isEmpty()) continue;

            InvasionDto invasion = new InvasionDto(
                target.getId(),
                shipsPerSource
            );

            actions.add(
                new ExterminateDto(List.of(invasion))
            );
        }

        return actions;
    }

}
