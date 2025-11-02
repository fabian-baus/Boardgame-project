package es.us.dp1.lx_yy_25_26.my_game.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import es.us.dp1.lx_yy_25_26.my_game.entities.Friendship;
import es.us.dp1.lx_yy_25_26.my_game.user.User;

public interface FriendshipRepository extends JpaRepository<Friendship, Long> {
    List<Friendship> findByUserId(User userId);
    boolean existsByUserAndFriend(User user, User friend);
}
