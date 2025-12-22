package es.us.dp1.lx_yy_25_26.my_game.repositories;

import es.us.dp1.lx_yy_25_26.my_game.entities.GamePlayer;
import es.us.dp1.lx_yy_25_26.my_game.entities.Match;
import es.us.dp1.lx_yy_25_26.my_game.model.game.GamePhase;
import es.us.dp1.lx_yy_25_26.my_game.user.Authorities;
import es.us.dp1.lx_yy_25_26.my_game.user.User;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.TestPropertySource;

import java.time.LocalDateTime;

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
}
