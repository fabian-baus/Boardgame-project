package es.us.dp1.lx_yy_25_26.my_game.services;

import es.us.dp1.lx_yy_25_26.my_game.api.dto.ChatMessageDto;
import es.us.dp1.lx_yy_25_26.my_game.entities.ChatMessage;
import es.us.dp1.lx_yy_25_26.my_game.entities.Match;
import es.us.dp1.lx_yy_25_26.my_game.exceptions.ResourceNotFoundException;
import es.us.dp1.lx_yy_25_26.my_game.repositories.ChatMessageRepository;
import es.us.dp1.lx_yy_25_26.my_game.services.ChatService;
import es.us.dp1.lx_yy_25_26.my_game.user.User;
import es.us.dp1.lx_yy_25_26.my_game.user.UserRepository;
import es.us.dp1.lx_yy_25_26.my_game.user.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.messaging.simp.SimpMessagingTemplate;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ChatServiceTests {

    @Mock
    private ChatMessageRepository chatMessageRepository;
    @Mock
    private MatchService matchService;

    @Mock
    private SimpMessagingTemplate messagingTemplate;
    @Mock
    private UserService userService;

    @InjectMocks
    private ChatService chatService;

    private User sender;
    private User recipient;
    private ChatMessage message;
    private Match match;

    @BeforeEach
    void setup() {
        sender = new User();
        sender.setId(1);
        sender.setUsername("player1");

        match = new Match();
        match.setId(1000);

        recipient = new User();
        recipient.setId(2);
        recipient.setUsername("player2");

        message = new ChatMessage();
        message.setId(1);
        message.setSender(sender);
        message.setRecipient(recipient);
        message.setContent("hi");
        message.setTimestamp(LocalDateTime.now());
    }

    // GLOBAL

    @Test
    @DisplayName("Should return all global messages")
    void shouldReturnGlobalMessages() {
        when(chatMessageRepository.findByRecipientIsNullAndMatchIsNullOrderByTimestampAsc())
            .thenReturn(List.of(message));

        List<ChatMessage> result = chatService.getGlobalMessages();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getContent()).isEqualTo("hi");
        verify(chatMessageRepository).findByRecipientIsNullAndMatchIsNullOrderByTimestampAsc();
    }

    @Test
    @DisplayName("Should send a global message")
    void shouldSendGlobalMessage() {
        when(userService.findUser("player1")).thenReturn(sender);
        when(chatMessageRepository.save(any(ChatMessage.class)))
            .thenAnswer(inv -> {
                ChatMessage m = inv.getArgument(0);
                m.setId(1);
                return m;
            });

        ChatMessage result = chatService.sendGlobalMessage("player1", "global hello");

        assertThat(result.getSender().getUsername()).isEqualTo("player1");
        assertThat(result.getContent()).isEqualTo("global hello");
        assertThat(result.getRecipient()).isNull();
        assertThat(result.getMatch()).isNull();

        verify(userService).findUser("player1");
        verify(chatMessageRepository).save(any(ChatMessage.class));

        verify(messagingTemplate).convertAndSend(
            eq("/topic/chat/global"),
            any(ChatMessageDto.class)
        );
    }

    //PRIVATE

    @Test
    @DisplayName("Should return private messages between two users")
    void shouldReturnPrivateMessages() {
        when(userService.findUser("player1")).thenReturn(sender);
        when(userService.findUser("player2")).thenReturn(recipient);
        when(chatMessageRepository.findDirectMessages(sender, recipient))
            .thenReturn(List.of(message));

        List<ChatMessage> result = chatService.getPrivateMessages("player1", "player2");

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getSender().getUsername()).isEqualTo("player1");
        assertThat(result.get(0).getRecipient().getUsername()).isEqualTo("player2");
        verify(chatMessageRepository).findDirectMessages(sender, recipient);
    }

    @Test
    @DisplayName("Should send a private message")
    void shouldSendPrivateMessage() {
        when(userService.findUser("player1")).thenReturn(sender);
        when(userService.findUser("player2")).thenReturn(recipient);

        when(chatMessageRepository.save(any(ChatMessage.class)))
            .thenAnswer(inv -> {
                ChatMessage m = inv.getArgument(0);
                m.setId(1);
                return m;
            });

        ChatMessage result = chatService.sendPrivateMessage("player1", "player2", "private");

        assertThat(result.getSender().getUsername()).isEqualTo("player1");
        assertThat(result.getRecipient().getUsername()).isEqualTo("player2");
        assertThat(result.getContent()).isEqualTo("private");
        verify(userService).findUser("player1");
        verify(userService).findUser("player2");
        verify(chatMessageRepository, atLeastOnce()).save(any(ChatMessage.class));

        verify(messagingTemplate).convertAndSendToUser(
            eq("player2"),
            eq("/queue/dm"),
            any(ChatMessageDto.class)
        );
        verify(messagingTemplate).convertAndSendToUser(
            eq("player1"),
            eq("/queue/dm"),
            any(ChatMessageDto.class)
        );
    }
    @Test
    @DisplayName("Should return match messages if user is a viewer or player")
    void shouldReturnMatchMessages() {
        Match matchMock = mock(Match.class);
        when(matchMock.checkIfPlayerInMatch("player1")).thenReturn(true);

        when(userService.findUser("player1")).thenReturn(sender);
        when(matchService.getMatchWithoutAuthenticationById(1000)).thenReturn(matchMock);
        when(chatMessageRepository.findChatMessagesByMatchId(1000)).thenReturn(List.of(message));

        List<ChatMessage> result = chatService.getMatchMessages(1000, "player1");

        assertThat(result).hasSize(1);
        verify(matchMock).checkIfPlayerInMatch("player1");
        verify(chatMessageRepository).findChatMessagesByMatchId(1000);
    }

    @Test
    @DisplayName("Should throw exception if user attempts to read match messages without access")
    void shouldThrowException_WhenUserNotAllowedInMatch() {
        Match matchMock = mock(Match.class);
        when(matchMock.checkIfPlayerInMatch("player1")).thenReturn(false);
        when(matchMock.checkIfUserIsViewer(sender)).thenReturn(false);

        when(userService.findUser("player1")).thenReturn(sender);
        when(matchService.getMatchWithoutAuthenticationById(1000)).thenReturn(matchMock);

        assertThatThrownBy(() -> chatService.getMatchMessages(1000, "player1"))
            .isInstanceOf(ResourceNotFoundException.class)
            .hasMessage("Match not found for user");

        verify(chatMessageRepository, never()).findChatMessagesByMatchId(anyInt());
    }

    @Test
    @DisplayName("Should send a match message and notify match topic")
    void shouldSendMatchMessage() {
        when(userService.findUser("player1")).thenReturn(sender);
        when(matchService.getMatchAsPlayerById(1000, "player1")).thenReturn(match);

        when(chatMessageRepository.save(any(ChatMessage.class)))
            .thenAnswer(inv -> {
                ChatMessage m = inv.getArgument(0);
                m.setId(1);
                return m;
            });

        ChatMessage result = chatService.sendMatchMessage(1000, "player1", "yoyo");

        assertThat(result.getMatch().getId()).isEqualTo(1000);
        assertThat(result.getContent()).isEqualTo("yoyo");
        verify(matchService).getMatchAsPlayerById(1000, "player1");
        verify(chatMessageRepository).save(any(ChatMessage.class));
        verify(messagingTemplate).convertAndSend(
            eq("/topic/chat/match.1000"),
            any(ChatMessageDto.class)
        );
    }
}
