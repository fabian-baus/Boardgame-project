package es.us.dp1.lx_yy_25_26.my_game.repositories;

import es.us.dp1.lx_yy_25_26.my_game.entities.BoardHex;
import org.springframework.data.repository.CrudRepository;

public interface BoardHexRepository extends CrudRepository<BoardHex, Long> {
    BoardHex getById(Integer id);
}
