package es.us.dp1.lx_yy_25_26.my_game.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import es.us.dp1.lx_yy_25_26.my_game.api.dto.FriendRequestDto;
import es.us.dp1.lx_yy_25_26.my_game.configuration.SecurityConfiguration;
import es.us.dp1.lx_yy_25_26.my_game.services.FriendService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.http.MediaType;
import org.springframework.security.config.annotation.web.WebSecurityConfigurer;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(
    controllers = FriendController.class,
    excludeFilters = @ComponentScan.Filter(
        type = FilterType.ASSIGNABLE_TYPE,
        classes = WebSecurityConfigurer.class
    ),
    excludeAutoConfiguration = SecurityConfiguration.class
)
class FriendControllerTests {

    private static final Integer TEST_REQUEST_ID = 1;
    private static final Integer TEST_USER_ID = 10;
    private static final Integer TEST_FRIEND_ID = 20;

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private FriendService friendService;

    @Autowired
    private ObjectMapper objectMapper;

    private FriendRequestDto friendRequestDto;

    @BeforeEach
    void setup() {
        friendRequestDto = new FriendRequestDto();
        friendRequestDto.setSenderId(1);
        friendRequestDto.setReceiverId(2);

        reset(friendService);
    }

    @Test
    @WithMockUser
    void testSendFriendRequest() throws Exception {
        mockMvc.perform(post("/api/v1/friends/request")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(friendRequestDto)))
            .andExpect(status().isOk());

        verify(friendService).sendFriendRequest(
            friendRequestDto.getSenderId(),
            friendRequestDto.getReceiverId()
        );
    }

    @Test
    @WithMockUser
    void testAcceptFriendRequest() throws Exception {
        mockMvc.perform(post("/api/v1/friends/accept")
                .with(csrf())
                .param("requestId", TEST_REQUEST_ID.toString()))
            .andExpect(status().isOk());

        verify(friendService).acceptFriendRequest(TEST_REQUEST_ID.longValue());
    }

    @Test
    @WithMockUser
    void testDeclineFriendRequest() throws Exception {
        mockMvc.perform(post("/api/v1/friends/decline")
                .with(csrf())
                .param("requestId", TEST_REQUEST_ID.toString()))
            .andExpect(status().isOk());

        verify(friendService).declineFriendRequest(TEST_REQUEST_ID.longValue());
    }

    @Test
    @WithMockUser
    void testGetFriendsList() throws Exception {
        when(friendService.getFriendsList(TEST_USER_ID))
            .thenReturn(List.of());

        mockMvc.perform(get("/api/v1/friends/list")
                .param("userId", TEST_USER_ID.toString()))
            .andExpect(status().isOk());

        verify(friendService).getFriendsList(TEST_USER_ID);
    }

    @Test
    @WithMockUser
    void testGetPendingRequests() throws Exception {
        when(friendService.getPendingRequests(TEST_USER_ID))
            .thenReturn(List.of());

        mockMvc.perform(get("/api/v1/friends/pending")
                .param("userId", TEST_USER_ID.toString()))
            .andExpect(status().isOk());

        verify(friendService).getPendingRequests(TEST_USER_ID);
    }

    @Test
    @WithMockUser
    void testRemoveFriend() throws Exception {
        mockMvc.perform(post("/api/v1/friends/remove")
                .with(csrf())
                .param("userId", TEST_USER_ID.toString())
                .param("friendId", TEST_FRIEND_ID.toString()))
            .andExpect(status().isOk());

        verify(friendService).removeFriend(TEST_USER_ID, TEST_FRIEND_ID);
    }
}
