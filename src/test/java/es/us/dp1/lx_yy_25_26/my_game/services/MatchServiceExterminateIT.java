package es.us.dp1.lx_yy_25_26.my_game.services;

import es.us.dp1.lx_yy_25_26.my_game.api.dto.ExterminateDto;
import es.us.dp1.lx_yy_25_26.my_game.api.dto.InvasionDto;
import es.us.dp1.lx_yy_25_26.my_game.api.dto.MatchDto;
import es.us.dp1.lx_yy_25_26.my_game.entities.BoardHex;
import es.us.dp1.lx_yy_25_26.my_game.entities.BoardSector;
import es.us.dp1.lx_yy_25_26.my_game.entities.GamePlayer;
import es.us.dp1.lx_yy_25_26.my_game.entities.Match;
import es.us.dp1.lx_yy_25_26.my_game.model.game.CommandType;
import es.us.dp1.lx_yy_25_26.my_game.model.game.GamePhase;
import es.us.dp1.lx_yy_25_26.my_game.repositories.BoardHexRepository;
import es.us.dp1.lx_yy_25_26.my_game.repositories.GamePlayerRepository;
import es.us.dp1.lx_yy_25_26.my_game.repositories.MatchRepository;
import es.us.dp1.lx_yy_25_26.my_game.user.User;
import es.us.dp1.lx_yy_25_26.my_game.user.UserRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class MatchServiceExterminateIT {

    @Autowired
    private MatchService matchService;

    @Autowired
    private MatchRepository matchRepository;

    @Autowired
    private GamePlayerRepository gamePlayerRepository;

    @Autowired
    private BoardHexRepository boardHexRepository;

    @Autowired
    private UserRepository userRepository;

    @PersistenceContext
    private EntityManager entityManager;


    @BeforeEach
    void setupSequence() {

        try {
            entityManager.createNativeQuery("ALTER SEQUENCE ENTITY_SEQUENCE RESTART WITH 1000").executeUpdate();
        } catch (Exception e) {

            System.err.println("Could not reset sequence ENTITY_SEQUENCE. Check H2/JPA configuration. Error: " + e.getMessage());
        }
    }


    @Test
    void performExterminate_resolvesSimpleBattleCorrectly() {

        User p1 = userRepository.findByUsername("player1")
            .orElseThrow(() -> new IllegalStateException("player1 not found"));
        User p2 = userRepository.findByUsername("player2")
            .orElseThrow(() -> new IllegalStateException("player2 not found"));
        User p3 = userRepository.findByUsername("player3")
            .orElseThrow(() -> new IllegalStateException("player3 not found"));

        Match match = matchService.createMatch(p1.getUsername(), "ExterminateTest", null);
        int matchId = match.getId();

        matchService.joinMatch(p2.getUsername(), matchId, null);
        matchService.joinMatch(p3.getUsername(), matchId, null);

        match = matchService.startMatch(matchId, p1.getUsername());
        match = matchRepository.findById(matchId).orElseThrow();

        GamePlayer attacker = match.getPlayers().stream()
            .filter(gp -> gp.getUser().equals(p1))
            .findFirst().orElseThrow();
        GamePlayer defender = match.getPlayers().stream()
            .filter(gp -> gp.getUser().equals(p2))
            .findFirst().orElseThrow();

        for (GamePlayer gp : match.getPlayers()) {
            var plan = new ArrayList<CommandType>();
            plan.add(CommandType.EXTERMINATE);
            plan.add(CommandType.EXPAND);
            plan.add(CommandType.EXPLORE);
            gp.setPlan(plan);
            gamePlayerRepository.save(gp);
        }


        match.setPhase(GamePhase.PERFORM_EXTERMINATE);
        match.setCardIndex(0);
        match.setCurrentPerformIndex(attacker.getPerformIndex());
        matchRepository.save(match);

        BoardSector firstSector = match.getSectors().get(0);
        BoardHex source = firstSector.getHexes().get(0);
        BoardHex target = firstSector.getHexes().get(1);

        source.setOwner(attacker);
        source.setShips(3);

        target.setLevel(1);
        target.setOwner(defender);
        target.setShips(2);
        boardHexRepository.save(source);
        boardHexRepository.save(target);


        ExterminateDto dto = new ExterminateDto(
            List.of(
                new InvasionDto(
                    target.getId(),
                    Map.of(source.getId(), 2)
                )
            )
        );


        MatchDto result = matchService.executeStrategy(
            matchId,
            dto,
            p1.getUsername(),
            CommandType.EXTERMINATE
        );


        BoardHex sourceAfter = boardHexRepository.getById(source.getId());
        BoardHex targetAfter = boardHexRepository.getById(target.getId());

        assertEquals(1, sourceAfter.getShips());
        assertEquals(attacker, sourceAfter.getOwner());

        assertEquals(0, targetAfter.getShips());
        assertNull(targetAfter.getOwner());

        assertEquals(matchId, result.matchId());
    }
}
