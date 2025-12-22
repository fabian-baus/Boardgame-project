package es.us.dp1.lx_yy_25_26.my_game.repositories;

import java.util.List;
import java.util.Optional;

import org.jpatterns.jee.DataAccessObjectPattern;
import org.jpatterns.jee.ModelViewController;
import org.springframework.data.repository.CrudRepository;

import es.us.dp1.lx_yy_25_26.my_game.entities.FriendRequest;
import es.us.dp1.lx_yy_25_26.my_game.user.User;

@ModelViewController.Model
@DataAccessObjectPattern.Dao
public interface FriendRequestRepository extends CrudRepository<FriendRequest, Long> {
    List<FriendRequest> findByReceiverAndStatus(User receiver, FriendRequest.RequestStatus status);
    List<FriendRequest> findBySenderAndStatus(User sender, FriendRequest.RequestStatus status);
    Optional<FriendRequest> findBySenderAndReceiver(User sender, User receiver);

}


