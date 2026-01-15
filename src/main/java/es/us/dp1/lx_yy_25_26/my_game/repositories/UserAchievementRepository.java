package es.us.dp1.lx_yy_25_26.my_game.repositories;

import es.us.dp1.lx_yy_25_26.my_game.statistic.Achievement;
import es.us.dp1.lx_yy_25_26.my_game.statistic.UserAchievement;
import es.us.dp1.lx_yy_25_26.my_game.user.User;
import org.jpatterns.jee.DataAccessObjectPattern;
import org.jpatterns.jee.ModelViewController;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

@ModelViewController.Model
@DataAccessObjectPattern.Dao
public interface UserAchievementRepository extends JpaRepository<UserAchievement, Long> {

    List<UserAchievement> findByUser(User user);

    List<UserAchievement> findAllByUser(User user);

    Optional<UserAchievement> findByUserAndAchievement(User user, Achievement achievement);

    boolean existsByUserAndAchievement(User user, Achievement achievement);
}