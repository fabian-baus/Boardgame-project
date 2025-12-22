package es.us.dp1.lx_yy_25_26.my_game.repositories;
import es.us.dp1.lx_yy_25_26.my_game.entities.ChatMessage;
import es.us.dp1.lx_yy_25_26.my_game.user.User;
import org.jpatterns.jee.DataAccessObjectPattern;
import org.jpatterns.jee.ModelViewController;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;

import java.util.List;

@ModelViewController.Model
@DataAccessObjectPattern.Dao
public interface ChatMessageRepository extends CrudRepository<ChatMessage, Integer> {

    List<ChatMessage> findByRecipientIsNullAndMatchIsNullOrderByTimestampAsc();

    @Query("SELECT m FROM ChatMessage m " +
        "WHERE (m.sender = :a AND m.recipient = :b) " +
        "   OR (m.sender = :b AND m.recipient = :a) " +
        "ORDER BY m.timestamp ASC")

    List<ChatMessage> findDirectMessages(@Param("a") User a, @Param("b") User b);

    List<ChatMessage> findChatMessagesByMatchId(Integer matchId);
}
