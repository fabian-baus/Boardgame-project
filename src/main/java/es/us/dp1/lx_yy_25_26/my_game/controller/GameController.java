package es.us.dp1.lx_yy_25_26.my_game.controller;

import es.us.dp1.lx_yy_25_26.my_game.api.dto.ExploreDto;
import es.us.dp1.lx_yy_25_26.my_game.api.dto.MatchDto;
import es.us.dp1.lx_yy_25_26.my_game.api.dto.PlacingDto;
import es.us.dp1.lx_yy_25_26.my_game.api.dto.PlanRequest;
import es.us.dp1.lx_yy_25_26.my_game.api.dto.ExterminateDto;
import es.us.dp1.lx_yy_25_26.my_game.api.dto.SectorSelectionDto;
import es.us.dp1.lx_yy_25_26.my_game.model.game.CommandType;
import es.us.dp1.lx_yy_25_26.my_game.services.MatchService;
import es.us.dp1.lx_yy_25_26.my_game.user.UserService;
import jakarta.validation.Valid;
import org.jpatterns.jee.ModelViewController;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

@RestController
@RequestMapping("/api/v1/matches")
@ModelViewController.Controller
public class GameController {

    private final MatchService matchService;
    private final UserService userService;

    @Autowired
    public GameController(MatchService matchService, UserService userService) {
        this.matchService = matchService;
        this.userService = userService;
    }

    @GetMapping("/{matchId}")
    public MatchDto get(@PathVariable int matchId, Principal requester) {
        String username = requester.getName();
        // Assuming there is a matchService.getMatchDto(matchId, username) method for access control
        return matchService.get(matchId);
    }

    @PostMapping("/{matchId}/plan")
    public MatchDto submitPlan(@PathVariable int matchId, @Valid @RequestBody PlanRequest req, Principal requester) {
        return matchService.submitPlan(matchId, req.playerId(), req.commands());
    }

    @PostMapping("/{matchId}/placing")
    public MatchDto submitPlacing(@PathVariable int matchId, @RequestBody PlacingDto placing, Principal requester) {
        return matchService.submitInitialPlacement(matchId, placing, requester.getName());
    }

    @PostMapping("/{matchId}/perform/expand")
    public MatchDto performExpand(@PathVariable int matchId, @RequestBody PlacingDto placing, Principal requester) {
        return matchService.executeStrategy(matchId, placing, requester.getName(), CommandType.EXPAND);
    }

    @PostMapping("/{matchId}/perform/explore")
    public MatchDto performExplore(@PathVariable int matchId, @RequestBody ExploreDto exploreDto, Principal requester) {
        return matchService.executeStrategy(matchId, exploreDto, requester.getName(), CommandType.EXPLORE);
    }

    @PostMapping("/{matchId}/perform/exterminate")
    public MatchDto performExterminate(@PathVariable int matchId,
                                       @RequestBody ExterminateDto exterminateDto,
                                       Principal requester) {
        return matchService.executeStrategy(matchId, exterminateDto, requester.getName(), CommandType.EXTERMINATE);
    }

    @PostMapping("/{matchId}/perform/skip/exterminate")
    public MatchDto skipExterminateStep(@PathVariable int matchId, Principal requester) {
        return matchService.skipPerformStep(matchId, requester.getName());
    }

    @PostMapping("/{matchId}/perform/skip/explore")
    public MatchDto skipExploreStep(@PathVariable int matchId, Principal requester) {
        return matchService.skipPerformStep(matchId, requester.getName());
    }

    @PostMapping("/{matchId}/exploit/sustain")
    public MatchDto processSustainAndTransition(@PathVariable("matchId") int matchId) {
        return matchService.processSustain(matchId);
    }

    @PostMapping("/{matchId}/exploit/select")
    public MatchDto submitExploitSelection(
        @PathVariable("matchId") int matchId,
        @RequestBody SectorSelectionDto selectionDto,
        Principal requester)
    {
        return matchService.submitSectorSelection(matchId, selectionDto, requester.getName());
    }

    @PostMapping("/{matchId}/exploit/score")
    public MatchDto processScoreAndNextRound(@PathVariable("matchId") int matchId, Principal requester) {
        return matchService.processScoreAndNextRound(matchId, requester.getName());
    }
}
