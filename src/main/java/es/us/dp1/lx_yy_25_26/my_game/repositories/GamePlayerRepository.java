package es.us.dp1.lx_yy_25_26.my_game.repositories;

import es.us.dp1.lx_yy_25_26.my_game.entities.GamePlayer;
import org.jpatterns.jee.DataAccessObjectPattern;
import org.jpatterns.jee.ModelViewController;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;

@ModelViewController.Model
@DataAccessObjectPattern.Dao
public interface GamePlayerRepository extends CrudRepository<GamePlayer, Integer> {

    @Query("select count(gp) from GamePlayer gp where gp.user.id = ?1 and gp.isWinner = true")
    public int countUserWinnings(int userId);
}
