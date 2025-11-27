package es.us.dp1.lx_yy_25_26.my_game.entities;
import es.us.dp1.lx_yy_25_26.my_game.user.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

public class ChatEntityTests {

    private ChatMessage chatMessage;
    private User sender;
    private User recipient;
    private Match match;
    private LocalDateTime now;

    @BeforeEach
    void setUp() {
        chatMessage = new ChatMessage();

        sender = new User();
        sender.setId(1);
        sender.setUsername("player1");

        recipient = new User();
        recipient.setId(2);
        recipient.setUsername("player2");

        match = new Match();
        match.setId(42);
        match.setName("Test Match");

        now = LocalDateTime.now();
    }

    @Test
    @DisplayName("Global chat message should have sender, content and timestamp, but no recipient and no match")
    void globalMessageShouldHaveNoRecipientAndNoMatch() {
        chatMessage.setSender(sender);
        chatMessage.setContent("hello world");
        chatMessage.setTimestamp(now);
        chatMessage.setRecipient(null);
        chatMessage.setMatch(null);

        assertThat(chatMessage.getSender()).isEqualTo(sender);
        assertThat(chatMessage.getContent()).isEqualTo("hello world");
        assertThat(chatMessage.getTimestamp()).isEqualTo(now);
        assertThat(chatMessage.getRecipient()).isNull();
        assertThat(chatMessage.getMatch()).isNull();
    }

    @Test
    @DisplayName("Private chat message should store sender and recipient correctly")
    void privateMessageShouldStoreSenderAndRecipient() {
        chatMessage.setSender(sender);
        chatMessage.setRecipient(recipient);
        chatMessage.setContent("hi there");
        chatMessage.setTimestamp(now);
        chatMessage.setMatch(null);

        assertThat(chatMessage.getSender()).isEqualTo(sender);
        assertThat(chatMessage.getRecipient()).isEqualTo(recipient);
        assertThat(chatMessage.getContent()).isEqualTo("hi there");
        assertThat(chatMessage.getTimestamp()).isEqualTo(now);
        assertThat(chatMessage.getMatch()).isNull();
    }

    @Test
    @DisplayName("Match chat message should reference the match and sender, but may not have a recipient")
    void matchMessageShouldReferenceMatch() {
        chatMessage.setSender(sender);
        chatMessage.setMatch(match);
        chatMessage.setContent("match message");
        chatMessage.setTimestamp(now);
        chatMessage.setRecipient(null);

        assertThat(chatMessage.getSender()).isEqualTo(sender);
        assertThat(chatMessage.getMatch()).isEqualTo(match);
        assertThat(chatMessage.getContent()).isEqualTo("match message");
        assertThat(chatMessage.getTimestamp()).isEqualTo(now);
        assertThat(chatMessage.getRecipient()).isNull();
    }

    @Test
    @DisplayName("Content can be updated on an existing message")
    void contentCanBeUpdated() {
        chatMessage.setSender(sender);
        chatMessage.setContent("old");
        chatMessage.setTimestamp(now);

        chatMessage.setContent("new content");

        assertThat(chatMessage.getContent()).isEqualTo("new content");
        assertThat(chatMessage.getSender()).isEqualTo(sender);
        assertThat(chatMessage.getTimestamp()).isEqualTo(now);
    }

    @Test
    @DisplayName("Sender can be changed if necessary")
    void senderCanBeChanged() {
        chatMessage.setSender(sender);
        chatMessage.setContent("message");

        User otherSender = new User();
        otherSender.setId(3);
        otherSender.setUsername("player3");

        chatMessage.setSender(otherSender);

        assertThat(chatMessage.getSender()).isEqualTo(otherSender);
        assertThat(chatMessage.getSender().getUsername()).isEqualTo("player3");
        assertThat(chatMessage.getContent()).isEqualTo("message");
    }
}
