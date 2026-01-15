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

        // lazy evaluation -> erzeugt fehlende UserAchievement rows + updated progress
        evaluator.evaluateForUser(user);

        List<UserAchievement> rows = userAchievementRepository.findAllByUser(user);

        List<UserAchievementDto> out = new ArrayList<>();
        for (UserAchievement ua : rows) {
            Achievement a = ua.getAchievement();
            out.add(new UserAchievementDto(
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
        return out;
    }
}