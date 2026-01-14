package es.us.dp1.lx_yy_25_26.my_game.repositories;

import es.us.dp1.lx_yy_25_26.my_game.entities.Match;
import org.jpatterns.jee.DataAccessObjectPattern;
import org.jpatterns.jee.ModelViewController;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

@ModelViewController.Model
@DataAccessObjectPattern.Dao
public interface MatchRepository extends CrudRepository<Match, Integer> {

    List<Match> findByName(String name);

    List<Match> findAll();

    Optional<Match> findById(int id);

    @Query("select count(distinct m) from Match m join m.players p where p.user.id = ?1 and m.finish is not null")
    int countMatchByUserId(int userId);

    @Query("select m from Match m join m.players p where p.user.id = :userId and m.finish is not null")
    List<Match> findFinishedMatchesByUserId(@Param("userId") int userId);

    @Query("select m from Match m where m.finish is not null")
    List<Match> findAllFinishedMatches();

    @Query("select pWinner.user.username from Match m join m.players pMe join m.players pWinner where pMe.user.id = :userId and pMe.isWinner = false and pWinner.isWinner = true group by pWinner.user.username order by count(m) desc")
    List<String> findNemesis(@Param("userId") int userId);

    @Query("select count(distinct p.user.id) from GamePlayer p")
    Integer countActivePlayers();

    @Query(value = "SELECT AVG(TIMESTAMPDIFF(SECOND, m.start, m.finish)) FROM Match m WHERE m.finish IS NOT NULL", nativeQuery = true)
    Double getGlobalAvgDurationSeconds();

    @Query(value = "SELECT SUM(TIMESTAMPDIFF(SECOND, m.start, m.finish)) FROM Match m JOIN game_player gp ON m.id = gp.match_id WHERE gp.user_id = :userId AND m.finish IS NOT NULL", nativeQuery = true)
    Long getUserTotalPlayTimeSeconds(@Param("userId") int userId);

    @Query(value = "SELECT AVG(TIMESTAMPDIFF(SECOND, m.start, m.finish)) FROM Match m JOIN game_player gp ON m.id = gp.match_id WHERE gp.user_id = :userId AND m.finish IS NOT NULL", nativeQuery = true)
    Double getUserAvgGameDurationSeconds(@Param("userId") int userId);

    @Query(value = "SELECT MIN(TIMESTAMPDIFF(SECOND, m.start, m.finish)) FROM Match m JOIN game_player gp ON m.id = gp.match_id WHERE gp.user_id = :userId AND gp.is_winner = true AND m.finish IS NOT NULL", nativeQuery = true)
    Long getUserFastestWinSeconds(@Param("userId") int userId);
}
