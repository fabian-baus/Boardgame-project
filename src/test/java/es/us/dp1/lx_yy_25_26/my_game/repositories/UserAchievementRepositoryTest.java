package es.us.dp1.lx_yy_25_26.my_game.repositories;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.TestPropertySource;

import es.us.dp1.lx_yy_25_26.my_game.statistic.Achievement;
import es.us.dp1.lx_yy_25_26.my_game.statistic.Metric;
import es.us.dp1.lx_yy_25_26.my_game.statistic.UserAchievement;
import es.us.dp1.lx_yy_25_26.my_game.user.Authorities;
import es.us.dp1.lx_yy_25_26.my_game.user.User;

@DataJpaTest
@TestPropertySource(properties = "spring.sql.init.mode=never")
class UserAchievementRepositoryTest {

    @Autowired
    private UserAchievementRepository userAchievementRepository;

    @Autowired
    private TestEntityManager entityManager;

    private User user1;
    private User user2;
    private Achievement achievement1;
    private Achievement achievement2;

    @BeforeEach
    void setup() {
        // Create authority
        Authorities playerAuth = new Authorities();
        playerAuth.setAuthority("PLAYER");
        entityManager.persistAndFlush(playerAuth);

        // Create users
        user1 = new User();
        user1.setUsername("player1");
        user1.setPassword("password");
        user1.setAuthority(playerAuth);
        entityManager.persist(user1);

        user2 = new User();
        user2.setUsername("player2");
        user2.setPassword("password");
        user2.setAuthority(playerAuth);
        entityManager.persist(user2);

        // Create achievements
        achievement1 = new Achievement();
        achievement1.setName("First Victory");
        achievement1.setDescription("Win your first game");
        achievement1.setBadgeImage("badge1.png");
        achievement1.setMetric(Metric.VICTORIES);
        achievement1.setThreshold(1.0);
        entityManager.persist(achievement1);

        achievement2 = new Achievement();
        achievement2.setName("Veteran");
        achievement2.setDescription("Play 100 games");
        achievement2.setBadgeImage("badge2.png");
        achievement2.setMetric(Metric.GAMES_PLAYED);
        achievement2.setThreshold(100.0);
        entityManager.persist(achievement2);

        entityManager.flush();
    }

    // ---------- findAllByUser ----------

    @Test
    @DisplayName("Should find all achievements for a user")
    void shouldFindAllAchievementsForUser() {
        UserAchievement ua1 = new UserAchievement();
        ua1.setUser(user1);
        ua1.setAchievement(achievement1);
        ua1.setUnlocked(true);
        ua1.setProgressValue(1L);
        ua1.setLastEvaluatedAt(LocalDateTime.now());
        ua1.setUnlockedAt(LocalDateTime.now());
        entityManager.persist(ua1);

        UserAchievement ua2 = new UserAchievement();
        ua2.setUser(user1);
        ua2.setAchievement(achievement2);
        ua2.setUnlocked(false);
        ua2.setProgressValue(50L);
        ua2.setLastEvaluatedAt(LocalDateTime.now());
        entityManager.persist(ua2);

        entityManager.flush();

        List<UserAchievement> results = userAchievementRepository.findAllByUser(user1);

        assertThat(results).hasSize(2);
        assertThat(results).extracting(UserAchievement::getAchievement)
            .containsExactlyInAnyOrder(achievement1, achievement2);
    }

    @Test
    @DisplayName("Should return empty list when user has no achievements")
    void shouldReturnEmptyListWhenUserHasNoAchievements() {
        List<UserAchievement> results = userAchievementRepository.findAllByUser(user1);

        assertThat(results).isEmpty();
    }

    @Test
    @DisplayName("Should only return achievements for specified user")
    void shouldOnlyReturnAchievementsForSpecifiedUser() {
        UserAchievement ua1 = new UserAchievement();
        ua1.setUser(user1);
        ua1.setAchievement(achievement1);
        ua1.setUnlocked(true);
        ua1.setProgressValue(1L);
        ua1.setLastEvaluatedAt(LocalDateTime.now());
        ua1.setUnlockedAt(LocalDateTime.now());
        entityManager.persist(ua1);

        UserAchievement ua2 = new UserAchievement();
        ua2.setUser(user2);
        ua2.setAchievement(achievement1);
        ua2.setUnlocked(false);
        ua2.setProgressValue(0L);
        ua2.setLastEvaluatedAt(LocalDateTime.now());
        entityManager.persist(ua2);

        entityManager.flush();

        List<UserAchievement> results = userAchievementRepository.findAllByUser(user1);

        assertThat(results).hasSize(1);
        assertThat(results.get(0).getUser()).isEqualTo(user1);
    }

    // ---------- findByUserAndAchievement ----------

    @Test
    @DisplayName("Should find user achievement by user and achievement")
    void shouldFindUserAchievementByUserAndAchievement() {
        UserAchievement ua = new UserAchievement();
        ua.setUser(user1);
        ua.setAchievement(achievement1);
        ua.setUnlocked(true);
        ua.setProgressValue(1L);
        ua.setLastEvaluatedAt(LocalDateTime.now());
        ua.setUnlockedAt(LocalDateTime.now());
        entityManager.persist(ua);
        entityManager.flush();

        Optional<UserAchievement> result = userAchievementRepository
            .findByUserAndAchievement(user1, achievement1);

        assertThat(result).isPresent();
        assertThat(result.get().getUser()).isEqualTo(user1);
        assertThat(result.get().getAchievement()).isEqualTo(achievement1);
        assertThat(result.get().getUnlocked()).isTrue();
    }

