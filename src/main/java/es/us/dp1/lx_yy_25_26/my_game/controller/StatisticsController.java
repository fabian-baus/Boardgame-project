package es.us.dp1.lx_yy_25_26.my_game.controller;


import es.us.dp1.lx_yy_25_26.my_game.api.dto.GlobalStatisticsDto;
import es.us.dp1.lx_yy_25_26.my_game.api.dto.PersonalStatisticsDto;
import es.us.dp1.lx_yy_25_26.my_game.api.dto.StatisticsResponse;
import es.us.dp1.lx_yy_25_26.my_game.services.MatchService;
import es.us.dp1.lx_yy_25_26.my_game.services.StatisticsService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.jpatterns.jee.ModelViewController;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;

@RestController
@RequestMapping("/api/v1/statistics")
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Matches", description = "API for the management of Matches")
@ModelViewController.Controller
public class StatisticsController {

    private StatisticsService statisticsService;

    @Autowired
    public StatisticsController(StatisticsService statisticsService) {
        this.statisticsService = statisticsService;
    }

    @GetMapping("/{userId}")
    public PersonalStatisticsDto getPersonalStatistics(@PathVariable Integer userId) {
        PersonalStatisticsDto stats = statisticsService.getPersonalStatistics(userId);
        return stats;
    }

    @GetMapping("/global")
    public GlobalStatisticsDto getGlobalStatistics() {
        GlobalStatisticsDto stats = statisticsService.getGlobalStatistics();
        return stats;
    }

}
