package es.us.dp1.lx_yy_25_26.my_game.repositories;

import es.us.dp1.lx_yy_25_26.my_game.entities.GamePlayer;
import es.us.dp1.lx_yy_25_26.my_game.entities.Match;
import es.us.dp1.lx_yy_25_26.my_game.model.game.Colour;
import es.us.dp1.lx_yy_25_26.my_game.repositories.returnTypes.GamePlayer.GlobalColourStatistics;
import es.us.dp1.lx_yy_25_26.my_game.repositories.returnTypes.GamePlayer.LeaderboardEntry;
import es.us.dp1.lx_yy_25_26.my_game.repositories.returnTypes.GamePlayer.UserActivity;
import es.us.dp1.lx_yy_25_26.my_game.repositories.returnTypes.GamePlayer.UserColourStatistics;
import es.us.dp1.lx_yy_25_26.my_game.user.Authorities;
import es.us.dp1.lx_yy_25_26.my_game.user.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.test.context.TestPropertySource;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@TestPropertySource(properties = "spring.sql.init.mode=never")
public class GamePlayerRepositoryTests {

    @Autowired
    private GamePlayerRepository gamePlayerRepository;

    @Autowired
    private TestEntityManager testEntityManager;

    private User user;
    private Authorities generalAuthority;

    @BeforeEach
    public void setUp() {
        generalAuthority = new Authorities();
        generalAuthority.setAuthority("PLAYER");
        testEntityManager.persistAndFlush(generalAuthority);

        user = new User();
        user.setUsername("testuser");
        user.setPassword("password");
        user.setAuthority(generalAuthority);
        testEntityManager.persistAndFlush(user);
    }

    @Test
    public void testNoWinnings() {
        GamePlayer gamePlayer = new GamePlayer();
        gamePlayer.setUser(user);
        gamePlayer.setWinner(false);
        testEntityManager.persistAndFlush(gamePlayer);
        int winnings = gamePlayerRepository.countUserWinnings(user.getId());
        assertThat(winnings).isEqualTo(0);
    }

    @Test
    public void testOneWinning() {
        GamePlayer gamePlayer = new GamePlayer();
        gamePlayer.setUser(user);
        gamePlayer.setWinner(true);
        testEntityManager.persistAndFlush(gamePlayer);
        int winnings = gamePlayerRepository.countUserWinnings(user.getId());
        assertThat(winnings).isEqualTo(1);
    }

    @Test
    public void testMixedWinnings() {
        GamePlayer gamePlayer = new GamePlayer();
        gamePlayer.setUser(user);
        gamePlayer.setWinner(true);
        testEntityManager.persist(gamePlayer);

        GamePlayer gamePlayer2 = new GamePlayer();
        gamePlayer2.setUser(user);
        gamePlayer2.setWinner(false);
        testEntityManager.persist(gamePlayer2);

        testEntityManager.flush();

        int winnings = gamePlayerRepository.countUserWinnings(user.getId());
        assertThat(winnings).isEqualTo(1);
    }

    @Test
    public void testUserWithNoGames() {
        int winnings = gamePlayerRepository.countUserWinnings(user.getId());
        assertThat(winnings).isEqualTo(0);
    }

    @Test
    public void testMultipleUserWinnings() {
        User otherUser = new User();
        otherUser.setUsername("otheruser");
        otherUser.setPassword("password");
        otherUser.setAuthority(generalAuthority);
        testEntityManager.persistAndFlush(otherUser);

        GamePlayer gamePlayer1 = new GamePlayer();
        gamePlayer1.setUser(user);
        gamePlayer1.setWinner(true);
        testEntityManager.persist(gamePlayer1);

        GamePlayer gamePlayer2 = new GamePlayer();
        gamePlayer2.setUser(otherUser);
        gamePlayer2.setWinner(true);
        testEntityManager.persist(gamePlayer2);

        testEntityManager.flush();

        int winningsUser1 = gamePlayerRepository.countUserWinnings(user.getId());
        int winningsUser2 = gamePlayerRepository.countUserWinnings(otherUser.getId());
        assertThat(winningsUser1).isEqualTo(1);
        assertThat(winningsUser2).isEqualTo(1);
    }

