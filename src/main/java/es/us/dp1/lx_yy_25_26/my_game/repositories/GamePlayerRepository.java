package es.us.dp1.lx_yy_25_26.my_game.repositories;

import es.us.dp1.lx_yy_25_26.my_game.entities.GamePlayer;
import es.us.dp1.lx_yy_25_26.my_game.repositories.returnTypes.GamePlayer.GlobalColourStatistics;
import es.us.dp1.lx_yy_25_26.my_game.repositories.returnTypes.GamePlayer.LeaderboardEntry;
import es.us.dp1.lx_yy_25_26.my_game.repositories.returnTypes.GamePlayer.UserActivity;
import es.us.dp1.lx_yy_25_26.my_game.repositories.returnTypes.GamePlayer.UserColourStatistics;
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

    @Query("select new es.us.dp1.lx_yy_25_26.my_game.repositories.returnTypes.GamePlayer.UserActivity(m.finish, gp.isWinner) from GamePlayer gp join gp.match m where gp.user.id = :userId and m.finish >= :cutoffDate order by m.finish desc")
    List<UserActivity> findUserActivityAfter(@Param("userId") int userId,
                                             @Param("cutoffDate") LocalDateTime cutoffDate);

    @Query("select count(DISTINCT gp1) from GamePlayer gp1, GamePlayer gp2 where gp1.user.id = ?1 and gp1.isWinner = true and gp1.match.id = gp2.match.id and gp2.isWinner = false and (gp1.score - gp2.score) <= 5")
    int countCloseCalls(int userId);

    @Query("select new es.us.dp1.lx_yy_25_26.my_game.repositories.returnTypes.GamePlayer.UserColourStatistics(gp.colour, count(gp)) from GamePlayer gp where gp.user.id = :userId group by gp.colour order by count(gp) desc")
    List<UserColourStatistics> findFavoriteColorByUserId(@Param("userId") int userId);

    @Query("select new es.us.dp1.lx_yy_25_26.my_game.repositories.returnTypes.GamePlayer.LeaderboardEntry(gp.user.username, count(gp), sum(gp.score)) from GamePlayer gp where gp.isWinner = true group by gp.user.username order by count(gp) desc, sum(gp.score) desc")
    Page<LeaderboardEntry> findGlobalLeaderboard(Pageable pageable);


    @Query("select new es.us.dp1.lx_yy_25_26.my_game.repositories.returnTypes.GamePlayer.GlobalColourStatistics(gp.colour, sum(case when gp.isWinner = true then 1 else 0 end), count(gp)) from GamePlayer gp join gp.match m where m.finish is not null group by gp.colour")
    List<GlobalColourStatistics> findGlobalColorStats();

    @Query("SELECT MAX(gp.score) FROM GamePlayer gp WHERE gp.user.id = :userId AND gp.match.finish IS NOT NULL")
    Integer findMaxScoreByUserId(@Param("userId") int userId);

    @Query("SELECT AVG(gp.score) FROM GamePlayer gp WHERE gp.user.id = :userId AND gp.match.finish IS NOT NULL")
    Double findAvgScoreByUserId(@Param("userId") int userId);
}
