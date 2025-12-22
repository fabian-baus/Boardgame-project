package es.us.dp1.lx_yy_25_26.my_game.services;

import es.us.dp1.lx_yy_25_26.my_game.api.dto.StatisticsResponse;
import es.us.dp1.lx_yy_25_26.my_game.repositories.GamePlayerRepository;
import es.us.dp1.lx_yy_25_26.my_game.user.User;
import es.us.dp1.lx_yy_25_26.my_game.user.UserRepository;
import es.us.dp1.lx_yy_25_26.my_game.user.UserService;
import org.jpatterns.jee.ModelViewController;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@ModelViewController.Model
public class StatisticsService {

    private final MatchService matchService;
    private final UserService userService;
    private final GamePlayerService gamePlayerService;

    @Autowired
    public StatisticsService(MatchService matchService, UserService userService, GamePlayerService gamePlayerService) {
        this.matchService = matchService;
        this.userService = userService;
        this.gamePlayerService = gamePlayerService;
    }

    @Transactional(readOnly = true)
    public StatisticsResponse getPlayerStatistics(int playerId, String username) {
        User user = userService.findUser(username);
        if (user.getId() != playerId) {
            throw new SecurityException("Access denied");
        }
        int totalGamesPlayed = matchService.getCountOfPlayedMatches(playerId);
        int totalGamesWon = gamePlayerService.countUserWinnings(playerId);
        return new StatisticsResponse(totalGamesPlayed, totalGamesWon, ((totalGamesWon * 1.0) / totalGamesPlayed) * 100);
    }
}
