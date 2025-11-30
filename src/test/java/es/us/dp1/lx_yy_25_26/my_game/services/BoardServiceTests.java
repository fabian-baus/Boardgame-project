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
import es.us.dp1.lx_yy_25_26.my_game.repositories.BoardSectorRepository;
import es.us.dp1.lx_yy_25_26.my_game.repositories.MatchRepository;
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
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class BoardServiceTests {


    @Autowired
    private BoardHexRepository boardHexRepository;

    @Autowired
    private BoardSectorRepository boardSectorRepository;

    @Autowired
    private SectorTemplateService sectorTemplateService;

    private BoardService boardService;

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
        List<BoardSector> sectors = boardService.populateStandardLayout(match);

        SectorDto dto = boardService.getMatchSectorOrdering(1, new SectorDto());

        for (int i = 0; i < sectors.size(); i++) {
            BoardSector sector = sectors.get(i);
            assertEquals(sector.getBoardIndex(), dto.getBoardSectors().get(i).getBoardIndex(),
                    "Sector at index " + i + " should match in board index");
        }
    // Add your test methods here
    }

    @Test
    void testPlaceInitialShips() {
        Match match = new Match();
        match.setId(2);
        User user = new User();
        user.setId(1);

        List<BoardSector> sectors = boardService.populateStandardLayout(match);

        BoardHex hex1 = sectors.get(0).getHexes().get(0);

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
        GamePlayer player = new GamePlayer();
        player.setId(1);

        List<BoardSector> sectors = boardService.populateStandardLayout(match);

        BoardHex hex1 = sectors.get(0).getHexes().get(0);
        hex1.setOwner(player);

        if (hex1.getLevel() != 1)    {
            hex1.setLevel(1); // Ensure it's a system hex for the test
        }

        PlacingDto placingDto = new PlacingDto(new ArrayList<>(List.of(hex1)));

        assertEquals(0, hex1.getShips(), "Initially, hex should have 0 ships");
        boardService.placeExpandShips(placingDto, player);
        assertEquals(1, hex1.getShips(), "After placing expand ships, hex should have 1 ship");
        assertEquals(player, hex1.getOwner(), "Hex owner should be the player who placed the ship");

        boardService.placeExpandShips(placingDto, player);
        assertEquals(2, hex1.getShips(), "After placing another expand ship, hex should have 2 ships");

        boardService.placeExpandShips(placingDto, player);
        assertEquals(2, hex1.getShips(), "After placing another expand ship, hex should still have 2 ships");
    }

    @Test
    void testPlaceExploreShips() {
        Match match = new Match();
        match.setId(2);
        GamePlayer player = new GamePlayer();
        player.setId(1);

        List<BoardSector> sectors = boardService.populateStandardLayout(match);

        BoardHex hex1 = sectors.get(0).getHexes().get(0);
        hex1.setOwner(player);
        hex1.setShips(2);

        BoardHex hex2 = sectors.get(0).getHexes().get(1);

        ExploreDto exploreDto = new ExploreDto(hex2.getId(), hex1.getId(), new HashMap<>(Map.of(hex1.getId(), 0, hex2.getId(), 2)), new ArrayList<>(List.of(hex1.getId(), hex2.getId())));

        boardService.placeExploreShips(exploreDto, player);
        assertEquals(0, hex1.getShips(), "After exploring, source hex should have 0 ships");
        assertEquals(2, hex2.getShips(), "After exploring, target hex should have 2 ships");
        assertEquals(player, hex2.getOwner(), "Target hex owner should be the player who explored");
    }



}