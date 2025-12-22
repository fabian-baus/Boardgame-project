package es.us.dp1.lx_yy_25_26.my_game.repositories;


import es.us.dp1.lx_yy_25_26.my_game.entities.Match;
import org.jpatterns.jee.DataAccessObjectPattern;
import org.jpatterns.jee.ModelViewController;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;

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
}
