package es.us.dp1.lx_yy_25_26.my_game.services.achievement;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import es.us.dp1.lx_yy_25_26.my_game.repositories.GamePlayerRepository;
import es.us.dp1.lx_yy_25_26.my_game.repositories.MatchRepository;
import es.us.dp1.lx_yy_25_26.my_game.repositories.UserAchievementRepository;
import es.us.dp1.lx_yy_25_26.my_game.statistic.Achievement;
import es.us.dp1.lx_yy_25_26.my_game.statistic.AchievementRepository;
import es.us.dp1.lx_yy_25_26.my_game.statistic.Metric;
import es.us.dp1.lx_yy_25_26.my_game.statistic.UserAchievement;
import es.us.dp1.lx_yy_25_26.my_game.user.User;
import es.us.dp1.lx_yy_25_26.my_game.user.UserRepository;

@ExtendWith(MockitoExtension.class)
class AchievementEvaluatorServiceTest {

    @Mock
    private AchievementRepository achievementRepository;

    @Mock
    private UserAchievementRepository userAchievementRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private MatchRepository matchRepository;

    @Mock
    private GamePlayerRepository gamePlayerRepository;

    @InjectMocks
    private AchievementEvaluatorService evaluatorService;

    private User user;
    private Achievement gamesPlayedAchievement;
    private Achievement victoriesAchievement;
    private Achievement playTimeAchievement;

    @BeforeEach
    void setup() {
        user = new User();
        user.setId(1);
        user.setUsername("player1");

        gamesPlayedAchievement = new Achievement();
        gamesPlayedAchievement.setId(1);
        gamesPlayedAchievement.setName("Beginner");
        gamesPlayedAchievement.setDescription("Play 10 games");
        gamesPlayedAchievement.setMetric(Metric.GAMES_PLAYED);
        gamesPlayedAchievement.setThreshold(10.0);

        victoriesAchievement = new Achievement();
        victoriesAchievement.setId(2);
        victoriesAchievement.setName("Winner");
        victoriesAchievement.setDescription("Win 5 games");
        victoriesAchievement.setMetric(Metric.VICTORIES);
        victoriesAchievement.setThreshold(5.0);

        playTimeAchievement = new Achievement();
        playTimeAchievement.setId(3);
        playTimeAchievement.setName("Time Master");
        playTimeAchievement.setDescription("Play for 10 hours");
        playTimeAchievement.setMetric(Metric.TOTAL_PLAY_TIME);
        playTimeAchievement.setThreshold(10.0);
    }


    @Test
    @DisplayName("Should evaluate achievements for username")
    void shouldEvaluateForUsername() {
        when(userRepository.findByUsername("player1"))
            .thenReturn(Optional.of(user));
        when(achievementRepository.findAll())
            .thenReturn(List.of());

        evaluatorService.evaluateForUsername("player1");

        verify(userRepository).findByUsername("player1");
        verify(achievementRepository).findAll();
    }

    @Test
    @DisplayName("Should throw exception when user not found by username")
    void shouldThrowExceptionWhenUserNotFoundByUsername() {
        when(userRepository.findByUsername("nonexistent"))
            .thenReturn(Optional.empty());

        assertThatThrownBy(() -> evaluatorService.evaluateForUsername("nonexistent"))
            .isInstanceOf(NoSuchElementException.class);

        verify(userRepository).findByUsername("nonexistent");
    }


    @Test
    @DisplayName("Should unlock achievement when threshold met for GAMES_PLAYED")
    void shouldUnlockAchievementWhenThresholdMetForGamesPlayed() {
        when(achievementRepository.findAll())
            .thenReturn(List.of(gamesPlayedAchievement));
        when(matchRepository.countMatchByUserId(1))
            .thenReturn(15);
        when(userAchievementRepository.findByUserAndAchievement(user, gamesPlayedAchievement))
            .thenReturn(Optional.empty());
        when(userAchievementRepository.save(any(UserAchievement.class)))
            .thenAnswer(inv -> inv.getArgument(0));

        evaluatorService.evaluateForUser(user);

        ArgumentCaptor<UserAchievement> captor = ArgumentCaptor.forClass(UserAchievement.class);
        verify(userAchievementRepository).save(captor.capture());

        UserAchievement saved = captor.getValue();
        assertThat(saved.getUnlocked()).isTrue();
        assertThat(saved.getProgressValue()).isEqualTo(15L);
        assertThat(saved.getUnlockedAt()).isNotNull();
    }

