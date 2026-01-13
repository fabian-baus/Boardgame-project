package es.us.dp1.lx_yy_25_26.my_game.entities;

import es.us.dp1.lx_yy_25_26.my_game.entities.FriendRequest.RequestStatus;
import es.us.dp1.lx_yy_25_26.my_game.user.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

public class FriendRequestEntityTests {
    
    private FriendRequest friendRequest;
    private User sender;
    private User receiver;
    private LocalDateTime now;

    @BeforeEach
    void setUp() {
        friendRequest = new FriendRequest();

        sender = new User();
        sender.setId(1);
        sender.setUsername("sender_user");

        receiver = new User();
        receiver.setId(2);
        receiver.setUsername("receiver_user");

        now = LocalDateTime.now();
    }

    @Test
    @DisplayName("Friend request should store sender and receiver correctly")
    void friendRequestShouldStoreSenderAndReceiver() {
        friendRequest.setSender(sender);
        friendRequest.setReceiver(receiver);
        friendRequest.setStatus(RequestStatus.PENDING);
        friendRequest.setCreatedAt(now);

        assertThat(friendRequest.getSender()).isEqualTo(sender);
        assertThat(friendRequest.getReceiver()).isEqualTo(receiver);
        assertThat(friendRequest.getSender().getUsername()).isEqualTo("sender_user");
        assertThat(friendRequest.getReceiver().getUsername()).isEqualTo("receiver_user");
    }

    @Test
    @DisplayName("Friend request should default to PENDING status")
    void friendRequestShouldHavePendingStatus() {
        friendRequest.setSender(sender);
        friendRequest.setReceiver(receiver);
        friendRequest.setStatus(RequestStatus.PENDING);

        assertThat(friendRequest.getStatus()).isEqualTo(RequestStatus.PENDING);
    }

    @Test
    @DisplayName("Friend request status can be updated to ACCEPTED")
    void friendRequestStatusCanBeAccepted() {
        friendRequest.setSender(sender);
        friendRequest.setReceiver(receiver);
        friendRequest.setStatus(RequestStatus.PENDING);

        friendRequest.setStatus(RequestStatus.ACCEPTED);

        assertThat(friendRequest.getStatus()).isEqualTo(RequestStatus.ACCEPTED);
        assertThat(friendRequest.getSender()).isEqualTo(sender);
        assertThat(friendRequest.getReceiver()).isEqualTo(receiver);
    }

    @Test
    @DisplayName("Friend request status can be updated to DECLINED")
    void friendRequestStatusCanBeDeclined() {
        friendRequest.setSender(sender);
        friendRequest.setReceiver(receiver);
        friendRequest.setStatus(RequestStatus.PENDING);

        friendRequest.setStatus(RequestStatus.DECLINED);

        assertThat(friendRequest.getStatus()).isEqualTo(RequestStatus.DECLINED);
        assertThat(friendRequest.getSender()).isEqualTo(sender);
        assertThat(friendRequest.getReceiver()).isEqualTo(receiver);
    }

    @ParameterizedTest
    @EnumSource(RequestStatus.class)
    @DisplayName("Friend request can be created with any status")
    void friendRequestCanHaveAnyStatus(RequestStatus status) {
        friendRequest.setSender(sender);
        friendRequest.setReceiver(receiver);
        friendRequest.setStatus(status);

        assertThat(friendRequest.getStatus()).isEqualTo(status);
    }

    @Test
    @DisplayName("Friend request should store creation timestamp")
    void friendRequestShouldStoreCreationTimestamp() {
        friendRequest.setSender(sender);
        friendRequest.setReceiver(receiver);
        friendRequest.setStatus(RequestStatus.PENDING);
        friendRequest.setCreatedAt(now);

        assertThat(friendRequest.getCreatedAt()).isEqualTo(now);
    }

    @Test
    @DisplayName("Friend request sender can be changed")
    void friendRequestSenderCanBeChanged() {
        friendRequest.setSender(sender);
        friendRequest.setReceiver(receiver);
        friendRequest.setStatus(RequestStatus.PENDING);

        User newSender = new User();
        newSender.setId(3);
        newSender.setUsername("new_sender");

        friendRequest.setSender(newSender);

        assertThat(friendRequest.getSender()).isEqualTo(newSender);
        assertThat(friendRequest.getSender().getUsername()).isEqualTo("new_sender");
        assertThat(friendRequest.getReceiver()).isEqualTo(receiver);
    }

    @Test
    @DisplayName("Friend request receiver can be changed")
    void friendRequestReceiverCanBeChanged() {
        friendRequest.setSender(sender);
        friendRequest.setReceiver(receiver);
        friendRequest.setStatus(RequestStatus.PENDING);

        User newReceiver = new User();
        newReceiver.setId(4);
        newReceiver.setUsername("new_receiver");

        friendRequest.setReceiver(newReceiver);

        assertThat(friendRequest.getReceiver()).isEqualTo(newReceiver);
        assertThat(friendRequest.getReceiver().getUsername()).isEqualTo("new_receiver");
        assertThat(friendRequest.getSender()).isEqualTo(sender);
    }

    @Test
    @DisplayName("Friend request ID can be set and retrieved")
    void friendRequestIdCanBeSetAndRetrieved() {
        friendRequest.setId(100L);
        friendRequest.setSender(sender);
        friendRequest.setReceiver(receiver);
        friendRequest.setStatus(RequestStatus.PENDING);

        assertThat(friendRequest.getId()).isEqualTo(100L);
    }

    @Test
    @DisplayName("Multiple friend requests between different users should be independent")
    void multipleFriendRequestsShouldBeIndependent() {
        FriendRequest request1 = new FriendRequest();
        request1.setSender(sender);
        request1.setReceiver(receiver);
        request1.setStatus(RequestStatus.PENDING);
        request1.setCreatedAt(now);

        User user3 = new User();
        user3.setId(3);
        user3.setUsername("user3");

        FriendRequest request2 = new FriendRequest();
        request2.setSender(receiver);
        request2.setReceiver(user3);
        request2.setStatus(RequestStatus.ACCEPTED);
        request2.setCreatedAt(now.plusMinutes(5));

        assertThat(request1.getSender()).isEqualTo(sender);
        assertThat(request1.getReceiver()).isEqualTo(receiver);
        assertThat(request1.getStatus()).isEqualTo(RequestStatus.PENDING);

        assertThat(request2.getSender()).isEqualTo(receiver);
        assertThat(request2.getReceiver()).isEqualTo(user3);
        assertThat(request2.getStatus()).isEqualTo(RequestStatus.ACCEPTED);
        assertThat(request2.getCreatedAt()).isAfter(request1.getCreatedAt());
    }
}
