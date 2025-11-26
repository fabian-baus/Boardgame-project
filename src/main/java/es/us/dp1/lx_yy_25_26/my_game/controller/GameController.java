package es.us.dp1.lx_yy_25_26.my_game.controller;

import es.us.dp1.lx_yy_25_26.my_game.api.dto.ExploreDto;
import es.us.dp1.lx_yy_25_26.my_game.api.dto.MatchDto;
import es.us.dp1.lx_yy_25_26.my_game.api.dto.PlacingDto;
import es.us.dp1.lx_yy_25_26.my_game.api.dto.PlanRequest;
import es.us.dp1.lx_yy_25_26.my_game.api.dto.ExterminateDto;
import es.us.dp1.lx_yy_25_26.my_game.services.MatchService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/matches")
public class GameController {

    private final MatchService matchService;

    public GameController(MatchService matchService) {
        this.matchService = matchService;
    }

    /** Snapshot eines laufenden Spiels (für Dashboard / Polling) */
    @GetMapping("/{matchId}")
    public MatchDto get(@PathVariable int matchId, java.security.Principal requester) {
        return matchService.get(matchId);
    }

    /** PLAN: Spieler gibt seine 3 Befehle ab */
    @PostMapping("/{matchId}/plan")
    public MatchDto submitPlan(@PathVariable int matchId, @RequestBody PlanRequest req, java.security.Principal requester) {
        return matchService.submitPlan(matchId, req.playerId(), req.commands());
    }

    /** INITIAL PLACING: Spieler plazieren ihre ersten schiffe */
    @PostMapping("/{matchId}/placing")
    public MatchDto submitPlacing(@PathVariable int matchId, @RequestBody PlacingDto placing, java.security.Principal requester) {
        return matchService.submitInitialPlacement(matchId, placing, requester.getName());
    }

    /** PERFORM: Einen Perform-Schritt (0..2) ausführen */
    @PostMapping("/{matchId}/perform/expand")
    public MatchDto performExpand(@PathVariable int matchId, @RequestBody PlacingDto placing, java.security.Principal requester) {
        return matchService.performStepExpand(matchId, placing, requester.getName());
    }

    @PostMapping("/{matchId}/perform/explore")
    public MatchDto performExplore(@PathVariable int matchId, @RequestBody ExploreDto exploreDto, java.security.Principal requester) {
        return matchService.performStepExplore(matchId, exploreDto, requester.getName());
    }

    @PostMapping("/{matchId}/perform/exterminate")
    public MatchDto performExterminate(@PathVariable int matchId,
                                       @RequestBody ExterminateDto exterminateDto,
                                       java.security.Principal requester) {
        return matchService.performStepExterminate(matchId, exterminateDto, requester.getName());
    }


    /** EXPLOIT: Sustain + Sektorenwertung + Rundenübergang */
    @PostMapping("/{matchId}/exploit")
    public MatchDto exploit(@PathVariable int matchId) {
        return matchService.exploit(matchId);
    }

}