    @Test
    @DisplayName("Should not unlock achievement when threshold not met for GAMES_PLAYED")
    void shouldNotUnlockAchievementWhenThresholdNotMetForGamesPlayed() {
        when(achievementRepository.findAll())
            .thenReturn(List.of(gamesPlayedAchievement));
        when(matchRepository.countMatchByUserId(1))
            .thenReturn(5);
        when(userAchievementRepository.findByUserAndAchievement(user, gamesPlayedAchievement))
            .thenReturn(Optional.empty());
        when(userAchievementRepository.save(any(UserAchievement.class)))
            .thenAnswer(inv -> inv.getArgument(0));

        evaluatorService.evaluateForUser(user);

        ArgumentCaptor<UserAchievement> captor = ArgumentCaptor.forClass(UserAchievement.class);
        verify(userAchievementRepository).save(captor.capture());

        UserAchievement saved = captor.getValue();
        assertThat(saved.getUnlocked()).isFalse();
        assertThat(saved.getProgressValue()).isEqualTo(5L);
        assertThat(saved.getUnlockedAt()).isNull();
    }


    @Test
    @DisplayName("Should unlock achievement when threshold met for VICTORIES")
    void shouldUnlockAchievementWhenThresholdMetForVictories() {
        when(achievementRepository.findAll())
            .thenReturn(List.of(victoriesAchievement));
        when(gamePlayerRepository.countUserWinnings(1))
            .thenReturn(10);
        when(userAchievementRepository.findByUserAndAchievement(user, victoriesAchievement))
            .thenReturn(Optional.empty());
        when(userAchievementRepository.save(any(UserAchievement.class)))
            .thenAnswer(inv -> inv.getArgument(0));

        evaluatorService.evaluateForUser(user);

        ArgumentCaptor<UserAchievement> captor = ArgumentCaptor.forClass(UserAchievement.class);
        verify(userAchievementRepository).save(captor.capture());

        UserAchievement saved = captor.getValue();
        assertThat(saved.getUnlocked()).isTrue();
        assertThat(saved.getProgressValue()).isEqualTo(10L);
    }


    @Test
    @DisplayName("Should unlock achievement when threshold met for TOTAL_PLAY_TIME")
    void shouldUnlockAchievementWhenThresholdMetForPlayTime() {
        when(achievementRepository.findAll())
            .thenReturn(List.of(playTimeAchievement));
        when(matchRepository.getUserTotalPlayTimeSeconds(1))
            .thenReturn(36000L);
        when(userAchievementRepository.findByUserAndAchievement(user, playTimeAchievement))
            .thenReturn(Optional.empty());
        when(userAchievementRepository.save(any(UserAchievement.class)))
            .thenAnswer(inv -> inv.getArgument(0));

        evaluatorService.evaluateForUser(user);

        ArgumentCaptor<UserAchievement> captor = ArgumentCaptor.forClass(UserAchievement.class);
        verify(userAchievementRepository).save(captor.capture());

        UserAchievement saved = captor.getValue();
        assertThat(saved.getUnlocked()).isTrue();
        assertThat(saved.getProgressValue()).isEqualTo(10L);
    }

    @Test
    @DisplayName("Should handle null play time")
    void shouldHandleNullPlayTime() {
        when(achievementRepository.findAll())
            .thenReturn(List.of(playTimeAchievement));
        when(matchRepository.getUserTotalPlayTimeSeconds(1))
            .thenReturn(null);
        when(userAchievementRepository.findByUserAndAchievement(user, playTimeAchievement))
            .thenReturn(Optional.empty());
        when(userAchievementRepository.save(any(UserAchievement.class)))
            .thenAnswer(inv -> inv.getArgument(0));

        evaluatorService.evaluateForUser(user);

        ArgumentCaptor<UserAchievement> captor = ArgumentCaptor.forClass(UserAchievement.class);
        verify(userAchievementRepository).save(captor.capture());

        UserAchievement saved = captor.getValue();
        assertThat(saved.getProgressValue()).isEqualTo(0L);
        assertThat(saved.getUnlocked()).isFalse();
    }


