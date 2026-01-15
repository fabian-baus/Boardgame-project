package es.us.dp1.lx_yy_25_26.my_game.services.achievement;

import java.util.List;

import es.us.dp1.lx_yy_25_26.my_game.api.dto.UserAchievementDto;
import es.us.dp1.lx_yy_25_26.my_game.statistic.Achievement;

public interface AchievementService {

    // Admin
    Iterable<Achievement> getAchievements();
    Achievement getById(int id);
    Achievement saveAchievement(Achievement achievement);
    void deleteAchievementById(int id);

    // Player
    List<UserAchievementDto> getMyAchievements(String username);
}