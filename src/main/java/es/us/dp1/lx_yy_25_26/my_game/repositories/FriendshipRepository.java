package es.us.dp1.lx_yy_25_26.my_game.repositories;

import java.util.List;

import org.jpatterns.jee.DataAccessObjectPattern;
import org.jpatterns.jee.ModelViewController;
import org.springframework.data.repository.CrudRepository;

import es.us.dp1.lx_yy_25_26.my_game.entities.Friendship;
import es.us.dp1.lx_yy_25_26.my_game.user.User;

@ModelViewController.Model
@DataAccessObjectPattern.Dao
public interface FriendshipRepository extends CrudRepository<Friendship, Long> {
    List<Friendship> findByUser(User user);
    boolean existsByUserAndFriend(User user, User friend);
    void deleteByUserAndFriend(User user, User friend);
}
