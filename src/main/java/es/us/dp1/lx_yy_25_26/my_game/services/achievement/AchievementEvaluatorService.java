package es.us.dp1.lx_yy_25_26.my_game.services.achievement;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import es.us.dp1.lx_yy_25_26.my_game.repositories.GamePlayerRepository;
import es.us.dp1.lx_yy_25_26.my_game.repositories.MatchRepository;
import es.us.dp1.lx_yy_25_26.my_game.repositories.UserAchievementRepository;
import es.us.dp1.lx_yy_25_26.my_game.statistic.Achievement;
import es.us.dp1.lx_yy_25_26.my_game.statistic.AchievementRepository;
import es.us.dp1.lx_yy_25_26.my_game.statistic.Metric;
import es.us.dp1.lx_yy_25_26.my_game.statistic.UserAchievement;
import es.us.dp1.lx_yy_25_26.my_game.user.User;
import es.us.dp1.lx_yy_25_26.my_game.user.UserRepository;

@Service
public class AchievementEvaluatorService {

    private final AchievementRepository achievementRepository;
    private final UserAchievementRepository userAchievementRepository;
    private final UserRepository userRepository;
    private final MatchRepository matchRepository;
    private final GamePlayerRepository gamePlayerRepository;

    public AchievementEvaluatorService(
            AchievementRepository achievementRepository,
            UserAchievementRepository userAchievementRepository,
            UserRepository userRepository,
            MatchRepository matchRepository,
            GamePlayerRepository gamePlayerRepository) {
        this.achievementRepository = achievementRepository;
        this.userAchievementRepository = userAchievementRepository;
        this.userRepository = userRepository;
        this.matchRepository = matchRepository;
        this.gamePlayerRepository = gamePlayerRepository;
    }

    @Transactional
    public void evaluateForUsername(String username) {
        User user = userRepository.findByUsername(username).orElseThrow();
        evaluateForUser(user);
    }

    @Transactional
    public void evaluateForUser(User user) {
        List<Achievement> achievements = (List<Achievement>) achievementRepository.findAll();

        for (Achievement achievement : achievements) {
            double currentValue = getCurrentMetricValue(user.getId(), achievement.getMetric());
            boolean shouldUnlock = currentValue >= achievement.getThreshold();

            UserAchievement ua = userAchievementRepository
                    .findByUserAndAchievement(user, achievement)
                    .orElseGet(() -> createNewUserAchievement(user, achievement));

            long progress = Math.round(currentValue);
            ua.setProgressValue(Math.max(0L, progress));
            ua.setLastEvaluatedAt(LocalDateTime.now());

            if (shouldUnlock && !Boolean.TRUE.equals(ua.getUnlocked())) {
                ua.setUnlocked(true);
                ua.setUnlockedAt(LocalDateTime.now());
            }

            userAchievementRepository.save(ua);
        }
    }

    private UserAchievement createNewUserAchievement(User user, Achievement achievement) {
        UserAchievement ua = new UserAchievement();
        ua.setUser(user);
        ua.setAchievement(achievement);
        ua.setUnlocked(false);
        ua.setProgressValue(0L);
        ua.setLastEvaluatedAt(LocalDateTime.now());
        return ua;
    }

    private double getCurrentMetricValue(int userId, Metric metric) {
        return switch (metric) {
            case GAMES_PLAYED -> matchRepository.countMatchByUserId(userId);
            case VICTORIES -> gamePlayerRepository.countUserWinnings(userId);
            case TOTAL_PLAY_TIME -> {
                Long seconds = matchRepository.getUserTotalPlayTimeSeconds(userId);
                yield seconds != null ? Math.round(seconds / 3600.0 * 10) / 10.0 : 0.0;
            }
        };
    }
}