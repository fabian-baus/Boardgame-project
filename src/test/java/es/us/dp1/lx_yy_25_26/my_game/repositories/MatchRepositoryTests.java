package es.us.dp1.lx_yy_25_26.my_game.repositories;

import es.us.dp1.lx_yy_25_26.my_game.entities.GamePlayer;
import es.us.dp1.lx_yy_25_26.my_game.entities.Match;
import es.us.dp1.lx_yy_25_26.my_game.model.game.GamePhase;
import es.us.dp1.lx_yy_25_26.my_game.user.Authorities;
import es.us.dp1.lx_yy_25_26.my_game.user.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.TestPropertySource;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

@DataJpaTest
@TestPropertySource(properties = "spring.sql.init.mode=never")
public class MatchRepositoryTests {

    @Autowired
    private MatchRepository matchRepository;

    @Autowired
    private TestEntityManager testEntityManager;

    private User targetUser;
    private Match unfinishedMatch;
    private Authorities generalAuthority;

    @BeforeEach
    public void setUp() {
        generalAuthority = new Authorities();
        generalAuthority.setAuthority("PLAYER");
        testEntityManager.persistAndFlush(generalAuthority);
    }

    public void createUserAndMatchWithoutEndDate() {
        targetUser = new User();
        targetUser.setUsername("testUser");
        targetUser.setPassword("password123");
        targetUser.setAuthority(generalAuthority);
        testEntityManager.persist(targetUser);

        unfinishedMatch = new Match();
        unfinishedMatch.setName("Ongoing Match");
        unfinishedMatch.setCreator(targetUser);
        unfinishedMatch.setPhase(GamePhase.LOBBY);
        unfinishedMatch.setFinish(null);
        testEntityManager.persist(unfinishedMatch);

        GamePlayer player = new GamePlayer();
        player.setUser(targetUser);
        player.setMatch(unfinishedMatch);
        testEntityManager.persist(player);

        testEntityManager.flush();
    }

    @Test
    public void testCountMatchByUserIdWithoutFinishedMatches() {
        createUserAndMatchWithoutEndDate();
        int count = matchRepository.countMatchByUserId(targetUser.getId());
        assertThat(count).isEqualTo(0);
    }

    @Test
    public void testCountMatchByUserIdWithFinishedMatches() {
        createUserAndMatchWithoutEndDate();
        unfinishedMatch.setFinish(LocalDateTime.now());
        testEntityManager.persistAndFlush(unfinishedMatch);

        int count = matchRepository.countMatchByUserId(targetUser.getId());
        assertThat(count).isEqualTo(1);
    }

    @Test
    public void testCountMatchByUserIdIgnoresOtherUsersMatches() {
        createUserAndMatchWithoutEndDate();
        User otherUser = new User();
        otherUser.setUsername("otherUser");
        otherUser.setPassword("1234");
        otherUser.setAuthority(generalAuthority);
        testEntityManager.persist(otherUser);

        Match otherMatch = new Match();
        otherMatch.setName("Other Game");
        otherMatch.setFinish(LocalDateTime.now());
        testEntityManager.persist(otherMatch);

        GamePlayer otherPlayer = new GamePlayer();
        otherPlayer.setUser(otherUser);
        otherPlayer.setMatch(otherMatch);
        testEntityManager.persist(otherPlayer);

        testEntityManager.flush();

        int count = matchRepository.countMatchByUserId(targetUser.getId());
        assertThat(count).isEqualTo(0);
    }

    @Test
    public void testCountMatchByUserIdWithMixedMatches() {
        createUserAndMatchWithoutEndDate();
        Match finishedMatch = new Match();
        finishedMatch.setName("Finished Match");
        finishedMatch.setFinish(LocalDateTime.now());
        testEntityManager.persist(finishedMatch);

        GamePlayer gp = new GamePlayer();
        gp.setUser(targetUser);
        gp.setMatch(finishedMatch);
        testEntityManager.persist(gp);

        testEntityManager.flush();

        int count = matchRepository.countMatchByUserId(targetUser.getId());
        assertThat(count).isEqualTo(1);
    }

    @Test
    public void testFindNemesis() {
        createUserAndMatchWithoutEndDate();

        User nemesisUser = new User();
        nemesisUser.setUsername("nemesis");
        nemesisUser.setPassword("test");
        nemesisUser.setAuthority(generalAuthority);
        testEntityManager.persist(nemesisUser);

        Match nemesisMatch = new Match();
        nemesisMatch.setName("Nemesis Match");
        nemesisMatch.setFinish(LocalDateTime.now());
        testEntityManager.persist(nemesisMatch);

        GamePlayer loserPlayer = new GamePlayer();
        loserPlayer.setUser(targetUser);
        loserPlayer.setMatch(nemesisMatch);
        loserPlayer.setWinner(false);
        testEntityManager.persist(loserPlayer);

        GamePlayer winnerPlayer = new GamePlayer();
        winnerPlayer.setUser(nemesisUser);
        winnerPlayer.setMatch(nemesisMatch);
        winnerPlayer.setWinner(true);
        testEntityManager.persist(winnerPlayer);

        testEntityManager.flush();

        List<String> nemesises = matchRepository.findNemesis(targetUser.getId());

        assertThat(nemesises.size()).isEqualTo(1);
        assertThat(nemesises.get(0)).isEqualTo("nemesis");
    }

