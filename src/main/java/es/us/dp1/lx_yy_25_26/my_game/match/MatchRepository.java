package es.us.dp1.lx_yy_25_26.my_game.match;


import org.springframework.data.repository.CrudRepository;

import java.util.List;

public interface MatchRepository extends CrudRepository<Match, Integer> {
    List<Match> findByName(String name);
    List<Match> findAll();
}
