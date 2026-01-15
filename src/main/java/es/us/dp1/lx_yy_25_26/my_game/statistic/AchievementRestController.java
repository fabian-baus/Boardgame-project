package es.us.dp1.lx_yy_25_26.my_game.statistic;

import java.security.Principal;
import java.util.List;

import es.us.dp1.lx_yy_25_26.my_game.services.achievement.AchievementService;
import es.us.dp1.lx_yy_25_26.my_game.statistic.Achievement;

import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import es.us.dp1.lx_yy_25_26.my_game.exceptions.BadRequestException;
import es.us.dp1.lx_yy_25_26.my_game.services.achievement.AchievementService;

import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import es.us.dp1.lx_yy_25_26.my_game.api.dto.UserAchievementDto;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/achievements")
@Tag(name = "Achievements", description = "The Achievements management API")
@SecurityRequirement(name = "bearerAuth")
public class AchievementRestController {

    private final AchievementService achievementService;

    @Autowired
    public AchievementRestController(AchievementService achievementService) {
        this.achievementService = achievementService;
    }

    // ---------- PLAYER: My achievements ----------
    // IMPORTANT: this path is NOT numeric, so we keep {id:\d+} below
    @GetMapping("/me")
    public ResponseEntity<List<UserAchievementDto>> getMyAchievements(Principal principal) {
        String username = principal.getName();
        return new ResponseEntity<>(achievementService.getMyAchievements(username), HttpStatus.OK);
    }

    // ---------- ADMIN: manage achievements ----------
    @GetMapping
    public ResponseEntity<List<Achievement>> findAll() {
        return new ResponseEntity<>((List<Achievement>) achievementService.getAchievements(), HttpStatus.OK);
    }

    // Only digits -> prevents "/me" from being routed here
    @GetMapping("/{id:\\d+}")
    public Achievement getById(@PathVariable int id) {
        return achievementService.getById(id);
    }

    @PostMapping
    public ResponseEntity<Achievement> createAchievement(@RequestBody @Valid Achievement newAchievement,
                                                        BindingResult br) {
        if (br.hasErrors()) {
            throw new BadRequestException(br.getAllErrors());
        }
        Achievement result = achievementService.saveAchievement(newAchievement);
        return new ResponseEntity<>(result, HttpStatus.CREATED);
    }

    @PutMapping("/{id:\\d+}")
    public ResponseEntity<Void> modifyAchievement(@RequestBody @Valid Achievement newAchievement,
                                                  BindingResult br,
                                                  @PathVariable("id") int id) {

        if (br.hasErrors()) {
            throw new BadRequestException(br.getAllErrors());
        }
        if (newAchievement.getId() == null || !newAchievement.getId().equals(id)) {
            throw new BadRequestException("Achievement id is not consistent with resource URL: " + id);
        }

        Achievement achievementToUpdate = achievementService.getById(id);
        BeanUtils.copyProperties(newAchievement, achievementToUpdate, "id");
        achievementService.saveAchievement(achievementToUpdate);

        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    @DeleteMapping("/{id:\\d+}")
    public ResponseEntity<Void> deleteAchievement(@PathVariable("id") int id) {
        achievementService.getById(id); // ensure exists
        achievementService.deleteAchievementById(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
}