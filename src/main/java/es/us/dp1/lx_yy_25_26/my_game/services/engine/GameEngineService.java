package es.us.dp1.lx_yy_25_26.my_game.services.engine;

import es.us.dp1.lx_yy_25_26.my_game.entities.Match;

public class GameEngineService {

    public void progressGame(Match match) {
        // Game progression logic goes here
        // we want to progress the game one step and then revaluate until we reach a player turn
        while (!match.isPlayerTurn()) {
            progressOneStep(match);
    }

    private void progressOneStep(Match match) {
        // Logic to progress the game by one step
        // This could involve handling bot turns, resolving events, etc.
        handleBotTurns(match);
    }

    private void handleBotTurns(Match match) {
        // Logic to handle bot turns
    }
}
