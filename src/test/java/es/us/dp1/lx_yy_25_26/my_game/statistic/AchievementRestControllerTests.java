package es.us.dp1.lx_yy_25_26.my_game.statistic;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.http.MediaType;
import org.springframework.security.config.annotation.web.WebSecurityConfigurer;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import com.fasterxml.jackson.databind.ObjectMapper;

import es.us.dp1.lx_yy_25_26.my_game.configuration.SecurityConfiguration;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Owner;

@Epic("Statistics & Achievements Module")
@Feature("Achievement Management API")
@Owner("DP1-Team")
@WebMvcTest(controllers = AchievementRestController.class, 
			excludeFilters = @ComponentScan.Filter(type = FilterType.ASSIGNABLE_TYPE, classes = WebSecurityConfigurer.class), 
			excludeAutoConfiguration = SecurityConfiguration.class)
class AchievementRestControllerTests {

	private static final int TEST_ACHIEVEMENT_ID = 1;
	private static final String BASE_URL = "/api/v1/achievements";

	@SuppressWarnings("unused")
	@Autowired
	private AchievementRestController achievementRestController;

	@SuppressWarnings("removal")
	@MockBean
	private AchievementService achievementService;

	@Autowired
	private ObjectMapper objectMapper;

	@Autowired
	private MockMvc mockMvc;

	private Achievement achievement1;
	private Achievement achievement2;
	private List<Achievement> achievements;

	@BeforeEach
	void setup() {
		achievement1 = new Achievement();
		achievement1.setId(1);
		achievement1.setName("Principiante");
		achievement1.setDescription("Si juegas 5 partidas");
		achievement1.setBadgeImage("https://cdn-icons-png.flaticon.com/512/5243/5243423.png");
		achievement1.setThreshold(10);
		achievement1.setMetric(Metric.GAMES_PLAYED);

		achievement2 = new Achievement();
		achievement2.setId(2);
		achievement2.setName("Explorador");
		achievement2.setDescription("Si juegas 25 partidas");
		achievement2.setBadgeImage("https://cdn-icons-png.flaticon.com/512/603/603855.png");
		achievement2.setThreshold(25);
		achievement2.setMetric(Metric.GAMES_PLAYED);

		achievements = new ArrayList<>();
		achievements.add(achievement1);
		achievements.add(achievement2);
	}

	@Test
	@WithMockUser(username = "admin1", authorities = {"ADMIN"})
	void shouldFindAllAchievements() throws Exception {
		when(achievementService.getAchievements()).thenReturn(achievements);

		mockMvc.perform(get(BASE_URL))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.size()").value(2))
			.andExpect(jsonPath("$[0].id").value(achievement1.getId()))
			.andExpect(jsonPath("$[0].name").value(achievement1.getName()))
			.andExpect(jsonPath("$[1].id").value(achievement2.getId()))
			.andExpect(jsonPath("$[1].name").value(achievement2.getName()));
	}

	@Test
	@WithMockUser(username = "player1", authorities = {"PLAYER"})
	void shouldFindAllAchievementsAsPlayer() throws Exception {
		when(achievementService.getAchievements()).thenReturn(achievements);

		mockMvc.perform(get(BASE_URL))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.size()").value(2));
	}

	@Test
	@WithMockUser(username = "admin1", authorities = {"ADMIN"})
	void shouldFindAchievementById() throws Exception {
		when(achievementService.getById(TEST_ACHIEVEMENT_ID)).thenReturn(achievement1);

		mockMvc.perform(get(BASE_URL + "/{id}", TEST_ACHIEVEMENT_ID))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.id").value(TEST_ACHIEVEMENT_ID))
			.andExpect(jsonPath("$.name").value(achievement1.getName()))
			.andExpect(jsonPath("$.threshold").value(achievement1.getThreshold()))
			.andExpect(jsonPath("$.metric").value(achievement1.getMetric().toString()));
	}

	@Test
	@WithMockUser(username = "admin1", authorities = {"ADMIN"})
	void shouldNotFindAchievementWithInvalidId() throws Exception {
		when(achievementService.getById(999)).thenReturn(null);

		mockMvc.perform(get(BASE_URL + "/{id}", 999))
			.andExpect(status().isNotFound());
	}

