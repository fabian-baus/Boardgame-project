package es.us.dp1.lx_yy_25_26.my_game.services;

import es.us.dp1.lx_yy_25_26.my_game.api.dto.PlacingDto;
import es.us.dp1.lx_yy_25_26.my_game.api.dto.SectorDto;
import es.us.dp1.lx_yy_25_26.my_game.entities.BoardHex;
import es.us.dp1.lx_yy_25_26.my_game.entities.BoardSector;
import es.us.dp1.lx_yy_25_26.my_game.entities.GamePlayer;
import es.us.dp1.lx_yy_25_26.my_game.entities.Match;
import es.us.dp1.lx_yy_25_26.my_game.exceptions.AccessDeniedException;
import es.us.dp1.lx_yy_25_26.my_game.model.game.GamePhase;
import es.us.dp1.lx_yy_25_26.my_game.repositories.BoardHexRepository;
import es.us.dp1.lx_yy_25_26.my_game.repositories.BoardSectorRepository;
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
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class BoardServiceTests {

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

    @BeforeEach
    void setupSequence() {
        boardService = new BoardService(boardHexRepository, boardSectorRepository, sectorTemplateService);
    }

    @Test
    void testIfPopulateStandardLayoutReturnsCorrectAmountOfSectorsAndHexes() {
        Match match = new Match();
        List<BoardSector> sectors = boardService.populateStandardLayout(match);

        assertEquals(9, sectors.size());

        for (BoardSector sector : sectors) {
            int size = sector.getHexes().size();
            assertTrue(size >= 4 && size <= 6);
            for (BoardHex hex : sector.getHexes()) {
                assertNotNull(hex.getSector());
                assertNotNull(hex.getHexDefX());
                assertNotNull(hex.getHexDefY());
            }
        }
    }

    @Test // if this test fails it may be due to randomness, rerun to confimr
    void testIfPopulateStandardLayoutIsRandomized() {
        Match match1 = new Match();
        List<BoardSector> sectors1 = boardService.populateStandardLayout(match1);

        List<Integer> allLevels1 = sectors1.stream()
            .sorted(Comparator.comparingInt(BoardSector::getBoardIndex))
            .flatMap(s -> s.getHexes().stream().map(BoardHex::getLevel))
            .collect(Collectors.toList());

        boolean isDifferent = false;

        //10 here is not guaranteed to find a different layout, but the probability of failure is extremely low
        for (int i = 0; i < 10; i++) {
            Match match2 = new Match();
            List<BoardSector> sectors2 = boardService.populateStandardLayout(match2);

            List<Integer> allLevels2 = sectors2.stream()
                .sorted(Comparator.comparingInt(BoardSector::getBoardIndex))
                .flatMap(s -> s.getHexes().stream().map(BoardHex::getLevel))
                .collect(Collectors.toList());

            if (!allLevels1.equals(allLevels2)) {
                isDifferent = true;
                break;
            }
        }

        assertTrue(isDifferent);
    }

    @Test
    void testGetMatchSectorOrdering() {
        Match match = new Match();
        match.setId(1);
        match = matchRepository.save(match);

        List<BoardSector> originalSectors = boardService.populateStandardLayout(match);
        boardSectorRepository.saveAll(originalSectors);

        SectorDto dto = boardService.getMatchSectorOrdering(match.getId(), new SectorDto());

        assertEquals(originalSectors.size(), dto.getBoardSectors().size());

        originalSectors.sort(Comparator.comparingInt(BoardSector::getBoardIndex));
        List<BoardSector> retrievedSectors = dto.getBoardSectors();

        for (int i = 0; i < originalSectors.size(); i++) {
            BoardSector original = originalSectors.get(i);
            BoardSector retrieved = retrievedSectors.get(i);

            assertEquals(original.getBoardIndex(), retrieved.getBoardIndex());
            assertEquals(original.getTemplateName(), retrieved.getTemplateName());
        }

        assertNotNull(dto.getSectorTemplates());
        assertFalse(dto.getSectorTemplates().isEmpty());
    }

    @Test
    void testPlaceInitialShips() {
        Match match = new Match();
        match.setPhase(GamePhase.INITIAL_PLACING);
        match = matchRepository.save(match);

        User user = new User();
        user.setUsername("testUser");
        user = userRepository.save(user);

        GamePlayer gp = new GamePlayer();
        gp.setUser(user);
        gp.setMatch(match);
        gp = gamePlayerRepository.save(gp);

        match.getPlayers().add(gp);

        List<BoardSector> sectors = boardService.populateStandardLayout(match);
        BoardHex hex1 = sectors.get(0).getHexes().get(0);

        hex1.setLevel(1);
        hex1 = boardHexRepository.save(hex1);

        PlacingDto placingDto = new PlacingDto(new ArrayList<>(List.of(hex1)));

        assertEquals(0, hex1.getShips());

        boardService.placeInitalShips(match, placingDto, user);

        BoardHex updatedHex = boardHexRepository.findById(hex1.getId()).orElseThrow();

        assertEquals(2, updatedHex.getShips());
        assertEquals(gp.getId(), updatedHex.getOwner().getId());
    }

    @Test
    void testPlaceExpandShips() {
        Match match = new Match();
        match.setPhase(GamePhase.PERFORM_EXPAND);
        match = matchRepository.save(match);

        User user1 = userRepository.save(new User());
        User user2 = userRepository.save(new User());

        final GamePlayer player1 = new GamePlayer();
        player1.setUser(user1);
        player1.setMatch(match);
        gamePlayerRepository.save(player1);

        GamePlayer player2 = new GamePlayer();
        player2.setUser(user2);
        player2.setMatch(match);
        player2 = gamePlayerRepository.save(player2);

        match.getPlayers().add(player1);
        match.getPlayers().add(player2);

        List<BoardSector> sectors = boardService.populateStandardLayout(match);
        BoardHex hex1 = sectors.get(0).getHexes().get(0);

        hex1.setOwner(player2);
        hex1.setLevel(1);
        hex1.setShips(1);
        hex1 = boardHexRepository.save(hex1);

        PlacingDto placingDto = new PlacingDto(new ArrayList<>(List.of(hex1)));

        assertThrows(AccessDeniedException.class, () -> {
            boardService.placeExpandShips(placingDto, player1);
        });

        hex1.setOwner(player1);
        hex1 = boardHexRepository.save(hex1);

        boardService.placeExpandShips(placingDto, player1);

        BoardHex updatedHex = boardHexRepository.findById(hex1.getId()).orElseThrow();
        assertEquals(2, updatedHex.getShips());
        assertEquals(player1.getId(), updatedHex.getOwner().getId());
    }

    @Test
    void testSustainShips() {
        Match match = new Match();
        match.setPhase(GamePhase.EXPLOIT_SUSTAIN);
        match = matchRepository.save(match);

        GamePlayer p1 = gamePlayerRepository.save(new GamePlayer());
        p1.setMatch(match);
        match.getPlayers().add(p1);

        List<BoardSector> sectors = boardService.populateStandardLayout(match);

        BoardHex hexOK = sectors.get(0).getHexes().get(0);
        hexOK.setLevel(1);
        hexOK.setShips(2);
        hexOK.setOwner(p1);
        boardHexRepository.save(hexOK);

        BoardHex hexOver = sectors.get(0).getHexes().get(1);
        hexOver.setLevel(0);
        hexOver.setShips(5);
        hexOver.setOwner(p1);
        boardHexRepository.save(hexOver);

        boolean gameEnded = boardService.sustainShips(match);

        BoardHex resultOK = boardHexRepository.findById(hexOK.getId()).orElseThrow();
        BoardHex resultOver = boardHexRepository.findById(hexOver.getId()).orElseThrow();

        assertEquals(2, resultOK.getShips());
        assertEquals(1, resultOver.getShips());
        assertFalse(gameEnded);
    }

    @Test
    void testSustainShipsElimination() {
        Match match = new Match();
        match = matchRepository.save(match);

        GamePlayer p1 = gamePlayerRepository.save(new GamePlayer());
        p1.setMatch(match);
        match.getPlayers().add(p1);

        List<BoardSector> sectors = boardService.populateStandardLayout(match);

        for(BoardSector s : sectors) {
            for(BoardHex h : s.getHexes()) {
                h.setOwner(null);
                h.setShips(0);
                boardHexRepository.save(h);
            }
        }

        boolean gameEnded = boardService.sustainShips(match);
        assertTrue(gameEnded);
    }

    @Test
    void testScoreSector() {
        Match match = new Match();
        match = matchRepository.save(match);
        GamePlayer p1 = gamePlayerRepository.save(new GamePlayer());

        List<BoardSector> sectors = boardService.populateStandardLayout(match);
        BoardSector sector = sectors.get(0);

        BoardHex h1 = sector.getHexes().get(0);
        h1.setLevel(2);
        h1.setOwner(p1);

        BoardHex h2 = sector.getHexes().get(1);
        h2.setLevel(1);
        h2.setOwner(p1);

        BoardHex h3 = sector.getHexes().get(2);
        h3.setLevel(1);
        h3.setOwner(null);

        boardHexRepository.saveAll(List.of(h1, h2, h3));

        int score = boardService.scoreSector(sector, p1, false);
        assertEquals(3, score);

        int finalScore = boardService.scoreSector(sector, p1, true);
        assertEquals(6, finalScore);
    }

    @Test
    void testGetHexById() {
        Match match = new Match();
        match = matchRepository.save(match);
        List<BoardSector> sectors = boardService.populateStandardLayout(match);
        BoardHex originalHex = sectors.get(0).getHexes().get(0);

        BoardHex retrievedHex = boardService.getHexById(originalHex.getId());

        assertNotNull(retrievedHex);
        assertEquals(originalHex.getId(), retrievedHex.getId());
    }
}
