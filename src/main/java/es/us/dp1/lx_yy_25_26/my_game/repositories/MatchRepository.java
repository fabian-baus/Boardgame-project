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

    @Query("select pWinner.user.username from Match m join m.players pMe join m.players pWinner where pMe.user.id = :userId and pMe.isWinner = false and pWinner.isWinner = true")
    List<String> findOpponentsWhoBeatUser(@Param("userId") int userId);

    @Query("select count(distinct p.user.id) from GamePlayer p")
    Integer countActivePlayers();
}
