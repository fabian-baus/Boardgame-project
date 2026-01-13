package es.us.dp1.lx_yy_25_26.my_game.services;

import es.us.dp1.lx_yy_25_26.my_game.entities.ChatMessage;
import es.us.dp1.lx_yy_25_26.my_game.entities.Match;
import es.us.dp1.lx_yy_25_26.my_game.exceptions.ResourceNotFoundException;
import es.us.dp1.lx_yy_25_26.my_game.repositories.ChatMessageRepository;
import es.us.dp1.lx_yy_25_26.my_game.user.User;
import es.us.dp1.lx_yy_25_26.my_game.user.UserRepository;
import org.jpatterns.jee.ModelViewController;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import es.us.dp1.lx_yy_25_26.my_game.api.dto.ChatMessageDto;
import org.springframework.messaging.simp.SimpMessagingTemplate;

import java.time.LocalDateTime;
import java.util.List;

@Service
@ModelViewController.Model
public class ChatService {

    private final ChatMessageRepository chatMessageRepository;
    private final UserRepository userRepository;
    private final MatchService matchService; // todo for match chats
    private final SimpMessagingTemplate messagingTemplate;

    @Autowired
    public ChatService(ChatMessageRepository chatMessageRepository,
            UserRepository userRepository,
            MatchService matchService,
            SimpMessagingTemplate messagingTemplate) {
        this.chatMessageRepository = chatMessageRepository;
        this.userRepository = userRepository;
        this.matchService = matchService;
        this.messagingTemplate = messagingTemplate;
    }

    // GLOBAL

    @Transactional(readOnly = true)
    public List<ChatMessage> getGlobalMessages() {
        return chatMessageRepository
                .findByRecipientIsNullAndMatchIsNullOrderByTimestampAsc();
    }

    @Transactional
    public ChatMessage sendGlobalMessage(String username, String content) {
        User sender = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        ChatMessage msg = new ChatMessage();
        msg.setSender(sender);
        msg.setRecipient(null); // wichtig!
        msg.setMatch(null); // wichtig!
        msg.setContent(content);
        msg.setTimestamp(LocalDateTime.now());

        ChatMessage saved = chatMessageRepository.save(msg);
        messagingTemplate.convertAndSend("/topic/chat/global", toDto(saved));
        return saved;
    }

    // PRIVATE

    @Transactional(readOnly = true)
    public List<ChatMessage> getPrivateMessages(String me, String other) {
        User u1 = userRepository.findByUsername(me)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + me));
        User u2 = userRepository.findByUsername(other)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + other));

        return chatMessageRepository.findDirectMessages(u1, u2);
    }

    @Transactional
    public ChatMessage sendPrivateMessage(String me, String other, String content) {
        User sender = userRepository.findByUsername(me)
                .orElseThrow(() -> new ResourceNotFoundException("Sender not found"));

        User recipient = userRepository.findByUsername(other)
                .orElseThrow(() -> new ResourceNotFoundException("Recipient not found"));

        ChatMessage msg = new ChatMessage();
        msg.setSender(sender);
        msg.setRecipient(recipient);
        msg.setContent(content);
        msg.setTimestamp(LocalDateTime.now());

        chatMessageRepository.save(msg);

        ChatMessage saved = chatMessageRepository.save(msg);
        ChatMessageDto dto = toDto(saved);

        messagingTemplate.convertAndSendToUser(recipient.getUsername(), "/queue/dm", dto);
        messagingTemplate.convertAndSendToUser(sender.getUsername(), "/queue/dm", dto);

        return saved;
    }

    @Transactional(readOnly = true)
    public List<ChatMessage> getMatchMessages(int matchId, String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        Match match = matchService.getMatchWithoutAuthenticationById(matchId);
        if (match.checkIfUserIsViewer(user) || match.checkIfPlayerInMatch(user.getUsername())) {
            return chatMessageRepository.findChatMessagesByMatchId(matchId);
        } else {
            throw new ResourceNotFoundException("Match not found for user");
        }
    }

    @Transactional
    public ChatMessage sendMatchMessage(int matchId, String username, String content) {
        User sender = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Sender not found"));
        Match match = matchService.getMatchAsPlayerById(matchId, username);
        ChatMessage msg = new ChatMessage();
        msg.setSender(sender);
        msg.setMatch(match);
        msg.setContent(content);
        msg.setTimestamp(LocalDateTime.now());

        ChatMessage saved = chatMessageRepository.save(msg);
        messagingTemplate.convertAndSend("/topic/chat/match." + matchId, toDto(saved));
        return saved;
    }

    private ChatMessageDto toDto(ChatMessage m) {
        return new ChatMessageDto(
                m.getId(),
                m.getSender() != null ? m.getSender().getUsername() : null,
                m.getRecipient() != null ? m.getRecipient().getUsername() : null,
                m.getMatch() != null ? m.getMatch().getId() : null,
                m.getContent(),
                m.getTimestamp());
    }
}
