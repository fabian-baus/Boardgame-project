package es.us.dp1.lx_yy_25_26.my_game.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import es.us.dp1.lx_yy_25_26.my_game.api.dto.*;
import es.us.dp1.lx_yy_25_26.my_game.configuration.SecurityConfiguration;
import es.us.dp1.lx_yy_25_26.my_game.entities.BoardHex;
import es.us.dp1.lx_yy_25_26.my_game.model.game.CommandType;
import es.us.dp1.lx_yy_25_26.my_game.model.game.GamePhase;
import es.us.dp1.lx_yy_25_26.my_game.services.MatchService;
import es.us.dp1.lx_yy_25_26.my_game.user.UserService;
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

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(
    controllers = GameController.class,
    excludeAutoConfiguration = SecurityConfiguration.class
)
class GameControllerTests {

    private static final int TEST_MATCH_ID = 100;
    private static final String TEST_USERNAME = "player1";

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private MatchService matchService;

    @MockBean
    private UserService userService;

    @Autowired
    private ObjectMapper objectMapper;

    private MatchDto validMatchDto;

    @BeforeEach
    void setup() {
        validMatchDto = new MatchDto(
            TEST_MATCH_ID,
            GamePhase.PLAN,
            1,
            0,
            12345,
            List.of("player1", "player2"),
            Map.of("player1", 10, "player2", 15)
        );
        reset(matchService, userService);
    }

    @Test
    @WithMockUser(username = TEST_USERNAME)
    void testGetMatch() throws Exception {
        when(matchService.get(TEST_MATCH_ID)).thenReturn(validMatchDto);

        mockMvc.perform(get("/api/v1/matches/{matchId}", TEST_MATCH_ID))
            .andExpect(status().isOk());

        verify(matchService).get(TEST_MATCH_ID);
    }

    @Test
    @WithMockUser(username = TEST_USERNAME)
    void testSubmitPlan() throws Exception {
        PlanRequest planRequest = new PlanRequest(
            1,
            List.of(CommandType.EXPAND, CommandType.EXPLORE, CommandType.EXTERMINATE)
        );

        when(matchService.submitPlan(TEST_MATCH_ID, 1, planRequest.commands()))
            .thenReturn(validMatchDto);

        mockMvc.perform(post("/api/v1/matches/{matchId}/plan", TEST_MATCH_ID)
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(planRequest)))
            .andExpect(status().isOk());