	@Test
	@WithMockUser(username = "admin1", authorities = {"ADMIN"})
	void shouldCreateAchievement() throws Exception {
		Achievement newAchievement = new Achievement();
		newAchievement.setName("New Achievement");
		newAchievement.setDescription("New Description with <THRESHOLD>");
		newAchievement.setBadgeImage("https://example.com/badge.png");
		newAchievement.setThreshold(100);
		newAchievement.setMetric(Metric.VICTORIES);

		Achievement savedAchievement = new Achievement();
		savedAchievement.setId(3);
		savedAchievement.setName(newAchievement.getName());
		savedAchievement.setDescription(newAchievement.getDescription());
		savedAchievement.setBadgeImage(newAchievement.getBadgeImage());
		savedAchievement.setThreshold(newAchievement.getThreshold());
		savedAchievement.setMetric(newAchievement.getMetric());

		when(achievementService.saveAchievement(any(Achievement.class))).thenReturn(savedAchievement);

		mockMvc.perform(post(BASE_URL)
				.with(csrf())
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(newAchievement)))
			.andExpect(status().isCreated())
			.andExpect(jsonPath("$.id").value(3))
			.andExpect(jsonPath("$.name").value("New Achievement"))
			.andExpect(jsonPath("$.threshold").value(100));
	}

	@Test
	@WithMockUser(username = "player1", authorities = {"PLAYER"})
	void shouldNotCreateAchievementAsPlayer() throws Exception {
		Achievement newAchievement = new Achievement();
		newAchievement.setName("New Achievement");
		newAchievement.setDescription("New Description");
		newAchievement.setBadgeImage("https://example.com/badge.png");
		newAchievement.setThreshold(100);
		newAchievement.setMetric(Metric.VICTORIES);

		mockMvc.perform(post(BASE_URL)
				.with(csrf())
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(newAchievement)))
			.andExpect(status().isForbidden());
	}

	@Test
	@WithMockUser(username = "admin1", authorities = {"ADMIN"})
	void shouldNotCreateInvalidAchievement() throws Exception {
		Achievement invalidAchievement = new Achievement();
		// Missing required fields (name, description)
		invalidAchievement.setThreshold(10);
		invalidAchievement.setMetric(Metric.GAMES_PLAYED);

		mockMvc.perform(post(BASE_URL)
				.with(csrf())
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(invalidAchievement)))
			.andExpect(status().isBadRequest());
	}

	@Test
	@WithMockUser(username = "admin1", authorities = {"ADMIN"})
	void shouldUpdateAchievement() throws Exception {
		Achievement updatedAchievement = new Achievement();
		updatedAchievement.setId(TEST_ACHIEVEMENT_ID);
		updatedAchievement.setName("Updated Name");
		updatedAchievement.setDescription("Updated Description");
		updatedAchievement.setBadgeImage("https://example.com/updated.png");
		updatedAchievement.setThreshold(50);
		updatedAchievement.setMetric(Metric.VICTORIES);

		when(achievementService.getById(TEST_ACHIEVEMENT_ID)).thenReturn(achievement1);
		when(achievementService.saveAchievement(any(Achievement.class))).thenReturn(updatedAchievement);

		mockMvc.perform(put(BASE_URL + "/{id}", TEST_ACHIEVEMENT_ID)
				.with(csrf())
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(updatedAchievement)))
			.andExpect(status().isNoContent());
	}

	@Test
	@WithMockUser(username = "player1", authorities = {"PLAYER"})
	void shouldNotUpdateAchievementAsPlayer() throws Exception {
		Achievement updatedAchievement = new Achievement();
		updatedAchievement.setId(TEST_ACHIEVEMENT_ID);
		updatedAchievement.setName("Updated Name");
		updatedAchievement.setDescription("Updated Description");
		updatedAchievement.setBadgeImage("https://example.com/updated.png");
		updatedAchievement.setThreshold(50);
		updatedAchievement.setMetric(Metric.VICTORIES);

		mockMvc.perform(put(BASE_URL + "/{id}", TEST_ACHIEVEMENT_ID)
				.with(csrf())
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(updatedAchievement)))
			.andExpect(status().isForbidden());
	}

	@Test
	@WithMockUser(username = "admin1", authorities = {"ADMIN"})
	void shouldNotUpdateWithInconsistentId() throws Exception {
		Achievement updatedAchievement = new Achievement();
		updatedAchievement.setId(999); // Different from URL
		updatedAchievement.setName("Updated Name");
		updatedAchievement.setDescription("Updated Description");
		updatedAchievement.setBadgeImage("https://example.com/updated.png");
		updatedAchievement.setThreshold(50);
		updatedAchievement.setMetric(Metric.VICTORIES);

		when(achievementService.getById(TEST_ACHIEVEMENT_ID)).thenReturn(achievement1);

		mockMvc.perform(put(BASE_URL + "/{id}", TEST_ACHIEVEMENT_ID)
				.with(csrf())
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(updatedAchievement)))
			.andExpect(status().isBadRequest());
	}

	@Test
	@WithMockUser(username = "admin1", authorities = {"ADMIN"})
	void shouldDeleteAchievement() throws Exception {
		when(achievementService.getById(TEST_ACHIEVEMENT_ID)).thenReturn(achievement1);
		doNothing().when(achievementService).deleteAchievementById(TEST_ACHIEVEMENT_ID);

		mockMvc.perform(delete(BASE_URL + "/{id}", TEST_ACHIEVEMENT_ID)
				.with(csrf()))
			.andExpect(status().isNoContent());
	}

	@Test
	@WithMockUser(username = "player1", authorities = {"PLAYER"})
	void shouldNotDeleteAchievementAsPlayer() throws Exception {
		mockMvc.perform(delete(BASE_URL + "/{id}", TEST_ACHIEVEMENT_ID)
				.with(csrf()))
			.andExpect(status().isForbidden());
	}

	@Test
	@WithMockUser(username = "admin1", authorities = {"ADMIN"})
	void shouldNotDeleteNonExistentAchievement() throws Exception {
		when(achievementService.getById(999)).thenReturn(null);

		mockMvc.perform(delete(BASE_URL + "/{id}", 999)
				.with(csrf()))
			.andExpect(status().isNotFound());
	}
}
