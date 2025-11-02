package es.us.dp1.lx_yy_25_26.my_game.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import es.us.dp1.lx_yy_25_26.my_game.entities.FriendRequest;
import es.us.dp1.lx_yy_25_26.my_game.user.User;


public interface FriendRequestRepository extends JpaRepository<FriendRequest, Long> {
    List<FriendRequest> findByReceiverAndStatus(User receiverId, FriendRequest.RequestStatus status);
    List<FriendRequest> findBySenderAndStatus(User senderId, FriendRequest.RequestStatus status);
    Optional<FriendRequest> findBySenderAndReceiver(User senderId, User receiverId);
}


