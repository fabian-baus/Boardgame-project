package es.us.dp1.lx_yy_25_26.my_game.services;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import es.us.dp1.lx_yy_25_26.my_game.entities.FriendRequest;
import es.us.dp1.lx_yy_25_26.my_game.entities.Friendship;
import es.us.dp1.lx_yy_25_26.my_game.repositories.FriendRequestRepository;
import es.us.dp1.lx_yy_25_26.my_game.repositories.FriendshipRepository;
import es.us.dp1.lx_yy_25_26.my_game.user.User;
import es.us.dp1.lx_yy_25_26.my_game.user.UserRepository;

@ExtendWith(MockitoExtension.class)
class FriendServiceTests {

    @Mock
    private FriendRequestRepository friendRequestRepository;

    @Mock
    private FriendshipRepository friendshipRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private FriendService friendService;

    private User sender;
    private User receiver;
    private FriendRequest request;

    @BeforeEach
    void setup() {
        sender = new User();
        sender.setId(1);
        sender.setUsername("player1");

        receiver = new User();
        receiver.setId(2);
        receiver.setUsername("player2");

        request = new FriendRequest();
        request.setId(10L);
        request.setSender(sender);
        request.setReceiver(receiver);
        request.setStatus(FriendRequest.RequestStatus.PENDING);
    }

    // SEND FRIEND REQUEST
    @Test
    @DisplayName("Should send a friend request")
    void shouldSendFriendRequest() {
        when(userRepository.findById(1)).thenReturn(Optional.of(sender));
        when(userRepository.findById(2)).thenReturn(Optional.of(receiver));
        when(friendshipRepository.existsByUserAndFriend(sender, receiver)).thenReturn(false);
        when(friendRequestRepository.findBySenderAndReceiver(sender, receiver)).thenReturn(Optional.empty());

        friendService.sendFriendRequest(1, 2);

        verify(friendRequestRepository).save(any(FriendRequest.class));
    }

    @Test
    @DisplayName("Should not send friend request to oneself")
    void shouldNotSendFriendRequestToSelf() {
        assertThatThrownBy(() -> friendService.sendFriendRequest(1, 1))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Cannot send friend request to oneself.");
    }

    @Test
    @DisplayName("Should not send request if already friends")
    void shouldNotSendRequestIfAlreadyFriends() {
        when(userRepository.findById(1)).thenReturn(Optional.of(sender));
        when(userRepository.findById(2)).thenReturn(Optional.of(receiver));
        when(friendshipRepository.existsByUserAndFriend(sender, receiver)).thenReturn(true);

        assertThatThrownBy(() -> friendService.sendFriendRequest(1, 2))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Users are already friends.");
    }

    @Test
    @DisplayName("Should not send request if already sent")
    void shouldNotSendRequestIfAlreadySent() {
        when(userRepository.findById(1)).thenReturn(Optional.of(sender));
        when(userRepository.findById(2)).thenReturn(Optional.of(receiver));
        when(friendshipRepository.existsByUserAndFriend(sender, receiver)).thenReturn(false);
        when(friendRequestRepository.findBySenderAndReceiver(sender, receiver)).thenReturn(Optional.of(request));

        assertThatThrownBy(() -> friendService.sendFriendRequest(1, 2))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Friend request already sent.");
    }

    // ACCEPT FRIEND REQUEST
    @Test
    @DisplayName("Should accept a friend request")
    void shouldAcceptFriendRequest() {
        when(friendRequestRepository.findById(10L)).thenReturn(Optional.of(request));

        friendService.acceptFriendRequest(10L);

        assertThat(request.getStatus()).isEqualTo(FriendRequest.RequestStatus.ACCEPTED);
        verify(friendRequestRepository).save(request);
        verify(friendshipRepository, times(2)).save(any(Friendship.class));
    }

    @Test
    @DisplayName("Should not accept a non-pending request")
    void shouldNotAcceptNonPendingRequest() {
        request.setStatus(FriendRequest.RequestStatus.DECLINED);
        when(friendRequestRepository.findById(10L)).thenReturn(Optional.of(request));

        assertThatThrownBy(() -> friendService.acceptFriendRequest(10L))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Friend request is not pending.");
    }

    // DECLINE FRIEND REQUEST
    @Test
    @DisplayName("Should decline a friend request")
    void shouldDeclineFriendRequest() {
        when(friendRequestRepository.findById(10L)).thenReturn(Optional.of(request));

        friendService.declineFriendRequest(10L);

        assertThat(request.getStatus()).isEqualTo(FriendRequest.RequestStatus.DECLINED);
        verify(friendRequestRepository).save(request);
    }

    @Test
    @DisplayName("Should not decline a non-pending request")
    void shouldNotDeclineNonPendingRequest() {
        request.setStatus(FriendRequest.RequestStatus.ACCEPTED);
        when(friendRequestRepository.findById(10L)).thenReturn(Optional.of(request));

        assertThatThrownBy(() -> friendService.declineFriendRequest(10L))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Friend request is not pending.");
    }

    // FRIEND LIST
    @Test
    @DisplayName("Should return user's friend list")
    void shouldReturnFriendsList() {
        Friendship f1 = new Friendship(sender, receiver);
        when(userRepository.findById(1)).thenReturn(Optional.of(sender));
        when(friendshipRepository.findByUser(sender)).thenReturn(List.of(f1));

        List<User> result = friendService.getFriendsList(1);

        assertThat(result).containsExactly(receiver);
    }

    // PENDING REQUESTS
    @Test
    @DisplayName("Should return pending friend requests")
    void shouldReturnPendingRequests() {
        when(userRepository.findById(2)).thenReturn(Optional.of(receiver));
        when(friendRequestRepository.findByReceiverAndStatus(receiver, FriendRequest.RequestStatus.PENDING))
                .thenReturn(List.of(request));

        List<FriendRequest> result = friendService.getPendingRequests(2);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getSender()).isEqualTo(sender);
    }

    // REMOVE FRIEND
    @Test
    @DisplayName("Should remove a friend")
    void shouldRemoveFriend() {
        when(userRepository.findById(1)).thenReturn(Optional.of(sender));
        when(userRepository.findById(2)).thenReturn(Optional.of(receiver));
        when(friendshipRepository.existsByUserAndFriend(sender, receiver)).thenReturn(true);

        friendService.removeFriend(1, 2);

        verify(friendshipRepository).deleteByUserAndFriend(sender, receiver);
        verify(friendshipRepository).deleteByUserAndFriend(receiver, sender);
    }

    @Test
    @DisplayName("Should not remove if users are not friends")
    void shouldNotRemoveIfNotFriends() {
        when(userRepository.findById(1)).thenReturn(Optional.of(sender));
        when(userRepository.findById(2)).thenReturn(Optional.of(receiver));
        when(friendshipRepository.existsByUserAndFriend(sender, receiver)).thenReturn(false);

        assertThatThrownBy(() -> friendService.removeFriend(1, 2))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Users are not friends.");
    }
}
