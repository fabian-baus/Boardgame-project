package es.us.dp1.lx_yy_25_26.my_game.controller;


import es.us.dp1.lx_yy_25_26.my_game.entities.Match;
import es.us.dp1.lx_yy_25_26.my_game.services.MatchService;
import es.us.dp1.lx_yy_25_26.my_game.user.User;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import org.jpatterns.jee.ModelViewController;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/v1/matches")
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Matches", description = "API for the management of Matches")
@ModelViewController.Controller
public class MatchController {

    @Getter
    @Setter
    @EqualsAndHashCode()
    public static class PasswordObject {
        String password;
    }
    @Getter
    @Setter
    public static class MatchCreation {
        String password;
        String name;
    }
    MatchService matchService;
    @Autowired
    public MatchController(MatchService matchService) {
        this.matchService = matchService;
    }
    @GetMapping
    public List<Match> getAllGames(@ParameterObject() @RequestParam(value="name",required = false) String name, @ParameterObject @RequestParam(value="status",required = false) String status){
        return matchService.getMatchByStatus(status);
    }

    @GetMapping("/getMatch/{id}")
    public Match getMatchById(@PathVariable("id")Integer id, java.security.Principal requester) {
        return matchService.getMatchAsPlayerById(id, requester.getName());
    }

    @PostMapping("/viewMatch/{id}")
    public Match joinMatchAsViewer(@PathVariable("id")Integer id, Principal requester, @RequestBody PasswordObject passwordObject) {
        return matchService.joinMatchAsViewer(id, requester.getName(), passwordObject.getPassword());
    }

    @GetMapping("/viewMatch/{id}")
    public Match getMatchAsViewer(@PathVariable("id")Integer id, Principal requester) {
        return matchService.joinMatchAsViewer(id, requester.getName(), null);
    }

    @PostMapping()
    public ResponseEntity<Match> createGame(@Valid @RequestBody MatchCreation m, java.security.Principal creator){
        Match m1 =matchService.createMatch(creator.getName(), m.getName(), m.getPassword());
        URI location = ServletUriComponentsBuilder
            .fromCurrentRequest()
            .path("/{id}")
            .buildAndExpand(m1.getId())
            .toUri();
        return ResponseEntity.created(location).body(m1);
    }

    @PutMapping(value="/{id}")
    public ResponseEntity<Void> updateGame(@Valid @RequestBody Match m,@PathVariable("id")Integer id, java.security.Principal requester){
        Match mToUpdate=getMatchById(id,requester);
        BeanUtils.copyProperties(m,mToUpdate, "id");
        matchService.save(mToUpdate);
        return ResponseEntity.noContent().build();
    }

    @PostMapping(value = "/join/{id}")
    public ResponseEntity<Void> joinGame(@PathVariable("id")Integer id, java.security.Principal principal, @RequestBody PasswordObject password ){
        matchService.joinMatch(principal.getName(), id, password.getPassword());
        return ResponseEntity.ok().build();
    }
    //service should only allow to add friends and bots.
    @PostMapping(value = "/add/{matchId}/{playerId}")
    public ResponseEntity<Void> addBotOrFriend(@PathVariable("matchId") Integer matchId, @PathVariable("playerId") Integer playerId, java.security.Principal principal){
        matchService.addBotOrFriend(principal.getName(), matchId, playerId);
        return ResponseEntity.ok().build();
    }

    @PostMapping(value = "/remove/{id}")
    public ResponseEntity<Void> removePlayer(@PathVariable("id") Integer MatchId, java.security.Principal principal, @RequestBody User player){
        matchService.removePlayer(principal.getName(), MatchId, player);
        return ResponseEntity.ok().build();
    }
    @PostMapping(value = "/exit/{id}")
    public ResponseEntity<Void> exitGame(@PathVariable("id")Integer id, java.security.Principal principal){
        matchService.exitGame(id, principal.getName());
        return ResponseEntity.ok().build();
    }
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteGame(@PathVariable("id")Integer id, java.security.Principal principal){
        if(getMatchById(id, principal)!=null)
            matchService.delete(getMatchById(id, principal), principal.getName());
        return ResponseEntity.noContent().build();
    }
    @PostMapping("start/{id}")
    public ResponseEntity<Void> startGame(@PathVariable("id")Integer id, java.security.Principal principal){
        matchService.startMatch(id, principal.getName());
        return ResponseEntity.ok().build();
    }
}
