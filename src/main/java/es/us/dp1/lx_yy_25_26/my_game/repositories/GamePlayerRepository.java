package es.us.dp1.lx_yy_25_26.my_game.repositories;

import es.us.dp1.lx_yy_25_26.my_game.entities.GamePlayer;
import org.jpatterns.jee.DataAccessObjectPattern;
import org.jpatterns.jee.ModelViewController;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;

import java.util.List;

@ModelViewController.Model
@DataAccessObjectPattern.Dao
public interface GamePlayerRepository extends CrudRepository<GamePlayer, Integer> {

    @Query("select count(gp) from GamePlayer gp where gp.user.id = ?1 and gp.isWinner = true")
    int countUserWinnings(int userId);

    @Query("select gp.score, gp.match.round from GamePlayer gp where gp.user.id = :userId and gp.match.finish is not null")
    List<Object[]> findScoreAndRoundsByUserId(@Param("userId") int userId);

    @Query("select gp.colour, count(gp) from GamePlayer gp where gp.user.id = :userId group by gp.colour order by count(gp) desc")
    List<Object[]> findFavoriteColorByUserId(@Param("userId") int userId);

    @Query("select planItem, count(planItem) from GamePlayer gp join gp.plan planItem group by planItem order by count(planItem) desc")
    List<Object[]> findMostPlayedCardGlobal();

    @Query("select gp.user.username, count(gp) as wins, sum(gp.score) as points from GamePlayer gp where gp.isWinner = true group by gp.user.username order by wins desc, points desc")
    List<Object[]> findGlobalLeaderboard();

    @Query("select gp.colour, sum(case when gp.isWinner = true then 1 else 0 end), count(gp) from GamePlayer gp join gp.match m where m.finish is not null group by gp.colour")
    List<Object[]> findGlobalColorStats();
}
