package es.us.dp1.lx_yy_25_26.my_game.services;

import es.us.dp1.lx_yy_25_26.my_game.statistic.AchievementRepository;
import es.us.dp1.lx_yy_25_26.my_game.repositories.UserAchievementRepository;
import es.us.dp1.lx_yy_25_26.my_game.statistic.Achievement;
import es.us.dp1.lx_yy_25_26.my_game.statistic.Metric;
import es.us.dp1.lx_yy_25_26.my_game.user.User;
import es.us.dp1.lx_yy_25_26.my_game.user.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Optional;
import java.time.LocalDateTime;
import java.util.List;
import es.us.dp1.lx_yy_25_26.my_game.statistic.UserAchievement;

@Service
public class AchievementEvaluatorService {

    private final AchievementRepository achievementRepository;
    private final UserAchievementRepository userAchievementRepository;
    private final UserRepository userRepository;
    private final MatchService matchService;

    public AchievementEvaluatorService(
            AchievementRepository achievementRepository,
            UserAchievementRepository userAchievementRepository,
            UserRepository userRepository,
            MatchService matchService) {
        this.achievementRepository = achievementRepository;
        this.userAchievementRepository = userAchievementRepository;
        this.userRepository = userRepository;
        this.matchService = matchService;
    }

    @Transactional
    public void evaluateForUsername(String username) {
        User user = userRepository.findByUsername(username).orElseThrow();
        evaluateForUser(user);
    }

    @Transactional
    public void evaluateForUserId(Integer userId) {
        User user = userRepository.findById(userId).orElseThrow();
        evaluateForUser(user);
    }

    @Transactional
    public void evaluateForUser(User user) {
        List<Achievement> achievements = (List<Achievement>) achievementRepository.findAll();

        for (Achievement a : achievements) {
            long current = computeMetricValue(user, a.getMetric());
            Optional<UserAchievement> uaOpt = userAchievementRepository.findByUserAndAchievement(user, a);

            UserAchievement ua = uaOpt.orElseGet(() -> {
                UserAchievement created = new UserAchievement();
                created.setUser(user);
                created.setAchievement(a);
                created.setUnlocked(false);
                created.setProgressValue(0L);
                created.setLastEvaluatedAt(LocalDateTime.now());
                return created;
            });

            ua.setProgressValue(current);
            ua.setLastEvaluatedAt(LocalDateTime.now());

            if (!Boolean.TRUE.equals(ua.getUnlocked()) && current >= (long) a.getThreshold()) {
                ua.setUnlocked(true);
                ua.setUnlockedAt(LocalDateTime.now());
            }

            userAchievementRepository.save(ua);
        }
    }

    private long computeMetricValue(User user, Metric metric) {
        if (metric == null)
            return 0L;

        return switch (metric) {
            case GAMES_PLAYED -> matchService.getCountOfPlayedMatches(user.getId());
            case VICTORIES -> 0L;
            case TOTAL_PLAY_TIME -> 0L;
        };
    }
}