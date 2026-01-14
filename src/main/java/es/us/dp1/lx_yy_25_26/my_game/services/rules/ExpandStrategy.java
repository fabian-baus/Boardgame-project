<<<<<<<< HEAD:src/main/java/es/us/dp1/lx_yy_25_26/my_game/services/strategies/ExpandStrategy.java
package es.us.dp1.lx_yy_25_26.my_game.services.strategies;
========
package es.us.dp1.lx_yy_25_26.my_game.services.rules;
>>>>>>>> origin/PYN2175:src/main/java/es/us/dp1/lx_yy_25_26/my_game/services/rules/ExpandStrategy.java

import es.us.dp1.lx_yy_25_26.my_game.api.dto.PlacingDto;
import es.us.dp1.lx_yy_25_26.my_game.entities.BoardHex;
import es.us.dp1.lx_yy_25_26.my_game.entities.GamePlayer;
import es.us.dp1.lx_yy_25_26.my_game.entities.Match;
import es.us.dp1.lx_yy_25_26.my_game.exceptions.AccessDeniedException;
import es.us.dp1.lx_yy_25_26.my_game.model.game.CommandType;
import es.us.dp1.lx_yy_25_26.my_game.services.BoardService;
import es.us.dp1.lx_yy_25_26.my_game.user.User;
<<<<<<<< HEAD:src/main/java/es/us/dp1/lx_yy_25_26/my_game/services/strategies/ExpandStrategy.java
import org.jpatterns.gof.StrategyPattern;
========

>>>>>>>> origin/PYN2175:src/main/java/es/us/dp1/lx_yy_25_26/my_game/services/rules/ExpandStrategy.java
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

import org.springframework.security.crypto.codec.Hex;

@Component
@StrategyPattern.ConcreteStrategy
public class ExpandStrategy implements CommandExecution<PlacingDto> {

        private final BoardService boardService;

        public ExpandStrategy(BoardService boardService) {
            this.boardService = boardService;
        }

        @Override
        public CommandType getCommandType() { return CommandType.EXPAND; }

        private void validate(Match match, GamePlayer player, PlacingDto placing) {
            if (!player.equals(match.getCurrentPlayer())){
                throw new AccessDeniedException("You are not the current player");
            }
            if (!match.isCurrentCommand(CommandType.EXPAND)){
                throw new IllegalArgumentException("You do not have EXPAND selected");
            }
            int expandSize = match.getCommandSize(CommandType.EXPAND);
            if (placing.hexes().size() != expandSize) {
                throw new IllegalStateException("Invalid amount of selected Hexes size");
            }
        }

        @Override
        public boolean executeCommand(Match match, User user, PlacingDto placing) {
            GamePlayer player = match.getGameplayer(user);
            validate(match, player, placing);
            placeExpandShips(placing, player);
            return true;
        }

<<<<<<<< HEAD:src/main/java/es/us/dp1/lx_yy_25_26/my_game/services/strategies/ExpandStrategy.java
        private void placeExpandShips(PlacingDto placingDto, GamePlayer player){
            for (BoardHex hex : placingDto.hexes()) {
                BoardHex hexx = boardService.getHexById(hex.getId());
                if (hexx.checkOwnerHex(player) && hexx.isSystemHex()) {
                    hexx.placeShips(player, 1);
                } else {
                    throw new AccessDeniedException("You may not add ships to this hex");
                }
========
        @Override
        public List<PlacingDto> getLegalActions(Match match, GamePlayer player) {
            List<PlacingDto> actions = new ArrayList<>();

            match.getSectors().forEach(sector -> {
                sector.getHexes().forEach(hex -> {

                    // Rule 1: must own hex
                    if (!player.equals(hex.getOwner())) return;

                    // Rule 2: must have less ships than lvl of hex + 1
                    if (hex.getShips() > hex.getLevel()) return;

                        actions.add(
                            new PlacingDto(List.of(hex))
                        );
                    });
                });
            return actions;
        }

    private void placeExpandShips(PlacingDto placingDto, GamePlayer player){
        for (BoardHex hex : placingDto.hexes()) {
            BoardHex hexx = boardService.getHexById(hex.getId());
            if (hexx.checkOwnerHex(player) && hexx.isSystemHex()) {
                hexx.placeShips(player, 1);
            } else {
                throw new AccessDeniedException("You may not add ships to this hex");
>>>>>>>> origin/PYN2175:src/main/java/es/us/dp1/lx_yy_25_26/my_game/services/rules/ExpandStrategy.java
            }
        }
    }

