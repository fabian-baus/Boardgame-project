package es.us.dp1.lx_yy_25_26.my_game.repositories;

import es.us.dp1.lx_yy_25_26.my_game.entities.BoardHex;
import org.springframework.data.repository.CrudRepository;

import java.util.Collection;
import java.util.List;

public interface BoardHexRepository extends CrudRepository<BoardHex, Long> {
    BoardHex getById(Integer id);
    List<BoardHex> findByIdIn(Collection<Integer> ids);
}
