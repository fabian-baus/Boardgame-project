package es.us.dp1.lx_yy_25_26.my_game.services;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import es.us.dp1.lx_yy_25_26.my_game.entities.GamePlayer;
import es.us.dp1.lx_yy_25_26.my_game.entities.Match;
import es.us.dp1.lx_yy_25_26.my_game.model.game.CommandType;

@Service
public class BotService {

    private void generatePlanIfNeeded(Match match, GamePlayer botPlayer) {
        // check if the botPlayer has already submitted a plan
        if (botPlayer.getPlan() == null || botPlayer.getPlan().isEmpty()) {
            // generate a random plan for the bot
            List<CommandType> botCommands = generateBotPlan(match, botPlayer);
            botPlayer.setPlan(botCommands);
            // save the updated botPlayer with the new plan
            // Assuming there's a GamePlayerRepository to handle database operations
            // gamePlayerRepository.save(botPlayer);
        }
    }

    private List<CommandType> generateBotPlan(Match match, GamePlayer botPlayer) {
        // Simple random plan generation logic
        List<CommandType> botCommands = new ArrayList<>();
        CommandType[] allCommands = CommandType.values();
        for (int i = 0; i < Match.COMMAND_COUNT; i++) {
            int randomIndex = (int) (Math.random() * allCommands.length);
            botCommands.add(allCommands[randomIndex]);
        }
        return botCommands;
    }

 // The following function is supposed to act as an entry point to make the bots act if they are the current player.
 // Therefore we always call the bot function in case we detect that the current player is a bot.
    public void handleBotTurn(Match match, GamePlayer botPlayer) {
    // sfirst we need to check for the state of the game to then decide which bot function to call. depending on the phase of the game we call the functions who then actually take the actions.
    // It is supposed to be in a switch case format checking all types of phases defined in the respective enum.
    // each phase just calls their function. We have a function to handle all the phases, passing the bot player as a parameter.
    // public enum GamePhase { LOBBY, INITIAL_PLACING, PLAN, PERFORM_EXPAND, PERFORM_EXPLORE, PERFORM_EXTERMINATE, EXPLOIT_SUSTAIN, EXPLOIT_SELECT, EXPLOIT_SCORE, FINISHED }
        switch (match.getPhase()) {
            case PLAN:
                generatePlanIfNeeded(match, botPlayer);
                break;
            // Other phases can be handled here as needed
            default:
                // No action for other phases for now
                break;
        }
    }

}
