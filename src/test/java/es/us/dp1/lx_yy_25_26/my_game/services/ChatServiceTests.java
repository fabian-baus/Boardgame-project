package es.us.dp1.lx_yy_25_26.my_game.services;

import es.us.dp1.lx_yy_25_26.my_game.entities.ChatMessage;
import es.us.dp1.lx_yy_25_26.my_game.repositories.ChatMessageRepository;
import es.us.dp1.lx_yy_25_26.my_game.services.ChatService;
import es.us.dp1.lx_yy_25_26.my_game.user.User;
import es.us.dp1.lx_yy_25_26.my_game.user.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ChatServiceTests {

    @Mock
    private ChatMessageRepository chatMessageRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private ChatService chatService;

    private User sender;
    private User recipient;
    private ChatMessage message;

    @BeforeEach
    void setup() {
        sender = new User();
        sender.setId(1);
        sender.setUsername("player1");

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
        when(userRepository.findByUsername("player1")).thenReturn(Optional.of(sender));
        when(chatMessageRepository.save(any(ChatMessage.class)))
            .thenAnswer(inv -> {
                ChatMessage m = inv.getArgument(0);
                m.setId(1);
                return m;
            });

        ChatMessage result = chatService.sendGlobalMessage("player1", "hi");

        assertThat(result.getSender().getUsername()).isEqualTo("player1");
        assertThat(result.getContent()).isEqualTo("hi");
        verify(userRepository).findByUsername("player1");
        verify(chatMessageRepository).save(any(ChatMessage.class));
    }

    //PRIVATE

    @Test
    @DisplayName("Should return private messages between two users")
    void shouldReturnPrivateMessages() {
        when(userRepository.findByUsername("player1")).thenReturn(Optional.of(sender));
        when(userRepository.findByUsername("player2")).thenReturn(Optional.of(recipient));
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
        when(userRepository.findByUsername("player1")).thenReturn(Optional.of(sender));
        when(userRepository.findByUsername("player2")).thenReturn(Optional.of(recipient));
        when(chatMessageRepository.save(any(ChatMessage.class)))
            .thenAnswer(inv -> {
                ChatMessage m = inv.getArgument(0);
                m.setId(1);
                return m;
            });

        ChatMessage result = chatService.sendPrivateMessage("player1", "player2", "hi");

        assertThat(result.getSender().getUsername()).isEqualTo("player1");
        assertThat(result.getRecipient().getUsername()).isEqualTo("player2");
        assertThat(result.getContent()).isEqualTo("hi");
        verify(userRepository).findByUsername("player1");
        verify(userRepository).findByUsername("player2");
        verify(chatMessageRepository).save(any(ChatMessage.class));
    }
}
