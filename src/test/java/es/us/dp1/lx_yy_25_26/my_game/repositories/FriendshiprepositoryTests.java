package es.us.dp1.lx_yy_25_26.my_game.repositories;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.TestPropertySource;

import es.us.dp1.lx_yy_25_26.my_game.entities.Friendship;
import es.us.dp1.lx_yy_25_26.my_game.user.Authorities;
import es.us.dp1.lx_yy_25_26.my_game.user.User;

@DataJpaTest
@TestPropertySource(properties = "spring.sql.init.mode=never")
class FriendshipRepositoryTest {

    @Autowired
    private FriendshipRepository friendshipRepository;

    @Autowired
    private TestEntityManager entityManager;

    private User user1;
    private User user2;
    private User user3;

    @BeforeEach
    void setup() {
        Authorities playerAuth = new Authorities();
        playerAuth.setAuthority("PLAYER");
        entityManager.persistAndFlush(playerAuth);

        user1 = new User();
        user1.setUsername("player1");
        user1.setPassword("password");
        user1.setAuthority(playerAuth);
        entityManager.persist(user1);

        user2 = new User();
        user2.setUsername("player2");
        user2.setPassword("password");
        user2.setAuthority(playerAuth);
        entityManager.persist(user2);

        user3 = new User();
        user3.setUsername("player3");
        user3.setPassword("password");
        user3.setAuthority(playerAuth);
        entityManager.persist(user3);

        entityManager.flush();
    }

    @Test
    @DisplayName("Should find all friendships for a user")
    void shouldFindAllFriendshipsForUser() {
        entityManager.persist(new Friendship(user1, user2));
        entityManager.persist(new Friendship(user1, user3));
        entityManager.flush();

        List<Friendship> results = friendshipRepository.findByUser(user1);

        assertThat(results).hasSize(2);
        assertThat(results)
            .extracting(Friendship::getFriend)
            .containsExactlyInAnyOrder(user2, user3);
    }

    @Test
    @DisplayName("Should return empty list when user has no friends")
    void shouldReturnEmptyListWhenUserHasNoFriends() {
        List<Friendship> results = friendshipRepository.findByUser(user1);

        assertThat(results).isEmpty();
    }

    @Test
    @DisplayName("Should only return friendships for specified user")
    void shouldOnlyReturnFriendshipsForSpecifiedUser() {
        entityManager.persist(new Friendship(user1, user2));
        entityManager.persist(new Friendship(user2, user1));
        entityManager.flush();

        List<Friendship> results = friendshipRepository.findByUser(user1);

        assertThat(results).hasSize(1);
        assertThat(results.get(0).getFriend()).isEqualTo(user2);
    }


    @Test
    @DisplayName("Should return true when friendship exists")
    void shouldReturnTrueWhenFriendshipExists() {
        entityManager.persist(new Friendship(user1, user2));
        entityManager.flush();

        boolean exists = friendshipRepository.existsByUserAndFriend(user1, user2);

        assertThat(exists).isTrue();
    }

    @Test
    @DisplayName("Should return false when friendship does not exist")
    void shouldReturnFalseWhenFriendshipDoesNotExist() {
        boolean exists = friendshipRepository.existsByUserAndFriend(user1, user2);

        assertThat(exists).isFalse();
    }

    @Test
    @DisplayName("Should return false when checking reversed friendship")
    void shouldReturnFalseWhenCheckingReversedFriendship() {
        entityManager.persist(new Friendship(user1, user2));
        entityManager.flush();

        boolean exists = friendshipRepository.existsByUserAndFriend(user2, user1);

        assertThat(exists).isFalse();
    }

    @Test
    @DisplayName("Should delete friendship by user and friend")
    void shouldDeleteFriendshipByUserAndFriend() {
        entityManager.persist(new Friendship(user1, user2));
        entityManager.flush();

        friendshipRepository.deleteByUserAndFriend(user1, user2);
        entityManager.flush();

        assertThat(friendshipRepository.existsByUserAndFriend(user1, user2)).isFalse();
    }

    @Test
    @DisplayName("Should not delete other friendships")
    void shouldNotDeleteOtherFriendships() {
        entityManager.persist(new Friendship(user1, user2));
        entityManager.persist(new Friendship(user1, user3));
        entityManager.flush();

        friendshipRepository.deleteByUserAndFriend(user1, user2);
        entityManager.flush();

        List<Friendship> remaining = friendshipRepository.findByUser(user1);

        assertThat(remaining).hasSize(1);
        assertThat(remaining.get(0).getFriend()).isEqualTo(user3);
    }

    @Test
    @DisplayName("Should enforce unique constraint on user and friend")
    void shouldEnforceUniqueConstraintOnUserAndFriend() {
        entityManager.persist(new Friendship(user1, user2));
        entityManager.flush();

        Friendship duplicate = new Friendship(user1, user2);

        try {
            entityManager.persist(duplicate);
            entityManager.flush();
            assertThat(false).as("Expected unique constraint violation").isTrue();
        } catch (Exception e) {
            assertThat(e).isNotNull();
        }
    }

    @Test
    @DisplayName("Should allow same friend for different users")
    void shouldAllowSameFriendForDifferentUsers() {
        entityManager.persist(new Friendship(user1, user3));
        entityManager.persist(new Friendship(user2, user3));
        entityManager.flush();

        assertThat(friendshipRepository.findByUser(user1)).hasSize(1);
        assertThat(friendshipRepository.findByUser(user2)).hasSize(1);
    }
}
