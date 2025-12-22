package es.us.dp1.lx_yy_25_26.my_game.repositories;


import es.us.dp1.lx_yy_25_26.my_game.entities.ChatMessage;
import es.us.dp1.lx_yy_25_26.my_game.user.Authorities;
import es.us.dp1.lx_yy_25_26.my_game.user.User;
import es.us.dp1.lx_yy_25_26.my_game.user.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.TestPropertySource;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

@DataJpaTest
@TestPropertySource(properties = "spring.sql.init.mode=never")
public class ChatRepositoryTests {

    @Autowired
    private  ChatMessageRepository chatMessageRepository;

    @Autowired
    private TestEntityManager testEntityManager;


    private User messagingUser;
    private User receivingUser;
    private User otherUser;
    private Authorities generalAuthority;

    @BeforeEach
    public void setup() {
        generalAuthority = new Authorities();
        generalAuthority.setAuthority("PLAYER");
        testEntityManager.persistAndFlush(generalAuthority);

        messagingUser = new User();
        messagingUser.setUsername("messagingUser");
        messagingUser.setPassword("password");
        messagingUser.setAuthority(generalAuthority);
        testEntityManager.persist(messagingUser);

        receivingUser = new User();
        receivingUser.setUsername("receivingUser");
        receivingUser.setPassword("password");
        receivingUser.setAuthority(generalAuthority);
        testEntityManager.persist(receivingUser);

        otherUser = new User();
        otherUser.setUsername("otherUser");
        otherUser.setPassword("password");
        otherUser.setAuthority(generalAuthority);
        testEntityManager.persist(otherUser);

        testEntityManager.flush();
    }

    @Test
    public void testNoMessages(){
        List<ChatMessage> messages = chatMessageRepository.findDirectMessages(messagingUser, receivingUser);
        assertThat(messages.size()).isEqualTo(0);
    }

    @Test
    public void testMessages(){
        ChatMessage chatMessage = new ChatMessage();
        chatMessage.setSender(messagingUser);
        chatMessage.setRecipient(receivingUser);
        chatMessage.setContent("Hello!");
        testEntityManager.persist(chatMessage);

        ChatMessage chatMessage2 = new ChatMessage();
        chatMessage2.setSender(receivingUser);
        chatMessage2.setRecipient(messagingUser);
        chatMessage2.setContent("Hi!");
        testEntityManager.persist(chatMessage2);

        testEntityManager.flush();

        List<ChatMessage> messages = chatMessageRepository.findDirectMessages(messagingUser, receivingUser);
        assertThat(messages.size()).isEqualTo(2);
        assertThat(messages.get(0).getContent()).isEqualTo("Hello!");
        assertThat(messages.get(1).getContent()).isEqualTo("Hi!");
    }

    @Test
    public void testMixedMessages(){
        ChatMessage chatMessage = new ChatMessage();
        chatMessage.setSender(messagingUser);
        chatMessage.setRecipient(receivingUser);
        chatMessage.setContent("Hello!");
        testEntityManager.persist(chatMessage);

        ChatMessage chatMessage2 = new ChatMessage();
        chatMessage2.setSender(messagingUser);
        chatMessage2.setRecipient(otherUser);
        chatMessage2.setContent("Hey!");
        testEntityManager.persist(chatMessage2);

        testEntityManager.flush();

        List<ChatMessage> messages = chatMessageRepository.findDirectMessages(messagingUser, receivingUser);
        assertThat(messages.size()).isEqualTo(1);
        assertThat(messages.get(0).getContent()).isEqualTo("Hello!");
    }

    @Test
    public void testMessagesAreOrderedByTimestamp() {
        ChatMessage lateMessage = new ChatMessage();
        lateMessage.setSender(messagingUser);
        lateMessage.setRecipient(receivingUser);
        lateMessage.setContent("Second Message");
        lateMessage.setTimestamp(LocalDateTime.now());
        testEntityManager.persist(lateMessage);


        ChatMessage earlyMessage = new ChatMessage();
        earlyMessage.setSender(receivingUser);
        earlyMessage.setRecipient(messagingUser);
        earlyMessage.setContent("First Message");
        earlyMessage.setTimestamp(LocalDateTime.now().minusHours(1));
        testEntityManager.persist(earlyMessage);

        testEntityManager.flush();

        List<ChatMessage> results = chatMessageRepository.findDirectMessages(messagingUser, receivingUser);

        assertThat(results.size()).isEqualTo(2);
        assertThat(results.get(0).getContent()).isEqualTo("First Message");
        assertThat(results.get(1).getContent()).isEqualTo("Second Message");
    }
}