        verify(matchService).submitPlan(TEST_MATCH_ID, 1, planRequest.commands());
    }

    @Test
    @WithMockUser(username = TEST_USERNAME)
    void testSubmitInvalidPlan() throws Exception {
        PlanRequest planRequest = new PlanRequest(
            1,
            List.of(CommandType.EXPAND, CommandType.EXPLORE)
        );

        when(matchService.submitPlan(TEST_MATCH_ID, 1, planRequest.commands()))
            .thenReturn(validMatchDto);

        mockMvc.perform(post("/api/v1/matches/{matchId}/plan", TEST_MATCH_ID)
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(planRequest)))
            .andExpect(status().isBadRequest());

        verify(matchService, never()).submitPlan(TEST_MATCH_ID, 1, planRequest.commands());
    }

    @Test
    @WithMockUser(username = TEST_USERNAME)
    void testSubmitPlacing() throws Exception {
        PlacingDto placingDto = new PlacingDto(new ArrayList<BoardHex>());

        when(matchService.submitInitialPlacement(TEST_MATCH_ID, placingDto, TEST_USERNAME))
            .thenReturn(validMatchDto);

        mockMvc.perform(post("/api/v1/matches/{matchId}/placing", TEST_MATCH_ID)
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(placingDto)))
            .andExpect(status().isOk());

        verify(matchService).submitInitialPlacement(TEST_MATCH_ID, placingDto, TEST_USERNAME);
    }

    @Test
    @WithMockUser(username = TEST_USERNAME)
    void testPerformExpand() throws Exception {
        PlacingDto placingDto = new PlacingDto(new ArrayList<>());

        when(matchService.executeStrategy(
            TEST_MATCH_ID,
            placingDto,
            TEST_USERNAME,
            CommandType.EXPAND)
        ).thenReturn(validMatchDto);

        mockMvc.perform(post("/api/v1/matches/{matchId}/perform/expand", TEST_MATCH_ID)
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(placingDto)))
            .andExpect(status().isOk());

        verify(matchService).executeStrategy(
            TEST_MATCH_ID,
            placingDto,
            TEST_USERNAME,
            CommandType.EXPAND
        );
    }

    @Test
    @WithMockUser(username = TEST_USERNAME)
    void testPerformExplore() throws Exception {
        ExploreDto exploreDto = new ExploreDto(
            99,
            5,
            new HashMap<>(Map.of(1, 10)),
            new ArrayList<>(List.of(1, 2, 3))
        );

        when(matchService.executeStrategy(
            TEST_MATCH_ID,
            exploreDto,
            TEST_USERNAME,
            CommandType.EXPLORE)
        ).thenReturn(validMatchDto);

        mockMvc.perform(post("/api/v1/matches/{matchId}/perform/explore", TEST_MATCH_ID)
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(exploreDto)))
            .andExpect(status().isOk());

        verify(matchService).executeStrategy(
            TEST_MATCH_ID,
            exploreDto,
            TEST_USERNAME,
            CommandType.EXPLORE
        );
    }

    @Test
    @WithMockUser(username = TEST_USERNAME)
    void testPerformExterminate() throws Exception {
        ExterminateDto exterminateDto = new ExterminateDto(
            List.of(new InvasionDto(50, Map.of(10, 5)))
        );

        when(matchService.executeStrategy(
            TEST_MATCH_ID,
            exterminateDto,
            TEST_USERNAME,
            CommandType.EXTERMINATE)
        ).thenReturn(validMatchDto);

        mockMvc.perform(post("/api/v1/matches/{matchId}/perform/exterminate", TEST_MATCH_ID)
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(exterminateDto)))
            .andExpect(status().isOk());

        verify(matchService).executeStrategy(
            TEST_MATCH_ID,
            exterminateDto,
            TEST_USERNAME,
            CommandType.EXTERMINATE
        );
    }

    @Test
    @WithMockUser(username = TEST_USERNAME)
    void testSkipExterminateStep() throws Exception {
        when(matchService.skipPerformStep(TEST_MATCH_ID, TEST_USERNAME))
            .thenReturn(validMatchDto);

        mockMvc.perform(post("/api/v1/matches/{matchId}/perform/skip/exterminate", TEST_MATCH_ID)
                .with(csrf()))
            .andExpect(status().isOk());

        verify(matchService).skipPerformStep(TEST_MATCH_ID, TEST_USERNAME);
    }

    @Test
    @WithMockUser(username = TEST_USERNAME)
    void testSkipExploreStep() throws Exception {
        when(matchService.skipPerformStep(TEST_MATCH_ID, TEST_USERNAME))
            .thenReturn(validMatchDto);

        mockMvc.perform(post("/api/v1/matches/{matchId}/perform/skip/explore", TEST_MATCH_ID)
                .with(csrf()))
            .andExpect(status().isOk());

        verify(matchService).skipPerformStep(TEST_MATCH_ID, TEST_USERNAME);
    }

    @Test
    @WithMockUser(username = TEST_USERNAME)
    void testProcessSustain() throws Exception {
        when(matchService.processSustain(TEST_MATCH_ID))
            .thenReturn(validMatchDto);

        mockMvc.perform(post("/api/v1/matches/{matchId}/exploit/sustain", TEST_MATCH_ID)
                .with(csrf()))
            .andExpect(status().isOk());

        verify(matchService).processSustain(TEST_MATCH_ID);
    }

    @Test
    @WithMockUser(username = TEST_USERNAME)
    void testSubmitExploitSelection() throws Exception {
        SectorSelectionDto selectionDto = new SectorSelectionDto(List.of(1, 2, 3));

        when(matchService.submitSectorSelection(
            TEST_MATCH_ID,
            selectionDto,
            TEST_USERNAME)
        ).thenReturn(validMatchDto);

        mockMvc.perform(post("/api/v1/matches/{matchId}/exploit/select", TEST_MATCH_ID)
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(selectionDto)))
            .andExpect(status().isOk());

        verify(matchService).submitSectorSelection(
            TEST_MATCH_ID,
            selectionDto,
            TEST_USERNAME
        );
    }

    @Test
    @WithMockUser(username = TEST_USERNAME)
    void testProcessScoreAndNextRound() throws Exception {
        when(matchService.processScoreAndNextRound(TEST_MATCH_ID, TEST_USERNAME))
            .thenReturn(validMatchDto);

        mockMvc.perform(post("/api/v1/matches/{matchId}/exploit/score", TEST_MATCH_ID)
                .with(csrf()))
            .andExpect(status().isOk());

        verify(matchService).processScoreAndNextRound(TEST_MATCH_ID, TEST_USERNAME);
    }
}
