package es.us.dp1.lx_yy_25_26.my_game.repositories;

import es.us.dp1.lx_yy_25_26.my_game.entities.GamePlayer;
import org.jpatterns.jee.DataAccessObjectPattern;
import org.jpatterns.jee.ModelViewController;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

@ModelViewController.Model
@DataAccessObjectPattern.Dao
public interface GamePlayerRepository extends CrudRepository<GamePlayer, Integer> {

    @Query("select count(gp) from GamePlayer gp where gp.user.id = ?1 and gp.isWinner = true")
    int countUserWinnings(int userId);

    @Query("select m.finish, gp.isWinner from GamePlayer gp join gp.match m where gp.user.id = :userId and m.finish >= :cutoffDate order by m.finish desc")
    List<Object[]> findUserActivityAfter(@Param("userId") int userId,
                                         @Param("cutoffDate") LocalDateTime cutoffDate);

    @Query("select gp.colour, count(gp) from GamePlayer gp where gp.user.id = :userId group by gp.colour order by count(gp) desc")
    List<Object[]> findFavoriteColorByUserId(@Param("userId") int userId);

    @Query("select gp.user.username, count(gp) as wins, sum(gp.score) as points from GamePlayer gp where gp.isWinner = true group by gp.user.username order by wins desc, points desc")
    List<Object[]> findGlobalLeaderboard();

    @Query("select gp.user.username, count(gp) as wins, sum(gp.score) as points from GamePlayer gp where gp.isWinner = true group by gp.user.username order by wins desc, points desc")
    Page<Object[]> findGlobalLeaderboard(Pageable pageable);


    @Query("select gp.colour, sum(case when gp.isWinner = true then 1 else 0 end), count(gp) from GamePlayer gp join gp.match m where m.finish is not null group by gp.colour")
    List<Object[]> findGlobalColorStats();

    @Query("SELECT MAX(gp.score) FROM GamePlayer gp WHERE gp.user.id = :userId AND gp.match.finish IS NOT NULL")
    Integer findMaxScoreByUserId(@Param("userId") int userId);

    @Query("SELECT AVG(gp.score) FROM GamePlayer gp WHERE gp.user.id = :userId AND gp.match.finish IS NOT NULL")
    Double findAvgScoreByUserId(@Param("userId") int userId);
}