    @Test
    @DisplayName("Should return empty when no matching user achievement")
    void shouldReturnEmptyWhenNoMatchingUserAchievement() {
        Optional<UserAchievement> result = userAchievementRepository
            .findByUserAndAchievement(user1, achievement1);

        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("Should return empty when wrong user")
    void shouldReturnEmptyWhenWrongUser() {
        UserAchievement ua = new UserAchievement();
        ua.setUser(user1);
        ua.setAchievement(achievement1);
        ua.setUnlocked(true);
        ua.setProgressValue(1L);
        ua.setLastEvaluatedAt(LocalDateTime.now());
        ua.setUnlockedAt(LocalDateTime.now());
        entityManager.persist(ua);
        entityManager.flush();

        Optional<UserAchievement> result = userAchievementRepository
            .findByUserAndAchievement(user2, achievement1);

        assertThat(result).isEmpty();
    }

    // ---------- existsByUserAndAchievement ----------

    @Test
    @DisplayName("Should return true when user achievement exists")
    void shouldReturnTrueWhenUserAchievementExists() {
        UserAchievement ua = new UserAchievement();
        ua.setUser(user1);
        ua.setAchievement(achievement1);
        ua.setUnlocked(false);
        ua.setProgressValue(0L);
        ua.setLastEvaluatedAt(LocalDateTime.now());
        entityManager.persist(ua);
        entityManager.flush();

        boolean exists = userAchievementRepository
            .existsByUserAndAchievement(user1, achievement1);

        assertThat(exists).isTrue();
    }

    @Test
    @DisplayName("Should return false when user achievement does not exist")
    void shouldReturnFalseWhenUserAchievementDoesNotExist() {
        boolean exists = userAchievementRepository
            .existsByUserAndAchievement(user1, achievement1);

        assertThat(exists).isFalse();
    }

    @Test
    @DisplayName("Should return false for wrong user")
    void shouldReturnFalseForWrongUser() {
        UserAchievement ua = new UserAchievement();
        ua.setUser(user1);
        ua.setAchievement(achievement1);
        ua.setUnlocked(false);
        ua.setProgressValue(0L);
        ua.setLastEvaluatedAt(LocalDateTime.now());
        entityManager.persist(ua);
        entityManager.flush();

        boolean exists = userAchievementRepository
            .existsByUserAndAchievement(user2, achievement1);

        assertThat(exists).isFalse();
    }

    // ---------- Data integrity ----------

    @Test
    @DisplayName("Should maintain unique constraint for user and achievement")
    void shouldMaintainUniqueConstraintForUserAndAchievement() {
        UserAchievement ua1 = new UserAchievement();
        ua1.setUser(user1);
        ua1.setAchievement(achievement1);
        ua1.setUnlocked(false);
        ua1.setProgressValue(0L);
        ua1.setLastEvaluatedAt(LocalDateTime.now());
        entityManager.persist(ua1);
        entityManager.flush();

        // Attempting to create duplicate should fail
        UserAchievement ua2 = new UserAchievement();
        ua2.setUser(user1);
        ua2.setAchievement(achievement1);
        ua2.setUnlocked(false);
        ua2.setProgressValue(0L);
        ua2.setLastEvaluatedAt(LocalDateTime.now());

        try {
            entityManager.persist(ua2);
            entityManager.flush();
            assertThat(false).as("Expected constraint violation").isTrue();
        } catch (Exception e) {
            // Expected - unique constraint violation
            assertThat(e).isNotNull();
        }
    }

    @Test
    @DisplayName("Should allow same achievement for different users")
    void shouldAllowSameAchievementForDifferentUsers() {
        UserAchievement ua1 = new UserAchievement();
        ua1.setUser(user1);
        ua1.setAchievement(achievement1);
        ua1.setUnlocked(true);
        ua1.setProgressValue(1L);
        ua1.setLastEvaluatedAt(LocalDateTime.now());
        ua1.setUnlockedAt(LocalDateTime.now());
        entityManager.persist(ua1);

        UserAchievement ua2 = new UserAchievement();
        ua2.setUser(user2);
        ua2.setAchievement(achievement1);
        ua2.setUnlocked(false);
        ua2.setProgressValue(0L);
        ua2.setLastEvaluatedAt(LocalDateTime.now());
        entityManager.persist(ua2);

        entityManager.flush();

        List<UserAchievement> user1Achievements = userAchievementRepository.findAllByUser(user1);
        List<UserAchievement> user2Achievements = userAchievementRepository.findAllByUser(user2);

        assertThat(user1Achievements).hasSize(1);
        assertThat(user2Achievements).hasSize(1);
    }

    @Test
    @DisplayName("Should update progress value correctly")
    void shouldUpdateProgressValueCorrectly() {
        UserAchievement ua = new UserAchievement();
        ua.setUser(user1);
        ua.setAchievement(achievement2);
        ua.setUnlocked(false);
        ua.setProgressValue(50L);
        ua.setLastEvaluatedAt(LocalDateTime.now());
        entityManager.persist(ua);
        entityManager.flush();

        ua.setProgressValue(75L);
        ua.setLastEvaluatedAt(LocalDateTime.now());
        userAchievementRepository.save(ua);
        entityManager.flush();
        entityManager.clear();

        Optional<UserAchievement> updated = userAchievementRepository
            .findByUserAndAchievement(user1, achievement2);

        assertThat(updated).isPresent();
        assertThat(updated.get().getProgressValue()).isEqualTo(75L);
    }
}