    @Test
    public void testFindUserActivityAfter() {
        LocalDateTime now = LocalDateTime.now().truncatedTo(ChronoUnit.MILLIS);

        Match oldMatch = createFinishedMatch(now.minusWeeks(2));
        GamePlayer gp1 = new GamePlayer();
        gp1.setUser(user);
        gp1.setMatch(oldMatch);
        gp1.setWinner(false);
        testEntityManager.persist(gp1);

        Match notOldMatch = createFinishedMatch(now.minusDays(1));
        GamePlayer gp2 = new GamePlayer();
        gp2.setUser(user);
        gp2.setMatch(notOldMatch);
        gp2.setWinner(true);
        testEntityManager.persist(gp2);

        Match evenYoungerMatch = createFinishedMatch(now.minusHours(1));
        GamePlayer gp3 = new GamePlayer();
        gp3.setUser(user);
        gp3.setMatch(evenYoungerMatch);
        gp3.setWinner(false);
        testEntityManager.persist(gp3);

        testEntityManager.flush();

        LocalDateTime cutoff = now.minusWeeks(1);
        List<UserActivity> activity = gamePlayerRepository.findUserActivityAfter(user.getId(), cutoff);

        assertThat(activity).hasSize(2);

        assertThat(activity.get(0).getFinishDate()).isEqualTo(evenYoungerMatch.getFinish());
        assertThat(activity.get(0).getIsWinner()).isFalse();

        assertThat(activity.get(1).getFinishDate()).isEqualTo(notOldMatch.getFinish());
        assertThat(activity.get(1).getIsWinner()).isTrue();
    }

    @Test
    public void testFindFavoriteColorByUserId() {
        for (int i = 0; i < 2; i++) {
            GamePlayer gp = new GamePlayer();
            gp.setUser(user);
            gp.setColour(Colour.RED);
            testEntityManager.persist(gp);
        }

        GamePlayer gpBlue = new GamePlayer();
        gpBlue.setUser(user);
        gpBlue.setColour(Colour.BLUE);
        testEntityManager.persist(gpBlue);

        testEntityManager.flush();

        List<UserColourStatistics> favorites = gamePlayerRepository.findFavoriteColorByUserId(user.getId());

        assertThat(favorites).isNotEmpty();
        assertThat(favorites.get(0).getColour()).isEqualTo(Colour.RED);
        assertThat(favorites.get(0).getCount()).isEqualTo(2L);

        assertThat(favorites.get(1).getColour()).isEqualTo(Colour.BLUE);
        assertThat(favorites.get(1).getCount()).isEqualTo(1L);
    }

    @Test
    public void testFindGlobalLeaderboardPagination() {
        User rival = new User();
        rival.setUsername("rival");
        rival.setPassword("pass");
        rival.setAuthority(generalAuthority);
        testEntityManager.persist(rival);

        GamePlayer gp1 = new GamePlayer();
        gp1.setUser(user);
        gp1.setWinner(true);
        gp1.setScore(20);
        testEntityManager.persist(gp1);

        GamePlayer gp2 = new GamePlayer();
        gp2.setUser(user);
        gp2.setWinner(true);
        gp2.setScore(30);
        testEntityManager.persist(gp2);

        GamePlayer gp3 = new GamePlayer();
        gp3.setUser(rival);
        gp3.setWinner(true);
        gp3.setScore(100);
        testEntityManager.persist(gp3);

        GamePlayer gp4 = new GamePlayer();
        gp4.setUser(rival);
        gp4.setWinner(false);
        gp4.setScore(50);
        testEntityManager.persist(gp4);

        testEntityManager.flush();

        Pageable pageable = PageRequest.of(0, 5);
        Page<LeaderboardEntry> leaderboard = gamePlayerRepository.findGlobalLeaderboard(pageable);

        assertThat(leaderboard.getContent()).hasSize(2);

        LeaderboardEntry row1 = leaderboard.getContent().get(0);
        assertThat(row1.getUsername()).isEqualTo("testuser");
        assertThat(row1.getWins()).isEqualTo(2L);
        assertThat(row1.getPoints()).isEqualTo(50L);

        LeaderboardEntry row2 = leaderboard.getContent().get(1);
        assertThat(row2.getUsername()).isEqualTo("rival");
        assertThat(row2.getWins()).isEqualTo(1L);
        assertThat(row2.getPoints()).isEqualTo(100L);
    }

