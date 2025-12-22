package es.us.dp1.lx_yy_25_26.my_game.repositories;


import es.us.dp1.lx_yy_25_26.my_game.entities.GamePlayer;
import es.us.dp1.lx_yy_25_26.my_game.user.Authorities;
import es.us.dp1.lx_yy_25_26.my_game.user.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.TestPropertySource;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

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
    public void testMixedWinnings(){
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
        // User exists (from @BeforeEach) but has no GamePlayer entries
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
}