    @Test
    @DisplayName("Should update existing UserAchievement when progressing")
    void shouldUpdateExistingUserAchievementWhenProgressing() {
        UserAchievement existing = new UserAchievement();
        existing.setUser(user);
        existing.setAchievement(gamesPlayedAchievement);
        existing.setUnlocked(false);
        existing.setProgressValue(5L);

        when(achievementRepository.findAll())
            .thenReturn(List.of(gamesPlayedAchievement));
        when(matchRepository.countMatchByUserId(1))
            .thenReturn(8);
        when(userAchievementRepository.findByUserAndAchievement(user, gamesPlayedAchievement))
            .thenReturn(Optional.of(existing));
        when(userAchievementRepository.save(any(UserAchievement.class)))
            .thenAnswer(inv -> inv.getArgument(0));

        evaluatorService.evaluateForUser(user);

        verify(userAchievementRepository).save(existing);
        assertThat(existing.getProgressValue()).isEqualTo(8L);
        assertThat(existing.getUnlocked()).isFalse();
        assertThat(existing.getLastEvaluatedAt()).isNotNull();
    }

    @Test
    @DisplayName("Should not unlock again if already unlocked")
    void shouldNotUnlockAgainIfAlreadyUnlocked() {
        UserAchievement existing = new UserAchievement();
        existing.setUser(user);
        existing.setAchievement(gamesPlayedAchievement);
        existing.setUnlocked(true);
        existing.setProgressValue(10L);

        when(achievementRepository.findAll())
            .thenReturn(List.of(gamesPlayedAchievement));
        when(matchRepository.countMatchByUserId(1))
            .thenReturn(15);
        when(userAchievementRepository.findByUserAndAchievement(user, gamesPlayedAchievement))
            .thenReturn(Optional.of(existing));
        when(userAchievementRepository.save(any(UserAchievement.class)))
            .thenAnswer(inv -> inv.getArgument(0));

        evaluatorService.evaluateForUser(user);

        verify(userAchievementRepository).save(existing);
        assertThat(existing.getProgressValue()).isEqualTo(15L);
        assertThat(existing.getUnlocked()).isTrue();
    }

    @Test
    @DisplayName("Should handle negative progress value gracefully")
    void shouldHandleNegativeProgressValueGracefully() {
        when(achievementRepository.findAll())
            .thenReturn(List.of(gamesPlayedAchievement));
        when(matchRepository.countMatchByUserId(1))
            .thenReturn(-5); // Simulate negative value
        when(userAchievementRepository.findByUserAndAchievement(user, gamesPlayedAchievement))
            .thenReturn(Optional.empty());
        when(userAchievementRepository.save(any(UserAchievement.class)))
            .thenAnswer(inv -> inv.getArgument(0));

        evaluatorService.evaluateForUser(user);

        ArgumentCaptor<UserAchievement> captor = ArgumentCaptor.forClass(UserAchievement.class);
        verify(userAchievementRepository).save(captor.capture());

        UserAchievement saved = captor.getValue();
        // Should be clamped to 0
        assertThat(saved.getProgressValue()).isEqualTo(0L);
    }

    @Test
    @DisplayName("Should evaluate multiple achievements in one call")
    void shouldEvaluateMultipleAchievementsInOneCall() {
        when(achievementRepository.findAll())
            .thenReturn(List.of(gamesPlayedAchievement, victoriesAchievement, playTimeAchievement));
        when(matchRepository.countMatchByUserId(1))
            .thenReturn(20);
        when(gamePlayerRepository.countUserWinnings(1))
            .thenReturn(3);
        when(matchRepository.getUserTotalPlayTimeSeconds(1))
            .thenReturn(18000L); // 5 hours
        when(userAchievementRepository.findByUserAndAchievement(any(), any()))
            .thenReturn(Optional.empty());
        when(userAchievementRepository.save(any(UserAchievement.class)))
            .thenAnswer(inv -> inv.getArgument(0));

        evaluatorService.evaluateForUser(user);

        verify(userAchievementRepository, times(3)).save(any(UserAchievement.class));
        verify(matchRepository).countMatchByUserId(1);
        verify(gamePlayerRepository).countUserWinnings(1);
        verify(matchRepository).getUserTotalPlayTimeSeconds(1);
    }
}
