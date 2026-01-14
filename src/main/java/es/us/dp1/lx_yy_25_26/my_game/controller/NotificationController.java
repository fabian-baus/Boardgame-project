package es.us.dp1.lx_yy_25_26.my_game.controller;

import es.us.dp1.lx_yy_25_26.my_game.entities.Notification;
import es.us.dp1.lx_yy_25_26.my_game.services.NotificationService;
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
import java.util.Map;

@CrossOrigin(
    origins = "http://localhost:3000",
    methods = {RequestMethod.GET, RequestMethod.POST, RequestMethod.PUT, RequestMethod.DELETE, RequestMethod.OPTIONS}
)
@RestController
@RequestMapping("/api/v1/notifications")
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Notifications", description = "API for notifications")
@RequiredArgsConstructor
@ModelViewController.Controller
public class NotificationController {

    private final NotificationService notificationService;

    @Getter
    @Setter
    public static class NotificationResponse {
        private Integer id;
        private String type;
        private String title;
        private String message;
        private String link;
        private boolean read;
        private LocalDateTime createdAt;

        public static NotificationResponse fromEntity(Notification n) {
            NotificationResponse dto = new NotificationResponse();
            dto.setId(n.getId());
            dto.setType(n.getType().name());
            dto.setTitle(n.getTitle());
            dto.setMessage(n.getMessage());
            dto.setLink(n.getLink());
            dto.setRead(n.isRead());
            dto.setCreatedAt(n.getCreatedAt());
            return dto;
        }
    }

    @GetMapping
    public List<NotificationResponse> getMyNotifications(Principal principal) {
        return notificationService.getMyNotifications(principal.getName())
            .stream()
            .map(NotificationResponse::fromEntity)
            .toList();
    }

    @GetMapping("/unread-count")
    public ResponseEntity<Map<String, Long>> getUnreadCount(Principal principal) {
        long count = notificationService.getUnreadCount(principal.getName());
        return ResponseEntity.ok(Map.of("count", count));
    }

    @PostMapping("/{id}/read")
    public ResponseEntity<Void> markAsRead(@PathVariable Integer id, Principal principal) {
        notificationService.markAsRead(principal.getName(), id);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/read-all")
    public ResponseEntity<Void> markAllAsRead(Principal principal) {
        notificationService.markAllAsRead(principal.getName());
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Integer id, Principal principal) {
        notificationService.delete(principal.getName(), id);
        return ResponseEntity.ok().build();
    }
}
