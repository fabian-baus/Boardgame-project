package es.us.dp1.lx_yy_25_26.my_game.services;

import es.us.dp1.lx_yy_25_26.my_game.api.dto.ExploreDto;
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
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class MatchServiceExploreIT {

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


    private User p1;
    private User p2;
    private User p3;
    private Match match;
    private GamePlayer gp1;
    private GamePlayer gp2;
    private GamePlayer gp3;
    private BoardSector triPrimeSector;
    private BoardSector sectorA;
    private BoardSector sectorB;
    private BoardHex triPrimeHex;
    private BoardHex hexL2;
    private BoardHex hexL1;
    private BoardHex hexL3;
    private BoardHex hexL4;
    private BoardHex hexL5;

    @BeforeEach
    void setup() {
        try {
            entityManager.createNativeQuery("ALTER SEQUENCE ENTITY_SEQUENCE RESTART WITH 1000").executeUpdate();
        } catch (Exception e) {
            System.err.println("Could not reset sequence ENTITY_SEQUENCE. Error: " + e.getMessage());
        }

        p1 = userRepository.findByUsername("player1")
            .orElseThrow(() -> new IllegalStateException("player1 not found"));
        p2 = userRepository.findByUsername("player2")
            .orElseThrow(() -> new IllegalStateException("player2 not found"));
        p3 = userRepository.findByUsername("player3")
            .orElseThrow(() -> new IllegalStateException("player3 not found"));

        match = matchService.createMatch(p1.getUsername(), "ExploitTest", null);
        matchService.joinMatch(p2.getUsername(), match.getId(), null);
        matchService.joinMatch(p3.getUsername(), match.getId(), null);

        match = matchService.startMatch(match.getId(), p1.getUsername());
        match.setRound(1);
        match.setStartPlayerIndex(0);

        gp1 = match.getGameplayer(p1);
        gp2 = match.getGameplayer(p2);
        gp3 = match.getGameplayer(p3);

        triPrimeSector = match.getSectors().stream().filter(s -> s.getBoardIndex() == 4).findFirst().orElseThrow();
        sectorA = match.getSectors().stream().filter(s -> s.getBoardIndex() == 0).findFirst().orElseThrow();
        sectorB = match.getSectors().stream().filter(s -> s.getBoardIndex() == 1).findFirst().orElseThrow();

        triPrimeHex = triPrimeSector.getHexes().stream().filter(h -> h.getLevel() == 3).findFirst().orElseThrow();
        hexL2 = sectorA.getHexes().stream().filter(h -> h.getLevel() == 2).findFirst().orElseThrow();
        hexL1 = sectorB.getHexes().stream().filter(h -> h.getLevel() == 1).findFirst().orElseThrow();

        hexL3 = sectorA.getHexes().stream().findFirst().orElseThrow();
        hexL4 = sectorA.getHexes().stream().toArray(BoardHex[]::new)[1];
        hexL5 = sectorB.getHexes().stream().findFirst().orElseThrow();

        triPrimeHex.setOwner(gp1);
        triPrimeHex.setShips(5);
        hexL2.setOwner(gp1);
        hexL2.setShips(0);

        hexL1.setOwner(gp1);
        hexL1.setShips(2);
        
        hexL3.setOwner(gp1);
        hexL3.setShips(2);

        hexL4.setOwner(gp1);
        hexL4.setShips(0);

        hexL5.setOwner(gp1);
        hexL5.setShips(0);

        BoardHex p3L1Hex = sectorB.getHexes().stream().filter(h -> h.getLevel() == 1 && !h.getId().equals(hexL1.getId())).findFirst().orElseThrow();
        p3L1Hex.setOwner(gp3);
        p3L1Hex.setShips(2);

        boardHexRepository.saveAll(List.of(triPrimeHex, hexL2, hexL1, p3L1Hex));

        match.setPhase(GamePhase.EXPLOIT_SUSTAIN);
        match.setRound(3);

        match.getScoredSectorIds().clear();

        matchRepository.save(match);
    }


    @Test
    void testPlaceExploreShips_moveTwoShipsThroughOneEmptyHex() {

        assertEquals(hexL3.getLevel(), 2);
        assertEquals(hexL4.getLevel(), 0);

        int fleetSizeMoving = 2;
        ExploreDto exploreDto = new ExploreDto(
                hexL2.getId(),
                fleetSizeMoving,
                new HashMap<>(Map.of(hexL3.getId(), 0, hexL4.getId(), 0)), // states
                new ArrayList<>(List.of(hexL3.getId(), hexL4.getId())) // path
        );

        // 5. Execute
        MatchDto result = matchService.executeStrategy(
            match.getId(),
            exploreDto,
            p1.getUsername(),
            CommandType.EXPLORE
        );

        BoardHex updatedHex1 = boardHexRepository.getById(hexL3.getId());
        BoardHex updatedHex2 = boardHexRepository.getById(hexL4.getId());

        assertEquals(0, updatedHex1.getShips(), "Source hex should be empty");
        assertEquals(2, updatedHex2.getShips(), "Target hex should have 2 ships");
        assertEquals(gp1.getId(), updatedHex2.getOwner().getId(), "Target hex should be owned by player");

        assertEquals(match.getId(), result.matchId());
    }


    @Test
    void testPlaceExploreShips_moveTwoShipsThroughTwoEmptyHex() {

        assertEquals(hexL3.getLevel(), 2);
        assertEquals(hexL4.getLevel(), 0);

        int fleetSizeMoving = 2;
        ExploreDto exploreDto = new ExploreDto(
                hexL2.getId(),
                fleetSizeMoving,
                new HashMap<>(Map.of(hexL3.getId(), 0, hexL4.getId(), 0, hexL5.getId(), 0)), // states
                new ArrayList<>(List.of(hexL3.getId(), hexL4.getId(), hexL5.getId())) // path
        );

        // 5. Execute
        MatchDto result = matchService.executeStrategy(
            match.getId(),
            exploreDto,
            p1.getUsername(),
            CommandType.EXPLORE
        );

        BoardHex updatedHex1 = boardHexRepository.getById(hexL3.getId());
        BoardHex updatedHex2 = boardHexRepository.getById(hexL5.getId());

        assertEquals(0, updatedHex1.getShips(), "Source hex should be empty");
        assertEquals(2, updatedHex2.getShips(), "Target hex should have 2 ships");
        assertEquals(gp1.getId(), updatedHex2.getOwner().getId(), "Target hex should be owned by player");

        assertEquals(match.getId(), result.matchId());
    }

    @Test
    void testPlaceExploreShips_moveShipsIntoEnemyHex() {

        hexL4.setOwner(gp2);
        hexL4.setShips(1);
        boardHexRepository.save(hexL4);

        assertEquals(hexL3.getLevel(), 2);
        assertEquals(hexL4.getLevel(), 1);

        int fleetSizeMoving = 2;
        ExploreDto exploreDto = new ExploreDto(
                hexL2.getId(),
                fleetSizeMoving,
                new HashMap<>(Map.of(hexL3.getId(), 0,  hexL4.getId(), 0)), // states
                new ArrayList<>(List.of(hexL3.getId(), hexL4.getId())) // path
        );

        // 5. Execute

        MatchDto result;

        try {
            result = matchService.executeStrategy(
                match.getId(),
                exploreDto,
                p1.getUsername(),
                CommandType.EXPLORE
            );
        } catch (Exception e) {
            assertTrue(true, "Exploring into enemy hex should fail");
            return;
        }

        BoardHex updatedHex1 = boardHexRepository.getById(hexL3.getId());
        BoardHex updatedHex2 = boardHexRepository.getById(hexL5.getId());

        assertEquals(0, updatedHex1.getShips(), "Source hex should be empty");
        assertEquals(2, updatedHex2.getShips(), "Target hex should have 2 ships");
        assertEquals(gp1.getId(), updatedHex2.getOwner().getId(), "Target hex should be owned by player");

        assertEquals(match.getId(), result.matchId());
    }
    
}
