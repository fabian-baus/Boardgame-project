package es.us.dp1.lx_yy_25_26.my_game.repositories;


import es.us.dp1.lx_yy_25_26.my_game.entities.Match;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;

import java.util.List;
import java.util.Optional;

public interface MatchRepository extends CrudRepository<Match, Integer> {
    List<Match> findByName(String name);
    List<Match> findAll();
    Optional<Match> findById(int id);
}
