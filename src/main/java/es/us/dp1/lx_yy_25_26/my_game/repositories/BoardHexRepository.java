package es.us.dp1.lx_yy_25_26.my_game.repositories;

import es.us.dp1.lx_yy_25_26.my_game.entities.BoardHex;
import org.jpatterns.jee.DataAccessObjectPattern;
import org.jpatterns.jee.ModelViewController;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;

import java.util.Collection;
import java.util.List;

@ModelViewController.Model
@DataAccessObjectPattern.Dao
public interface BoardHexRepository extends CrudRepository<BoardHex, Long> {
    BoardHex getById(Integer id);
    List<BoardHex> findByIdIn(Collection<Integer> ids);
    @Modifying
    @Query("UPDATE BoardHex h SET h.alreadyMovedShips = 0 WHERE h.sector.match.id = :matchId")
    void resetExhaustedShipsForMatch(int matchId);
}
