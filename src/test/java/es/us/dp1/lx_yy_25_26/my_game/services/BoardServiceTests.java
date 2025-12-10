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



}