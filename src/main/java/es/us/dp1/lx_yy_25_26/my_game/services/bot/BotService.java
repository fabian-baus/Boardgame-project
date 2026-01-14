package es.us.dp1.lx_yy_25_26.my_game.services.bot;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.hibernate.validator.internal.util.stereotypes.Lazy;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import es.us.dp1.lx_yy_25_26.my_game.api.dto.PlacingDto;
import es.us.dp1.lx_yy_25_26.my_game.api.dto.SectorSelectionDto;
import es.us.dp1.lx_yy_25_26.my_game.entities.GamePlayer;
import es.us.dp1.lx_yy_25_26.my_game.entities.Match;
import es.us.dp1.lx_yy_25_26.my_game.model.game.CommandType;

import es.us.dp1.lx_yy_25_26.my_game.api.dto.ExploreDto;

import java.util.concurrent.ThreadLocalRandom;

import es.us.dp1.lx_yy_25_26.my_game.api.dto.ExterminateDto;
import es.us.dp1.lx_yy_25_26.my_game.services.MatchService;
import es.us.dp1.lx_yy_25_26.my_game.services.rules.ExpandStrategy;
import es.us.dp1.lx_yy_25_26.my_game.services.rules.ExploreStrategy;
import es.us.dp1.lx_yy_25_26.my_game.services.rules.ExterminateStrategy;
import es.us.dp1.lx_yy_25_26.my_game.user.User;
import lombok.RequiredArgsConstructor;
import es.us.dp1.lx_yy_25_26.my_game.services.BoardService;

@Service
@RequiredArgsConstructor
public class BotService {

    private final ExploreStrategy exploreCommand;
    private final ExpandStrategy expandCommand;
    private final ExterminateStrategy exterminateCommand;

    @Autowired
    private final MatchService matchService;
    private final BoardService boardService;
    

    /* ========= ENTRY POINT ========= */

    public void handleBotTurn(Match match, GamePlayer bot) {

        switch (match.getPhase()) {

            case INITIAL_PLACING -> {
                List<PlacingDto> options = boardService.getLegalInitialPlacements(match, bot);

                PlacingDto decision = options.get(ThreadLocalRandom.current().nextInt(options.size()));
                // (Match match, PlacingDto placingDto, User user)
                boardService.placeInitalShips(match, decision, bot.getUser());
            }

            case PLAN -> {
                List<CommandType> decision = new ArrayList<>(List.of(CommandType.EXPAND, CommandType.EXPLORE, CommandType.EXTERMINATE));

                Collections.shuffle(decision);
                // (int matchId, List<CommandType> plan, String username)
                matchService.submitPlan(match.getId(), bot.getUser().getId(), decision);
            }

            case PERFORM_EXPAND -> {
                List<PlacingDto> options = expandCommand.getLegalActions(match, bot);

                PlacingDto decision = options.get(ThreadLocalRandom.current().nextInt(options.size()));
                //(int matchId, T payload, String username, CommandType commandType)
                matchService.executeStrategy(match.getId(), decision, bot.getUser().getUsername(), CommandType.EXPAND);
            }

            case PERFORM_EXPLORE -> {
                List<ExploreDto> options = exploreCommand.getLegalActions(match, bot);

                ExploreDto decision = options.get(ThreadLocalRandom.current().nextInt(options.size()));
                //(int matchId, T payload, String username, CommandType commandType)
                matchService.executeStrategy(match.getId(), decision, bot.getUser().getUsername(), CommandType.EXPLORE);
            }

            case PERFORM_EXTERMINATE -> {
                List<ExterminateDto> options = exterminateCommand.getLegalActions(match, bot);

                ExterminateDto decision = options.get(ThreadLocalRandom.current().nextInt(options.size()));
                //(int matchId, T payload, String username, CommandType commandType)
                matchService.executeStrategy(match.getId(), decision, bot.getUser().getUsername(), CommandType.EXTERMINATE);
            }

            case EXPLOIT_SELECT -> {
                List<SectorSelectionDto> options = matchService.getLegalExploitSelections(match, bot);

                SectorSelectionDto decision = options.get(ThreadLocalRandom.current().nextInt(options.size()));
                //(int matchId, T payload, String username, CommandType commandType)
                matchService.submitSectorSelection(match.getId(), decision, bot.getUser().getUsername());
            }
            // case EXPLOIT_SCORE -> {
            // }

            default -> {
                // LOBBY, EXPLOIT_SUSTAIN, FINISHED
                throw new IllegalStateException("Bot cannot play in phase: " + match.getPhase());
            }
        }
    }

    // Add Methods to make actual decisions here
    
}
