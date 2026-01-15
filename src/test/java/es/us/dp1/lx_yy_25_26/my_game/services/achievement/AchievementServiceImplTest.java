package es.us.dp1.lx_yy_25_26.my_game.services.achievement;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import es.us.dp1.lx_yy_25_26.my_game.api.dto.UserAchievementDto;
import es.us.dp1.lx_yy_25_26.my_game.repositories.UserAchievementRepository;
import es.us.dp1.lx_yy_25_26.my_game.statistic.Achievement;
import es.us.dp1.lx_yy_25_26.my_game.statistic.AchievementRepository;
import es.us.dp1.lx_yy_25_26.my_game.statistic.Metric;
import es.us.dp1.lx_yy_25_26.my_game.statistic.UserAchievement;
import es.us.dp1.lx_yy_25_26.my_game.user.User;
import es.us.dp1.lx_yy_25_26.my_game.user.UserRepository;

@ExtendWith(MockitoExtension.class)
class AchievementServiceImplTest {

    @Mock
    private AchievementRepository achievementRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private UserAchievementRepository userAchievementRepository;

    @Mock
    private AchievementEvaluatorService evaluator;

    @InjectMocks
    private AchievementServiceImpl achievementService;

    private Achievement achievement1;
    private Achievement achievement2;
    private User user;
    private UserAchievement userAchievement;

    @BeforeEach
    void setup() {
        achievement1 = new Achievement();
        achievement1.setId(1);
        achievement1.setName("First Victory");
        achievement1.setDescription("Win your first game");
        achievement1.setBadgeImage("badge1.png");
        achievement1.setMetric(Metric.VICTORIES);
        achievement1.setThreshold(1.0);

        achievement2 = new Achievement();
        achievement2.setId(2);
        achievement2.setName("Veteran");
        achievement2.setDescription("Play 100 games");
        achievement2.setBadgeImage("badge2.png");
        achievement2.setMetric(Metric.GAMES_PLAYED);
        achievement2.setThreshold(100.0);

        user = new User();
        user.setId(1);
        user.setUsername("player1");

        userAchievement = new UserAchievement();
        userAchievement.setId(1L);
        userAchievement.setUser(user);
        userAchievement.setAchievement(achievement1);
        userAchievement.setUnlocked(true);
        userAchievement.setProgressValue(1L);
        userAchievement.setLastEvaluatedAt(LocalDateTime.now());
        userAchievement.setUnlockedAt(LocalDateTime.now());
    }


    @Test
    @DisplayName("Should return all achievements")
    void shouldReturnAllAchievements() {
        when(achievementRepository.findAll())
            .thenReturn(List.of(achievement1, achievement2));

        Iterable<Achievement> result = achievementService.getAchievements();

        assertThat(result).hasSize(2);
        verify(achievementRepository).findAll();
    }

    @Test
    @DisplayName("Should return empty list when no achievements exist")
    void shouldReturnEmptyListWhenNoAchievements() {
        when(achievementRepository.findAll())
            .thenReturn(List.of());

        Iterable<Achievement> result = achievementService.getAchievements();

        assertThat(result).isEmpty();
        verify(achievementRepository).findAll();
    }

