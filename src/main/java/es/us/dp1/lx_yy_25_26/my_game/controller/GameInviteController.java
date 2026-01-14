package es.us.dp1.lx_yy_25_26.my_game.controller;

import es.us.dp1.lx_yy_25_26.my_game.entities.GameInvite;
import es.us.dp1.lx_yy_25_26.my_game.services.GameInviteService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import org.jpatterns.jee.ModelViewController;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.time.LocalDateTime;
import java.util.List;

@CrossOrigin(
    origins = "http://localhost:3000",
    methods = {RequestMethod.GET, RequestMethod.POST, RequestMethod.PUT, RequestMethod.DELETE, RequestMethod.OPTIONS}
)
@RestController
@RequestMapping("/api/v1/game-invites")
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Game Invites", description = "API for game invitations")
@RequiredArgsConstructor
@ModelViewController.Controller
public class GameInviteController {

    private final GameInviteService gameInviteService;

    @Getter
    @Setter
    public static class GameInviteRequest {
        private String recipientUsername;
        private Integer matchId;
        private String password;
    }

    @Getter
    @Setter
    public static class GameInviteResponse {
        private Long id;
        private String senderUsername;
        private String recipientUsername;
        private Integer matchId;
        private String matchName;
        private String status;
        private LocalDateTime createdAt;

        public static GameInviteResponse fromEntity(GameInvite invite) {
            GameInviteResponse dto = new GameInviteResponse();
            dto.setId(invite.getId());
            dto.setSenderUsername(invite.getSender().getUsername());
            dto.setRecipientUsername(invite.getRecipient().getUsername());
            dto.setMatchId(invite.getMatch().getId());
            dto.setMatchName(invite.getMatch().getName());
            dto.setStatus(invite.getStatus().name());
            dto.setCreatedAt(invite.getCreatedAt());
            return dto;
        }
    }

    @GetMapping
    public List<GameInviteResponse> getMyInvites(Principal principal) {
        return gameInviteService.getMyInvites(principal.getName())
            .stream()
            .map(GameInviteResponse::fromEntity)
            .toList();
    }

    @PostMapping
    public ResponseEntity<GameInviteResponse> sendInvite(
        @RequestBody GameInviteRequest request,
        Principal principal) {
        GameInvite invite = gameInviteService.sendInvite(
            principal.getName(),
            request.getRecipientUsername(),
            request.getMatchId(),
            request.getPassword()
        );
        return ResponseEntity.ok(GameInviteResponse.fromEntity(invite));
    }

    @PostMapping("/{id}/accept")
    public ResponseEntity<GameInviteResponse> acceptInvite(
        @PathVariable Long id,
        Principal principal) {
        GameInvite invite = gameInviteService.acceptInvite(principal.getName(), id);
        return ResponseEntity.ok(GameInviteResponse.fromEntity(invite));
    }

    @PostMapping("/{id}/decline")
    public ResponseEntity<GameInviteResponse> declineInvite(
        @PathVariable Long id,
        Principal principal) {
        GameInvite invite = gameInviteService.declineInvite(principal.getName(), id);
        return ResponseEntity.ok(GameInviteResponse.fromEntity(invite));
    }
}
