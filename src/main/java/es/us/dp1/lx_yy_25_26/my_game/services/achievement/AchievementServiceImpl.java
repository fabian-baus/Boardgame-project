package es.us.dp1.lx_yy_25_26.my_game.services.achievement;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import es.us.dp1.lx_yy_25_26.my_game.api.dto.UserAchievementDto;
import es.us.dp1.lx_yy_25_26.my_game.repositories.UserAchievementRepository;
import es.us.dp1.lx_yy_25_26.my_game.statistic.Achievement;
import es.us.dp1.lx_yy_25_26.my_game.statistic.AchievementRepository;
import es.us.dp1.lx_yy_25_26.my_game.statistic.UserAchievement;
import es.us.dp1.lx_yy_25_26.my_game.user.User;
import es.us.dp1.lx_yy_25_26.my_game.user.UserRepository;

@Service
public class AchievementServiceImpl implements AchievementService {

    private final AchievementRepository achievementRepository;
    private final UserRepository userRepository;
    private final UserAchievementRepository userAchievementRepository;
    private final AchievementEvaluatorService evaluator;

    public AchievementServiceImpl(
            AchievementRepository achievementRepository,
            UserRepository userRepository,
            UserAchievementRepository userAchievementRepository,
            AchievementEvaluatorService evaluator) {
        this.achievementRepository = achievementRepository;
        this.userRepository = userRepository;
        this.userAchievementRepository = userAchievementRepository;
        this.evaluator = evaluator;
    }

    @Override
    public Iterable<Achievement> getAchievements() {
        return achievementRepository.findAll();
    }

    @Override
    public Achievement getById(int id) {
        return achievementRepository.findById(id).orElseThrow();
    }

    @Override
    public Achievement saveAchievement(Achievement achievement) {
        return achievementRepository.save(achievement);
    }

    @Override
    public void deleteAchievementById(int id) {
        achievementRepository.deleteById(id);
    }

    @Override
    @Transactional
    public List<UserAchievementDto> getMyAchievements(String username) {
        User user = userRepository.findByUsername(username).orElseThrow();

        try {
            evaluator.evaluateForUser(user);
        } catch (Exception e) {
            // Log error but continue - return existing achievements even if evaluation fails
        }

        List<UserAchievement> userAchievements = userAchievementRepository.findAllByUser(user);

        List<UserAchievementDto> result = new ArrayList<>();
        for (UserAchievement ua : userAchievements) {
            Achievement a = ua.getAchievement();
            result.add(new UserAchievementDto(
                    a.getId(),
                    a.getName(),
                    a.getDescription(),
                    a.getBadgeImage(),
                    a.getMetric(),
                    a.getThreshold(),
                    ua.getProgressValue(),
                    Boolean.TRUE.equals(ua.getUnlocked()),
                    ua.getUnlockedAt()
            ));
        }
        return result;
    }
}