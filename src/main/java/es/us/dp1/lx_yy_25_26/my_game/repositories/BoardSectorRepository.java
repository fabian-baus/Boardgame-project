package es.us.dp1.lx_yy_25_26.my_game.repositories;

import es.us.dp1.lx_yy_25_26.my_game.entities.BoardSector;
import org.springframework.data.repository.CrudRepository;

import java.util.List;

public interface BoardSectorRepository extends CrudRepository<BoardSector, Long> {
    List<BoardSector> findByMatchIdOrderByBoardIndexAsc(int matchId);
}
