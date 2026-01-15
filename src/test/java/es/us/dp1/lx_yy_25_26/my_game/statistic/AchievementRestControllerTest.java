package es.us.dp1.lx_yy_25_26.my_game.statistic;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDateTime;
import java.util.List;
import java.util.NoSuchElementException;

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

import es.us.dp1.lx_yy_25_26.my_game.api.dto.UserAchievementDto;
import es.us.dp1.lx_yy_25_26.my_game.configuration.SecurityConfiguration;
import es.us.dp1.lx_yy_25_26.my_game.services.achievement.AchievementService;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Owner;


@Epic("Achievements Module")
@Feature("Achievements Management")
@Owner("DP1-team")
@WebMvcTest(controllers = AchievementRestController.class, 
    excludeFilters = @ComponentScan.Filter(type = FilterType.ASSIGNABLE_TYPE, classes = WebSecurityConfigurer.class), 
    excludeAutoConfiguration = SecurityConfiguration.class)
class AchievementRestControllerTest {

    private static final String BASE_URL = "/api/v1/achievements";
    private static final int TEST_ACHIEVEMENT_ID = 1;

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AchievementService achievementService;

    @Autowired
    private ObjectMapper objectMapper;

    private Achievement achievement1;
    private Achievement achievement2;
    private UserAchievementDto userAchievementDto;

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

        userAchievementDto = new UserAchievementDto(
            1, "First Victory", "Win your first game", "badge1.png",
            Metric.VICTORIES, 1.0, 1L, true, LocalDateTime.now()
        );
    }


    @Test
    @WithMockUser(username = "player1", authorities = {"PLAYER"})
    void shouldGetMyAchievementsAsPlayer() throws Exception {
        when(achievementService.getMyAchievements("player1"))
            .thenReturn(List.of(userAchievementDto));

        mockMvc.perform(get(BASE_URL + "/me"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.size()").value(1))
            .andExpect(jsonPath("$[0].achievementId").value(1))
            .andExpect(jsonPath("$[0].name").value("First Victory"))
            .andExpect(jsonPath("$[0].unlocked").value(true));

        verify(achievementService).getMyAchievements("player1");
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"ADMIN"})
    void shouldGetMyAchievementsAsAdmin() throws Exception {
        when(achievementService.getMyAchievements("admin"))
            .thenReturn(List.of(userAchievementDto));

        mockMvc.perform(get(BASE_URL + "/me"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.size()").value(1));

        verify(achievementService).getMyAchievements("admin");
    }

    @Test
    void shouldReturn401WhenNotAuthenticatedForMe() throws Exception {
        mockMvc.perform(get(BASE_URL + "/me"))
            .andExpect(status().isUnauthorized());
    }


    @Test
    @WithMockUser(username = "admin", authorities = {"ADMIN"})
    void shouldFindAllAchievementsAsAdmin() throws Exception {
        when(achievementService.getAchievements())
            .thenReturn(List.of(achievement1, achievement2));

        mockMvc.perform(get(BASE_URL))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.size()").value(2))
            .andExpect(jsonPath("$[0].id").value(1))
            .andExpect(jsonPath("$[0].name").value("First Victory"))
            .andExpect(jsonPath("$[1].id").value(2))
            .andExpect(jsonPath("$[1].name").value("Veteran"));

        verify(achievementService).getAchievements();
    }


    @Test
    void shouldReturn401WhenNotAuthenticatedForGetAll() throws Exception {
        mockMvc.perform(get(BASE_URL))
            .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"ADMIN"})
    void shouldGetAchievementByIdAsAdmin() throws Exception {
        when(achievementService.getById(TEST_ACHIEVEMENT_ID))
            .thenReturn(achievement1);

        mockMvc.perform(get(BASE_URL + "/{id}", TEST_ACHIEVEMENT_ID))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(1))
            .andExpect(jsonPath("$.name").value("First Victory"))
            .andExpect(jsonPath("$.metric").value("VICTORIES"))
            .andExpect(jsonPath("$.threshold").value(1.0));

        verify(achievementService).getById(TEST_ACHIEVEMENT_ID);
    }


    @Test
    @WithMockUser(username = "admin", authorities = {"ADMIN"})
    void shouldCreateAchievementAsAdmin() throws Exception {
        Achievement newAchievement = new Achievement();
        newAchievement.setName("Marathon");
        newAchievement.setDescription("Play for 50 hours");
        newAchievement.setBadgeImage("badge3.png");
        newAchievement.setMetric(Metric.TOTAL_PLAY_TIME);
        newAchievement.setThreshold(50.0);

        Achievement savedAchievement = new Achievement();
        savedAchievement.setId(3);
        savedAchievement.setName("Marathon");
        savedAchievement.setDescription("Play for 50 hours");
        savedAchievement.setBadgeImage("badge3.png");
        savedAchievement.setMetric(Metric.TOTAL_PLAY_TIME);
        savedAchievement.setThreshold(50.0);

        when(achievementService.saveAchievement(any(Achievement.class)))
            .thenReturn(savedAchievement);

        mockMvc.perform(post(BASE_URL)
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(newAchievement)))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.id").value(3))
            .andExpect(jsonPath("$.name").value("Marathon"));

        verify(achievementService).saveAchievement(any(Achievement.class));
    }


    @Test
    @WithMockUser(username = "admin", authorities = {"ADMIN"})
    void shouldUpdateAchievementAsAdmin() throws Exception {
        Achievement updatedAchievement = new Achievement();
        updatedAchievement.setId(TEST_ACHIEVEMENT_ID);
        updatedAchievement.setName("Updated Name");
        updatedAchievement.setDescription("Updated description");
        updatedAchievement.setBadgeImage("updated.png");
        updatedAchievement.setMetric(Metric.VICTORIES);
        updatedAchievement.setThreshold(5.0);

        when(achievementService.getById(TEST_ACHIEVEMENT_ID))
            .thenReturn(achievement1);
        when(achievementService.saveAchievement(any(Achievement.class)))
            .thenReturn(updatedAchievement);

        mockMvc.perform(put(BASE_URL + "/{id}", TEST_ACHIEVEMENT_ID)
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updatedAchievement)))
            .andExpect(status().isNoContent());

        verify(achievementService).getById(TEST_ACHIEVEMENT_ID);
        verify(achievementService).saveAchievement(any(Achievement.class));
    }


    @Test
    @WithMockUser(username = "admin", authorities = {"ADMIN"})
    void shouldDeleteAchievementAsAdmin() throws Exception {
        when(achievementService.getById(TEST_ACHIEVEMENT_ID))
            .thenReturn(achievement1);
        doNothing().when(achievementService).deleteAchievementById(TEST_ACHIEVEMENT_ID);

        mockMvc.perform(delete(BASE_URL + "/{id}", TEST_ACHIEVEMENT_ID)
                .with(csrf()))
            .andExpect(status().isNoContent());

        verify(achievementService).getById(TEST_ACHIEVEMENT_ID);
        verify(achievementService).deleteAchievementById(TEST_ACHIEVEMENT_ID);
    }

}
