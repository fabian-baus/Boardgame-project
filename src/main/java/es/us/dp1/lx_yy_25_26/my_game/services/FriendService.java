package es.us.dp1.lx_yy_25_26.my_game.services;

import java.util.List;

import es.us.dp1.lx_yy_25_26.my_game.user.UserService;
import org.jpatterns.jee.ModelViewController;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import es.us.dp1.lx_yy_25_26.my_game.entities.FriendRequest;
import es.us.dp1.lx_yy_25_26.my_game.entities.Friendship;
import es.us.dp1.lx_yy_25_26.my_game.repositories.FriendRequestRepository;
import es.us.dp1.lx_yy_25_26.my_game.repositories.FriendshipRepository;
import es.us.dp1.lx_yy_25_26.my_game.user.User;
import es.us.dp1.lx_yy_25_26.my_game.user.UserRepository;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@ModelViewController.Model
public class FriendService {
    private final Logger log = LoggerFactory.getLogger(FriendService.class);
    private final FriendRequestRepository friendRequestRepository;
    private final FriendshipRepository friendshipRepository;
    private final UserService userService;
    private final NotificationService notificationService;

    @Transactional
    public void sendFriendRequest(Integer senderId, Integer receiverId) {
        if (senderId.equals(receiverId)) {
            throw new IllegalArgumentException("Cannot send friend request to oneself.");
        }

        User sender = userService.findUser(senderId);
        User receiver = userService.findUser(receiverId);

        if (friendshipRepository.existsByUserAndFriend(sender, receiver)) {
            throw new IllegalArgumentException("Users are already friends.");
        }
        if (friendRequestRepository.findBySenderAndReceiver(sender, receiver).isPresent()) {
            throw new IllegalArgumentException("Friend request already sent.");
        }

        FriendRequest friendRequest = new FriendRequest();
        friendRequest.setSender(sender);
        friendRequest.setReceiver(receiver);
        friendRequest.setStatus(FriendRequest.RequestStatus.PENDING);
        friendRequestRepository.save(friendRequest);

        log.info("User {} sent friend request to {}", sender.getUsername(), receiver.getUsername());

        notificationService.createNotification(
            receiver.getUsername(),
            es.us.dp1.lx_yy_25_26.my_game.entities.Notification.NotificationType.FRIEND_REQUEST,
            "New Friend Request",
            sender.getUsername() + " sent you a friend request",
            "/friends"
        );
    }

    @Transactional
    public void acceptFriendRequest(Long requestId) {
        FriendRequest friendRequest = friendRequestRepository.findById(requestId).orElseThrow();
        if (friendRequest.getStatus() != FriendRequest.RequestStatus.PENDING) {
            throw new IllegalArgumentException("Friend request is not pending.");
        }
        friendRequest.setStatus(FriendRequest.RequestStatus.ACCEPTED);
        friendRequestRepository.save(friendRequest);

        friendshipRepository.save(new Friendship(friendRequest.getSender(), friendRequest.getReceiver()));
        friendshipRepository.save(new Friendship(friendRequest.getReceiver(), friendRequest.getSender()));

        log.info("User {} accepted friend request from {}", friendRequest.getReceiver().getUsername(), friendRequest.getSender().getUsername());

        notificationService.createNotification(
            friendRequest.getSender().getUsername(),
            es.us.dp1.lx_yy_25_26.my_game.entities.Notification.NotificationType.FRIEND_ACCEPTED,
            "Friend Request Accepted",
            friendRequest.getReceiver().getUsername() + " accepted your friend request",
            "/friends"
        );
    }

    @Transactional
    public void declineFriendRequest(Long requestId) {
        FriendRequest friendRequest = friendRequestRepository.findById(requestId).orElseThrow();
        if (friendRequest.getStatus() != FriendRequest.RequestStatus.PENDING) {
            throw new IllegalArgumentException("Friend request is not pending.");
        }
        friendRequest.setStatus(FriendRequest.RequestStatus.DECLINED);
        friendRequestRepository.save(friendRequest);
    }

    @Transactional
    public List<User> getFriendsList(Integer userId) {
        User user = userService.findUser(userId);
        List<Friendship> friendships = friendshipRepository.findByUser(user);
        return friendships.stream().map(Friendship::getFriend).toList();
    }

    @Transactional
    public List<FriendRequest> getPendingRequests(Integer userId) {
        User user = userService.findUser(userId);
    return friendRequestRepository.findByReceiverAndStatus(user, FriendRequest.RequestStatus.PENDING);
    }

    @Transactional
    public void removeFriend(Integer rm_userId, Integer rm_friendId) {
        User user = userService.findUser(rm_userId);
        User friend = userService.findUser(rm_friendId);
        if (!friendshipRepository.existsByUserAndFriend(user, friend)) {
            throw new IllegalArgumentException("Users are not friends.");
        }
        friendshipRepository.deleteByUserAndFriend(user, friend);
        friendshipRepository.deleteByUserAndFriend(friend, user);
    };

    @Transactional
    public boolean areFriends(String username1, String username2) {
        User user1 = userService.findUser(username1);
        User user2 = userService.findUser(username2);
        return friendshipRepository.existsByUserAndFriend(user1, user2);
    }
}

