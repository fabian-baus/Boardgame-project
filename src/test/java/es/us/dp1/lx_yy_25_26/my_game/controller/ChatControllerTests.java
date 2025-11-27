package es.us.dp1.lx_yy_25_26.my_game.controller;
import es.us.dp1.lx_yy_25_26.my_game.entities.ChatMessage;
import es.us.dp1.lx_yy_25_26.my_game.services.ChatService;
import es.us.dp1.lx_yy_25_26.my_game.user.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import java.time.LocalDateTime;
import java.util.List;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ChatController.class)
@AutoConfigureMockMvc(addFilters = false)
class ChatControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ChatService chatService;

    @Test
    void testGetGlobalMessages() throws Exception {
        ChatMessage msg = new ChatMessage();
        User sender = new User();
        sender.setUsername("player1");
        msg.setId(1);
        msg.setSender(sender);
        msg.setContent("hello");
        msg.setTimestamp(LocalDateTime.now());

        when(chatService.getGlobalMessages())
            .thenReturn(List.of(msg));   // WICHTIG

        mockMvc.perform(get("/api/v1/chat"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].sender").value("player1"))
            .andExpect(jsonPath("$[0].content").value("hello"));
    }

    @Test
    void testSendGlobalMessage() throws Exception {
        ChatMessage saved = new ChatMessage();
        User sender = new User();
        sender.setUsername("player1");
        saved.setId(1);
        saved.setSender(sender);
        saved.setContent("hello");
        saved.setTimestamp(LocalDateTime.now());

        when(chatService.sendGlobalMessage(eq("player1"), eq("hello")))
            .thenReturn(saved);

        mockMvc.perform(post("/api/v1/chat")
                .principal(() -> "player1")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                                { "content": "hello" }
                                """))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.sender").value("player1"))
            .andExpect(jsonPath("$.content").value("hello"));
    }

    @Test
    void testGetPrivateMessages() throws Exception {
        ChatMessage msg = new ChatMessage();
        User a = new User(); a.setUsername("player1");
        User b = new User(); b.setUsername("player2");
        msg.setId(1);
        msg.setSender(a);
        msg.setRecipient(b);
        msg.setContent("hi");
        msg.setTimestamp(LocalDateTime.now());

        when(chatService.getPrivateMessages("player1", "player2"))
            .thenReturn(List.of(msg));

        mockMvc.perform(get("/api/v1/chat/private/player2")
                .principal(() -> "player1"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].sender").value("player1"))
            .andExpect(jsonPath("$[0].content").value("hi"));
    }

    @Test
    void testSendPrivateMessage() throws Exception {
        ChatMessage saved = new ChatMessage();
        User a = new User(); a.setUsername("player1");
        User b = new User(); b.setUsername("player2");
        saved.setId(1);
        saved.setSender(a);
        saved.setRecipient(b);
        saved.setContent("hi");
        saved.setTimestamp(LocalDateTime.now());

        when(chatService.sendPrivateMessage("player1", "player2", "hi"))
            .thenReturn(saved);

        mockMvc.perform(post("/api/v1/chat/private/player2")
                .principal(() -> "player1")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                                { "content": "hi" }
                                """))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.sender").value("player1"))
            .andExpect(jsonPath("$.content").value("hi"));
    }
}
