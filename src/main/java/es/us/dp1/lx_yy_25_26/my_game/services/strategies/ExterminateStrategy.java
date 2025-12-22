package es.us.dp1.lx_yy_25_26.my_game.services.strategies;

import es.us.dp1.lx_yy_25_26.my_game.api.dto.ExterminateDto;
import es.us.dp1.lx_yy_25_26.my_game.api.dto.InvasionDto;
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

@Component
@StrategyPattern.ConcreteStrategy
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
            match.isCurrentCommand(CommandType.EXTERMINATE);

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
    public boolean executeCommand(Match match, User user, ExterminateDto exterminateDto) {
        GamePlayer player = match.getGameplayer(user);
        validate(match, exterminateDto, player);
        resolveExterminateInvasions(match, player, exterminateDto);
        int exploreCount = match.getCommandSize(CommandType.EXTERMINATE);
        if (player.getMovesCommited() >= (exploreCount - 1)){
            return true;
        }
        player.incrementMovesCommited();
        return false;
    }

    private void resolveExterminateInvasions(Match match, GamePlayer attacker, ExterminateDto exterminateDto) {
        if (exterminateDto == null || exterminateDto.invasions() == null || exterminateDto.invasions().isEmpty()) {
            throw new IllegalArgumentException("No invasions provided");
        }
        for (InvasionDto invasion : exterminateDto.invasions()) {
            resolveSingleInvasion(match, attacker, invasion);
        }
    }

    private void resolveSingleInvasion(Match match, GamePlayer attacker, InvasionDto invasion) {

        BoardHex target = boardService.getHexById(invasion.targetHexId());
        if (target == null) {
            throw new IllegalArgumentException("Target hex not found");
        }
        if (target.getSector() == null || target.getSector().getMatch() == null
            || !target.getSector().getMatch().getId().equals(match.getId())) {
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

            BoardHex source = boardService.getHexById(sourceHexId);
            if (source == null) {
                throw new IllegalArgumentException("Source hex not found");
            }
            if (source.getSector() == null || source.getSector().getMatch() == null
                || !source.getSector().getMatch().getId().equals(match.getId())) {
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
}
