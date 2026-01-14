package es.us.dp1.lx_yy_25_26.my_game.repositories;

import es.us.dp1.lx_yy_25_26.my_game.entities.GameInvite;
import org.jpatterns.jee.DataAccessObjectPattern;
import org.jpatterns.jee.ModelViewController;
import org.springframework.data.repository.CrudRepository;

import java.util.List;
import java.util.Optional;

@ModelViewController.Model
@DataAccessObjectPattern.Dao
public interface GameInviteRepository extends CrudRepository<GameInvite, Long> {
    List<GameInvite> findByRecipientUsernameOrderByCreatedAtDesc(String username);
    boolean existsBySenderUsernameAndRecipientUsernameAndMatchIdAndStatus(String sender, String recipient, Integer matchId, GameInvite.GameInviteStatus status);
    Optional<GameInvite> findByIdAndRecipientUsername(Long id, String username);
}
