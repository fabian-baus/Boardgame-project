package es.us.dp1.lx_yy_25_26.my_game.states;

import es.us.dp1.lx_yy_25_26.my_game.api.dto.PlacingDto;
import es.us.dp1.lx_yy_25_26.my_game.api.dto.SectorSelectionDto;
import es.us.dp1.lx_yy_25_26.my_game.entities.Match;
import es.us.dp1.lx_yy_25_26.my_game.model.game.CommandType;
import es.us.dp1.lx_yy_25_26.my_game.model.game.GamePhase;
import es.us.dp1.lx_yy_25_26.my_game.services.BoardService;
import es.us.dp1.lx_yy_25_26.my_game.services.strategies.CommandExecution;
import es.us.dp1.lx_yy_25_26.my_game.user.User;

import java.util.List;
import java.util.Map;

public abstract class MatchState {

    protected void throwInvalidAction() {
        throw new IllegalStateException("Action not allowed in phase: " + getPhase());
    }

    public GamePhase getPhase (){
        return null;
    }
    public void join(Match match, User user, String password) { throwInvalidAction(); }
    public void leave(Match match, User user) { throwInvalidAction(); }
    public void removePlayer(Match match, User toBeRemoved, User removingUser){ throwInvalidAction(); }
    public Match startMatch(Match match, String username, BoardService boardService) { throwInvalidAction(); return null;}
    public Match submitInitialPlacement(Match match, PlacingDto placing, User user, BoardService boardService) { throwInvalidAction(); return null;}
    public void submitPlan(Match match, int playerId, List<CommandType> commands) { throwInvalidAction(); }
    public <T> void executeCommand(Match match, User user, T payload, CommandType type, Map<CommandType, CommandExecution> strategies, BoardService boardService) { throwInvalidAction(); }
    public void skipTurn(Match match, User user) { throwInvalidAction(); }
    public boolean processSustain(Match match, BoardService boardService) { throwInvalidAction();return false; }
    public void submitSectorSelection(Match match, SectorSelectionDto selectionDto, User user) { throwInvalidAction(); }
    public boolean processScoreAndNextRound(Match match, User user, BoardService boardService) { throwInvalidAction(); return false;}
}