    @Test
    public void testCountActivePlayers() {
        createUserAndMatchWithoutEndDate();

        User secondUser = new User();
        secondUser.setUsername("player2");
        secondUser.setPassword("pass");
        secondUser.setAuthority(generalAuthority);
        testEntityManager.persist(secondUser);

        GamePlayer gp2 = new GamePlayer();
        gp2.setUser(secondUser);
        gp2.setMatch(unfinishedMatch);
        testEntityManager.persist(gp2);

        Match match2 = new Match();
        testEntityManager.persist(match2);

        GamePlayer gp3 = new GamePlayer();
        gp3.setUser(targetUser);
        gp3.setMatch(match2);
        testEntityManager.persist(gp3);

        testEntityManager.flush();

        Integer activeCount = matchRepository.countActivePlayers();
        assertThat(activeCount).isEqualTo(2);
    }

    @Test
    public void testGetGlobalAvgDurationSeconds() {
        LocalDateTime now = LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS);

        Match m1 = new Match();
        m1.setStart(now.minusHours(1));
        m1.setFinish(now);
        testEntityManager.persist(m1);

        Match m2 = new Match();
        m2.setStart(now.minusHours(2));
        m2.setFinish(now);
        testEntityManager.persist(m2);

        Match m3 = new Match();
        m3.setStart(now);
        m3.setFinish(null);
        testEntityManager.persist(m3);

        testEntityManager.flush();

        Double avg = matchRepository.getGlobalAvgDurationSeconds();

        // MAths should be (3600 + 7200) / 2 = 5400
        assertThat(avg).isEqualTo(5400.0);
    }

    @Test
    public void testGetUserTotalPlayTimeSeconds() {
        createUserAndMatchWithoutEndDate();
        LocalDateTime now = LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS);

        // 1800s
        Match m1 = new Match();
        m1.setStart(now.minusMinutes(30));
        m1.setFinish(now);
        testEntityManager.persist(m1);

        GamePlayer gp1 = new GamePlayer();
        gp1.setUser(targetUser);
        gp1.setMatch(m1);
        testEntityManager.persist(gp1);

        // 3600s
        Match m2 = new Match();
        m2.setStart(now.minusMinutes(60));
        m2.setFinish(now);
        testEntityManager.persist(m2);

        GamePlayer gp2 = new GamePlayer();
        gp2.setUser(targetUser);
        gp2.setMatch(m2);
        testEntityManager.persist(gp2);

        testEntityManager.flush();

        Long totalSeconds = matchRepository.getUserTotalPlayTimeSeconds(targetUser.getId());

        // 1800 + 3600 = 5400
        assertThat(totalSeconds).isEqualTo(5400L);
    }

    @Test
    public void testGetUserAvgGameDurationSeconds() {
        createUserAndMatchWithoutEndDate();
        LocalDateTime now = LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS);

        // 120 seconds
        Match m1 = new Match();
        m1.setStart(now.minusSeconds(120));
        m1.setFinish(now);
        testEntityManager.persist(m1);
        GamePlayer gp1 = new GamePlayer();
        gp1.setUser(targetUser);
        gp1.setMatch(m1);
        testEntityManager.persist(gp1);

        //240 seconds
        Match m2 = new Match();
        m2.setStart(now.minusSeconds(240));
        m2.setFinish(now);
        testEntityManager.persist(m2);
        GamePlayer gp2 = new GamePlayer();
        gp2.setUser(targetUser);
        gp2.setMatch(m2);
        testEntityManager.persist(gp2);

        testEntityManager.flush();

        Double avg = matchRepository.getUserAvgGameDurationSeconds(targetUser.getId());

        // (120 + 240) / 2 = 180
        assertThat(avg).isEqualTo(180.0);
    }

    @Test
    public void testGetUserFastestWinSeconds() {
        createUserAndMatchWithoutEndDate();
        LocalDateTime now = LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS);

        Match winSlow = new Match();
        winSlow.setStart(now.minusSeconds(500));
        winSlow.setFinish(now);
        testEntityManager.persist(winSlow);
        GamePlayer gp1 = new GamePlayer();
        gp1.setUser(targetUser);
        gp1.setMatch(winSlow);
        gp1.setWinner(true);
        testEntityManager.persist(gp1);

        Match winFast = new Match();
        winFast.setStart(now.minusSeconds(100));
        winFast.setFinish(now);
        testEntityManager.persist(winFast);
        GamePlayer gp2 = new GamePlayer();
        gp2.setUser(targetUser);
        gp2.setMatch(winFast);
        gp2.setWinner(true);
        testEntityManager.persist(gp2);

        Match lossEvenFaster = new Match();
        lossEvenFaster.setStart(now.minusSeconds(50));
        lossEvenFaster.setFinish(now);
        testEntityManager.persist(lossEvenFaster);
        GamePlayer gp3 = new GamePlayer();
        gp3.setUser(targetUser);
        gp3.setMatch(lossEvenFaster);
        gp3.setWinner(false);
        testEntityManager.persist(gp3);

        testEntityManager.flush();

        Long fastest = matchRepository.getUserFastestWinSeconds(targetUser.getId());

        assertThat(fastest).isEqualTo(100L);
    }
}