    @Test
    public void testFindGlobalColorStats() {
        Match m = createFinishedMatch(LocalDateTime.now());

        GamePlayer gpRed = new GamePlayer();
        gpRed.setMatch(m);
        gpRed.setColour(Colour.RED);
        gpRed.setWinner(true);
        gpRed.setUser(user);
        testEntityManager.persist(gpRed);

        GamePlayer gpBlue = new GamePlayer();
        gpBlue.setMatch(m);
        gpBlue.setColour(Colour.BLUE);
        gpBlue.setWinner(false);
        gpBlue.setUser(user);
        testEntityManager.persist(gpBlue);

        Match m2 = createFinishedMatch(LocalDateTime.now());
        GamePlayer gpRed2 = new GamePlayer();
        gpRed2.setMatch(m2);
        gpRed2.setColour(Colour.RED);
        gpRed2.setWinner(false);
        gpRed2.setUser(user);
        testEntityManager.persist(gpRed2);

        testEntityManager.flush();

        List<GlobalColourStatistics> stats = gamePlayerRepository.findGlobalColorStats();

        GlobalColourStatistics redStats = stats.stream()
            .filter(row -> row.getColour().equals(Colour.RED))
            .findFirst().orElseThrow();

        assertThat(redStats.getWins()).isEqualTo(1L);
        assertThat(redStats.getTotal()).isEqualTo(2L);

        GlobalColourStatistics blueStats = stats.stream()
            .filter(row -> row.getColour().equals(Colour.BLUE))
            .findFirst().orElseThrow();

        assertThat(blueStats.getWins()).isEqualTo(0L);
        assertThat(blueStats.getTotal()).isEqualTo(1L);
    }

    @Test
    public void testFindMaxScoreByUserId() {
        Match m1 = createFinishedMatch(LocalDateTime.now());
        GamePlayer gp1 = new GamePlayer();
        gp1.setUser(user);
        gp1.setMatch(m1);
        gp1.setScore(10);
        testEntityManager.persist(gp1);

        Match m2 = createFinishedMatch(LocalDateTime.now());
        GamePlayer gp2 = new GamePlayer();
        gp2.setUser(user);
        gp2.setMatch(m2);
        gp2.setScore(50);
        testEntityManager.persist(gp2);

        testEntityManager.flush();

        Integer maxScore = gamePlayerRepository.findMaxScoreByUserId(user.getId());
        assertThat(maxScore).isEqualTo(50);
    }

    @Test
    public void testFindMaxScoreByUserId_ReturnsNullIfNoGames() {
        Integer maxScore = gamePlayerRepository.findMaxScoreByUserId(user.getId());
        assertThat(maxScore).isNull();
    }

    @Test
    public void testFindAvgScoreByUserId() {
        Match m1 = createFinishedMatch(LocalDateTime.now());
        GamePlayer gp1 = new GamePlayer();
        gp1.setUser(user);
        gp1.setMatch(m1);
        gp1.setScore(10);
        testEntityManager.persist(gp1);

        Match m2 = createFinishedMatch(LocalDateTime.now());
        GamePlayer gp2 = new GamePlayer();
        gp2.setUser(user);
        gp2.setMatch(m2);
        gp2.setScore(20);
        testEntityManager.persist(gp2);

        testEntityManager.flush();

        Double avgScore = gamePlayerRepository.findAvgScoreByUserId(user.getId());
        assertThat(avgScore).isEqualTo(15.0);
    }

    private Match createFinishedMatch(LocalDateTime finishDate) {
        Match match = new Match();
        match.setStart(finishDate.minusHours(1));
        match.setFinish(finishDate);
        match.setCreator(user);
        match.setName("Test Match " + finishDate);
        match.setPassword("pass");
        testEntityManager.persist(match);
        return match;
    }
}
