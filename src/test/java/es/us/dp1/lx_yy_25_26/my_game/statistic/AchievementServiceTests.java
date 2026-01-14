package es.us.dp1.lx_yy_25_26.my_game.statistic;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Owner;

@Epic("Statistics & Achievements Module")
@Feature("Achievement Management")
@Owner("DP1-Team")
@SpringBootTest
@AutoConfigureTestDatabase
class AchievementServiceTests {

	@Autowired
	private AchievementService achievementService;

	@Test
	void shouldFindAllAchievements() {
		List<Achievement> achievements = achievementService.getAchievements();
		assertNotNull(achievements);
	}

	@Test
	void shouldFindAchievementById() {
		Achievement achievement = achievementService.getById(1);
		assertNotNull(achievement);
		assertEquals("Principiante", achievement.getName());
	}

	@Test
	void shouldNotFindAchievementByInvalidId() {
		Achievement achievement = achievementService.getById(999);
		assertNull(achievement);
	}

	@Test
	void shouldFindAchievementByName() {
		Achievement achievement = achievementService.getAchievementByName("Principiante");
		assertNotNull(achievement);
		assertEquals("Principiante", achievement.getName());
	}

	@Test
	@Transactional
	void shouldCreateNewAchievement() {
		Achievement newAchievement = new Achievement();
		newAchievement.setName("Test Achievement");
		newAchievement.setDescription("Test Description with <THRESHOLD> value");
		newAchievement.setBadgeImage("https://example.com/badge.png");
		newAchievement.setThreshold(50);
		newAchievement.setMetric(Metric.GAMES_PLAYED);

		Achievement savedAchievement = achievementService.saveAchievement(newAchievement);
		assertNotNull(savedAchievement);
		assertNotNull(savedAchievement.getId());
		assertEquals("Test Achievement", savedAchievement.getName());
		assertEquals(50, savedAchievement.getThreshold());
		assertEquals(Metric.GAMES_PLAYED, savedAchievement.getMetric());
	}

	@Test
	@Transactional
	void shouldUpdateExistingAchievement() {
		Achievement achievement = achievementService.getById(1);
		assertNotNull(achievement);
		
		String originalName = achievement.getName();
		achievement.setThreshold(100);
		
		Achievement updatedAchievement = achievementService.saveAchievement(achievement);
		assertEquals(originalName, updatedAchievement.getName());
		assertEquals(100, updatedAchievement.getThreshold());
	}

	@Test
	@Transactional
	void shouldDeleteAchievement() {
		Achievement newAchievement = new Achievement();
		newAchievement.setName("To Delete");
		newAchievement.setDescription("This will be deleted");
		newAchievement.setBadgeImage("https://example.com/badge.png");
		newAchievement.setThreshold(10);
		newAchievement.setMetric(Metric.VICTORIES);

		Achievement savedAchievement = achievementService.saveAchievement(newAchievement);
		Integer id = savedAchievement.getId();
		
		achievementService.deleteAchievementById(id);
		Achievement deletedAchievement = achievementService.getById(id);
		assertNull(deletedAchievement);
	}

	@Test
	void shouldGetActualDescription() {
		Achievement achievement = achievementService.getById(1);
		assertNotNull(achievement);
		
		String actualDescription = achievement.getActualDescription();
		assertNotNull(actualDescription);
		// Should replace <THRESHOLD> with actual threshold value
		assertEquals(achievement.getDescription().replace("<THRESHOLD>", String.valueOf(achievement.getThreshold())), 
					 actualDescription);
	}
}
