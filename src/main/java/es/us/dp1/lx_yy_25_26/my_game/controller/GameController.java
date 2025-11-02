package es.us.dp1.lx_yy_25_26.my_game.controller;

import es.us.dp1.lx_yy_25_26.my_game.api.dto.MatchDto;
import es.us.dp1.lx_yy_25_26.my_game.api.dto.PlanRequest;
import es.us.dp1.lx_yy_25_26.my_game.services.MatchService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/matches")
public class GameController {

    private final MatchService matchService;

    public GameController(MatchService matchService) {
        this.matchService = matchService;
    }

    /** Snapshot eines laufenden Spiels (für Dashboard / Polling) */
    @GetMapping("/{matchId}")
    public MatchDto get(@PathVariable int matchId) {
        return matchService.get(matchId);
    }

    /** PLAN: Spieler gibt seine 3 Befehle ab */
    @PostMapping("/{matchId}/plan")
    public MatchDto submitPlan(@PathVariable int matchId, @RequestBody PlanRequest req) {
        return matchService.submitPlan(matchId, req.playerId(), req.commands());
    }

    /** PERFORM: Einen Perform-Schritt (0..2) ausführen */
    @PostMapping("/{matchId}/perform/step")
    public MatchDto performStep(@PathVariable int matchId) {
        return matchService.performStep(matchId);
    }

    /** EXPLOIT: Sustain + Sektorenwertung + Rundenübergang */
    @PostMapping("/{matchId}/exploit")
    public MatchDto exploit(@PathVariable int matchId) {
        return matchService.exploit(matchId);
    }
}
