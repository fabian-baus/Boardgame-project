package es.us.dp1.lx_yy_25_26.my_game.services;

import es.us.dp1.lx_yy_25_26.my_game.api.dto.ExterminateDto;
import es.us.dp1.lx_yy_25_26.my_game.api.dto.InvasionDto;
import es.us.dp1.lx_yy_25_26.my_game.api.dto.MatchDto;
import es.us.dp1.lx_yy_25_26.my_game.entities.BoardHex;
import es.us.dp1.lx_yy_25_26.my_game.entities.BoardSector;
import es.us.dp1.lx_yy_25_26.my_game.entities.GamePlayer;
import es.us.dp1.lx_yy_25_26.my_game.entities.Match;
import es.us.dp1.lx_yy_25_26.my_game.exceptions.AccessDeniedException;
import es.us.dp1.lx_yy_25_26.my_game.model.game.CommandType;
import es.us.dp1.lx_yy_25_26.my_game.model.game.GamePhase;
import es.us.dp1.lx_yy_25_26.my_game.repositories.BoardHexRepository;
import es.us.dp1.lx_yy_25_26.my_game.repositories.BoardSectorRepository;
import es.us.dp1.lx_yy_25_26.my_game.repositories.GamePlayerRepository;
import es.us.dp1.lx_yy_25_26.my_game.repositories.MatchRepository;
import es.us.dp1.lx_yy_25_26.my_game.user.Authorities;
import es.us.dp1.lx_yy_25_26.my_game.user.User;
import es.us.dp1.lx_yy_25_26.my_game.user.UserRepository;
import es.us.dp1.lx_yy_25_26.my_game.api.dto.SectorDto;
import es.us.dp1.lx_yy_25_26.my_game.api.dto.PlacingDto;
import es.us.dp1.lx_yy_25_26.my_game.api.dto.ExploreDto;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class BoardServiceTests {

    @Autowired
    private MatchService matchService;

    @Autowired
    private MatchRepository matchRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private GamePlayerRepository gamePlayerRepository;

    @Autowired
    private BoardHexRepository boardHexRepository;

    @Autowired
    private BoardSectorRepository boardSectorRepository;

    @Autowired
    private SectorTemplateService sectorTemplateService;

    private BoardService boardService;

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

    @BeforeEach
    void setupSequence() {
        boardService = new BoardService(boardHexRepository, boardSectorRepository, sectorTemplateService);  
    }

    @Test
    void testIfPopulateStandardLayoutReturnsCorrectAmountOfSectorsAndHexes() {

        Match match = new Match();

        List<BoardSector> sectors = boardService.populateStandardLayout(match);

        assertEquals(9, sectors.size(), "There should be 9 sectors in the standard layout");
        
        for (BoardSector sector : sectors) {
            int size = sector.getHexes().size();
            assertTrue(size >= 4 && size <= 6, "Each sector must have between 4 and 6 hexes");
        }
    }

    @Test
    void testIfPopulateStandardLayoutIsRandomized() {
        Match match1 = new Match();
        Match match2 = new Match();

        List<BoardSector> sectors1 = boardService.populateStandardLayout(match1);
        List<BoardSector> sectors2 = boardService.populateStandardLayout(match2);

        boolean layoutsAreDifferent = false;

        for (int i = 0; i < sectors1.size(); i++) {
            BoardSector sector1 = sectors1.get(i);
            BoardSector sector2 = sectors2.get(i);

            if (sector1.getBoardIndex() != sector2.getBoardIndex()) {
                layoutsAreDifferent = true;
                break;
            }
        }

        assertTrue(layoutsAreDifferent, "The two standard layouts should be different due to randomization");
    }

    @Test
    void testGetMatchSectorOrdering() {

        Match match = new Match();
        match.setId(1);
        
        List<BoardSector> originalSectors = boardService.populateStandardLayout(match);

        SectorDto dto = boardService.getMatchSectorOrdering(1, new SectorDto());

        assertEquals(originalSectors.size(), dto.getBoardSectors().size());

        originalSectors.sort(Comparator.comparingInt(BoardSector::getBoardIndex));

        for (int i = 0; i < originalSectors.size(); i++) {
            BoardSector original = originalSectors.get(i);
            BoardSector retrieved = dto.getBoardSectors().get(i);

            assertEquals(original.getBoardIndex(), retrieved.getBoardIndex());
            assertEquals(original.getTemplateName(), retrieved.getTemplateName());
        }
    }

    @Test
    void testPlaceInitialShips() {
        Match match = new Match();
        match.setId(2);
        match.setPhase(GamePhase.INITIAL_PLACING);
        User user = new User();
        user.setId(1);
        GamePlayer gp = new GamePlayer();
        gp.setId(1);
        match.getPlayers().add(gp);
        gp.setUser(user);
        gp.setMatch(match);

        List<BoardSector> sectors = boardService.populateStandardLayout(match);

        BoardHex hex1 = sectors.get(0).getHexes().get(0);

        if (hex1.getLevel() != 1)    {
            hex1.setLevel(1); // Ensure it's a system hex for the test
        }
        PlacingDto placingDto = new PlacingDto(new ArrayList<>(List.of(hex1)));

        assertEquals(0, hex1.getShips(), "Initially, hex should have 0 ships");
        boardService.placeInitalShips(match, placingDto, user);
        assertEquals(2, hex1.getShips(), "After placing initial ships, hex should have 2 ships");
        assertEquals(match.getGameplayer(user), hex1.getOwner(), "Hex owner should be the game player associated with the user");
    }

    @Test
    void testPlaceExpandShips() {
        Match match = new Match();
        match.setId(2);
        match.setPhase(GamePhase.PERFORM_EXPAND);
        User user = new User();
        user.setId(1);
        GamePlayer player = new GamePlayer();
        player.setId(1);
        GamePlayer player2 = new GamePlayer();
        player2.setId(7);
        match.getPlayers().add(player);
        match.getPlayers().add(player2);
        player.setUser(user);
        player.setMatch(match);
        player2.setMatch(match);

        List<BoardSector> sectors = boardService.populateStandardLayout(match);

        BoardHex hex1 = sectors.get(0).getHexes().get(0);
        hex1.setOwner(player2);

        if (hex1.getLevel() != 1)    {
            hex1.setLevel(1);
        }
        hex1.setShips(1);

        PlacingDto placingDto = new PlacingDto(new ArrayList<>(List.of(hex1)));

        try {
            boardService.placeExpandShips(placingDto, player);
            fail("PlaceExpandShips should fail when placing on a hex not owned by the player");
        } catch (AccessDeniedException e) {
            assertTrue(true);
        }

        hex1.setOwner(player);

        boardService.placeExpandShips(placingDto, player);
        assertEquals(2, hex1.getShips(), "After placing expand ship, hex should have 2 ship");
        assertEquals(player, hex1.getOwner(), "Hex owner should be the player who placed the ship");

        boardService.placeExpandShips(placingDto, player);
        assertEquals(3, hex1.getShips(), "After placing another expand ship, hex should have 3 ships");

    }


    @Test
    void testPlaceExploreShips() {

        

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
        hexL2 = sectorA.getHexes().get(1);
        hexL1 = sectorA.getHexes().get(0);

        triPrimeHex.setOwner(gp1);
        triPrimeHex.setShips(5);
        hexL2.setShips(0);

        hexL1.setOwner(gp1);
        hexL1.setShips(2);

        BoardHex p3L1Hex = sectorB.getHexes().stream().filter(h -> h.getLevel() == 1 && !h.getId().equals(hexL1.getId())).findFirst().orElseThrow();
        p3L1Hex.setOwner(gp3);
        p3L1Hex.setShips(2);

        boardHexRepository.saveAll(List.of(triPrimeHex, hexL2, hexL1, p3L1Hex));

        match.setPhase(GamePhase.EXPLOIT_SUSTAIN);
        match.setRound(3);

        match.getScoredSectorIds().clear();

        matchRepository.save(match);

        int fleetSizeMoving = 2;
        ExploreDto exploreDto = new ExploreDto(
                hexL2.getId(),      // destination
                fleetSizeMoving,   // ships arriving (FIXED)
                new HashMap<>(Map.of(hexL1.getId(), 0, hexL2.getId(), 2)), // states
                new ArrayList<>(List.of(hexL1.getId(), hexL2.getId())) // path
        );

        // 5. Execute
        boardService.placeExploreShips(exploreDto, gp1);

        BoardHex updatedHex1 = boardHexRepository.getById(hexL1.getId());
        BoardHex updatedHex2 = boardHexRepository.getById(hexL2.getId());

        assertEquals(0, updatedHex1.getShips(), "Source hex should be empty");
        assertEquals(2, updatedHex2.getShips(), "Target hex should have 2 ships");
        assertEquals(gp1.getId(), updatedHex2.getOwner().getId(), "Target hex should be owned by player");
    }



}