    @Test
    @DisplayName("Should return achievement by ID")
    void shouldReturnAchievementById() {
        when(achievementRepository.findById(1))
            .thenReturn(Optional.of(achievement1));

        Achievement result = achievementService.getById(1);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1);
        assertThat(result.getName()).isEqualTo("First Victory");
        verify(achievementRepository).findById(1);
    }

    @Test
    @DisplayName("Should throw exception when achievement not found by ID")
    void shouldThrowExceptionWhenAchievementNotFound() {
        when(achievementRepository.findById(999))
            .thenReturn(Optional.empty());

        assertThatThrownBy(() -> achievementService.getById(999))
            .isInstanceOf(NoSuchElementException.class);

        verify(achievementRepository).findById(999);
    }


    @Test
    @DisplayName("Should save new achievement")
    void shouldSaveNewAchievement() {
        Achievement newAchievement = new Achievement();
        newAchievement.setName("Marathon");
        newAchievement.setDescription("Play for 50 hours");
        newAchievement.setMetric(Metric.TOTAL_PLAY_TIME);
        newAchievement.setThreshold(50.0);

        when(achievementRepository.save(newAchievement))
            .thenAnswer(inv -> {
                Achievement saved = inv.getArgument(0);
                saved.setId(3);
                return saved;
            });

        Achievement result = achievementService.saveAchievement(newAchievement);

        assertThat(result.getId()).isEqualTo(3);
        assertThat(result.getName()).isEqualTo("Marathon");
        verify(achievementRepository).save(newAchievement);
    }

    @Test
    @DisplayName("Should update existing achievement")
    void shouldUpdateExistingAchievement() {
        achievement1.setThreshold(5.0);

        when(achievementRepository.save(achievement1))
            .thenReturn(achievement1);

        Achievement result = achievementService.saveAchievement(achievement1);

        assertThat(result.getThreshold()).isEqualTo(5.0);
        verify(achievementRepository).save(achievement1);
    }

    @Test
    @DisplayName("Should delete achievement by ID")
    void shouldDeleteAchievementById() {
        achievementService.deleteAchievementById(1);

        verify(achievementRepository).deleteById(1);
    }


    @Test
    @DisplayName("Should return user achievements with evaluation")
    void shouldReturnUserAchievementsWithEvaluation() {
        when(userRepository.findByUsername("player1"))
            .thenReturn(Optional.of(user));
        when(userAchievementRepository.findAllByUser(user))
            .thenReturn(List.of(userAchievement));

        List<UserAchievementDto> result = achievementService.getMyAchievements("player1");

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getAchievementId()).isEqualTo(1);
        assertThat(result.get(0).getName()).isEqualTo("First Victory");
        assertThat(result.get(0).isUnlocked()).isTrue();
        assertThat(result.get(0).getProgressValue()).isEqualTo(1L);

        verify(userRepository).findByUsername("player1");
        verify(evaluator).evaluateForUser(user);
        verify(userAchievementRepository).findAllByUser(user);
    }

    @Test
    @DisplayName("Should return empty list when user has no achievements")
    void shouldReturnEmptyListWhenUserHasNoAchievements() {
        when(userRepository.findByUsername("player1"))
            .thenReturn(Optional.of(user));
        when(userAchievementRepository.findAllByUser(user))
            .thenReturn(List.of());

        List<UserAchievementDto> result = achievementService.getMyAchievements("player1");

        assertThat(result).isEmpty();
        verify(userAchievementRepository).findAllByUser(user);
    }

    @Test
    @DisplayName("Should throw exception when user not found")
    void shouldThrowExceptionWhenUserNotFound() {
        when(userRepository.findByUsername("nonexistent"))
            .thenReturn(Optional.empty());

        assertThatThrownBy(() -> achievementService.getMyAchievements("nonexistent"))
            .isInstanceOf(NoSuchElementException.class);

        verify(userRepository).findByUsername("nonexistent");
        verify(evaluator, never()).evaluateForUser(any());
    }

    @Test
    @DisplayName("Should continue when evaluator throws exception")
    void shouldContinueWhenEvaluatorThrowsException() {
        when(userRepository.findByUsername("player1"))
            .thenReturn(Optional.of(user));
        org.mockito.Mockito.doThrow(new RuntimeException("Evaluation failed"))
            .when(evaluator).evaluateForUser(user);
        when(userAchievementRepository.findAllByUser(user))
            .thenReturn(List.of(userAchievement));

        List<UserAchievementDto> result = achievementService.getMyAchievements("player1");

        assertThat(result).hasSize(1);
        verify(evaluator).evaluateForUser(user);
        verify(userAchievementRepository).findAllByUser(user);
    }

    @Test
    @DisplayName("Should map locked achievement correctly")
    void shouldMapLockedAchievementCorrectly() {
        UserAchievement lockedAchievement = new UserAchievement();
        lockedAchievement.setId(2L);
        lockedAchievement.setUser(user);
        lockedAchievement.setAchievement(achievement2);
        lockedAchievement.setUnlocked(false);
        lockedAchievement.setProgressValue(50L);
        lockedAchievement.setLastEvaluatedAt(LocalDateTime.now());
        lockedAchievement.setUnlockedAt(null);

        when(userRepository.findByUsername("player1"))
            .thenReturn(Optional.of(user));
        when(userAchievementRepository.findAllByUser(user))
            .thenReturn(List.of(lockedAchievement));

        List<UserAchievementDto> result = achievementService.getMyAchievements("player1");

        assertThat(result).hasSize(1);
        assertThat(result.get(0).isUnlocked()).isFalse();
        assertThat(result.get(0).getProgressValue()).isEqualTo(50L);
        assertThat(result.get(0).getUnlockedAt()).isNull();
        assertThat(result.get(0).getThreshold()).isEqualTo(100.0);
    }
}
