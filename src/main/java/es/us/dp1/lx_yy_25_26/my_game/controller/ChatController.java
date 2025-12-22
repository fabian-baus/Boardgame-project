package es.us.dp1.lx_yy_25_26.my_game.controller;

import es.us.dp1.lx_yy_25_26.my_game.entities.ChatMessage;
import es.us.dp1.lx_yy_25_26.my_game.services.ChatService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;
import org.jpatterns.jee.ModelViewController;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/v1/chat")
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Chat", description = "API for chats")
@ModelViewController.Controller
public class ChatController {

    private final ChatService chatService;

    @Autowired
    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }


    @Getter
    @Setter
    public static class ChatMessageRequest {
        @NotBlank
        private String content;
    }

    @Getter
    @Setter
    public static class ChatMessageResponse {
        private Integer id;
        private String sender;
        private String content;
        private LocalDateTime timestamp;

        public static ChatMessageResponse fromEntity(ChatMessage m) {
            ChatMessageResponse dto = new ChatMessageResponse();
            dto.setId(m.getId());
            dto.setSender(m.getSender().getUsername());
            dto.setContent(m.getContent());
            dto.setTimestamp(m.getTimestamp());
            return dto;
        }
    }

    //GLOBAL

    @GetMapping
    public List<ChatMessageResponse> getGlobalMessages() {
        return chatService.getGlobalMessages()
            .stream()
            .map(ChatMessageResponse::fromEntity)
            .toList();
    }

    @PostMapping
    public ResponseEntity<ChatMessageResponse> sendGlobalMessage(
        @Valid @RequestBody ChatMessageRequest request,
        Principal principal) {
        ChatMessage saved =
            chatService.sendGlobalMessage(principal.getName(), request.getContent());
        return ResponseEntity.ok(ChatMessageResponse.fromEntity(saved));
    }

    // PRIVATE

    @GetMapping("/private/{username}")
    public List<ChatMessageResponse> getDirectMessages(
        @PathVariable String username,
        Principal principal) {
        return chatService.getPrivateMessages(principal.getName(), username)
            .stream()
            .map(ChatMessageResponse::fromEntity)
            .toList();
    }

    @PostMapping("/private/{username}")
    public ResponseEntity<ChatMessageResponse> sendDirectMessage(
        @PathVariable String username,
        @Valid @RequestBody ChatMessageRequest request,
        Principal principal) {
        ChatMessage saved =
            chatService.sendPrivateMessage(principal.getName(), username, request.getContent());
        return ResponseEntity.ok(ChatMessageResponse.fromEntity(saved));
    }

    @GetMapping("/match/{matchId}")
    public List<ChatMessageResponse> getMatchMessages(@PathVariable Integer matchId, Principal principal) {
        return chatService.getMatchMessages(matchId, principal.getName())
            .stream()
            .map(ChatMessageResponse::fromEntity)
            .toList();
    }

    @PostMapping("/match/{matchId}")
    public ResponseEntity<ChatMessageResponse> sendMatchMessage(
        @PathVariable Integer matchId,
        @Valid @RequestBody ChatMessageRequest request,
        Principal principal) {
        ChatMessage saved =
            chatService.sendMatchMessage(matchId, principal.getName(), request.getContent());
        return ResponseEntity.ok(ChatMessageResponse.fromEntity(saved));
    }
}
