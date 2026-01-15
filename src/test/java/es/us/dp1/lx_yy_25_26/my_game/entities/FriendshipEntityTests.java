package es.us.dp1.lx_yy_25_26.my_game.entities;

import es.us.dp1.lx_yy_25_26.my_game.user.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

public class FriendshipEntityTests {
    
    private Friendship friendship;
    private User user1;
    private User user2;
    private User user3;
    private LocalDateTime now;

    @BeforeEach
    void setUp() {
        user1 = new User();
        user1.setId(1);
        user1.setUsername("user1");

        user2 = new User();
        user2.setId(2);
        user2.setUsername("user2");

        user3 = new User();
        user3.setId(3);
        user3.setUsername("user3");

        now = LocalDateTime.now();
    }

    @Test
    @DisplayName("Friendship can be created with default constructor")
    void friendshipCanBeCreatedWithDefaultConstructor() {
        friendship = new Friendship();
        
        assertThat(friendship).isNotNull();
    }

    @Test
    @DisplayName("Friendship can be created with parameterized constructor")
    void friendshipCanBeCreatedWithParameterizedConstructor() {
        friendship = new Friendship(user1, user2);

        assertThat(friendship.getUser()).isEqualTo(user1);
        assertThat(friendship.getFriend()).isEqualTo(user2);
        assertThat(friendship.getFriendsSince()).isNotNull();
    }

    @Test
    @DisplayName("Friendship should store user and friend correctly")
    void friendshipShouldStoreUserAndFriend() {
        friendship = new Friendship();
        friendship.setUser(user1);
        friendship.setFriend(user2);

        assertThat(friendship.getUser()).isEqualTo(user1);
        assertThat(friendship.getFriend()).isEqualTo(user2);
        assertThat(friendship.getUser().getUsername()).isEqualTo("user1");
        assertThat(friendship.getFriend().getUsername()).isEqualTo("user2");
    }

    @Test
    @DisplayName("Friendship should store friendsSince timestamp")
    void friendshipShouldStoreFriendsSinceTimestamp() {
        friendship = new Friendship(user1, user2);
        friendship.setFriendsSince(now);

        assertThat(friendship.getFriendsSince()).isEqualTo(now);
    }

    @Test
    @DisplayName("Friendship ID can be set and retrieved")
    void friendshipIdCanBeSetAndRetrieved() {
        friendship = new Friendship(user1, user2);
        friendship.setId(100L);

        assertThat(friendship.getId()).isEqualTo(100L);
    }

    @Test
    @DisplayName("Friendship user can be changed")
    void friendshipUserCanBeChanged() {
        friendship = new Friendship(user1, user2);

        friendship.setUser(user3);

        assertThat(friendship.getUser()).isEqualTo(user3);
        assertThat(friendship.getUser().getUsername()).isEqualTo("user3");
        assertThat(friendship.getFriend()).isEqualTo(user2);
    }

    @Test
    @DisplayName("Friendship friend can be changed")
    void friendshipFriendCanBeChanged() {
        friendship = new Friendship(user1, user2);

        friendship.setFriend(user3);

        assertThat(friendship.getFriend()).isEqualTo(user3);
        assertThat(friendship.getFriend().getUsername()).isEqualTo("user3");
        assertThat(friendship.getUser()).isEqualTo(user1);
    }

    @Test
    @DisplayName("Multiple friendships should be independent")
    void multipleFriendshipsShouldBeIndependent() {
        Friendship friendship1 = new Friendship(user1, user2);
        friendship1.setId(1L);
        friendship1.setFriendsSince(now);

        Friendship friendship2 = new Friendship(user2, user3);
        friendship2.setId(2L);
        friendship2.setFriendsSince(now.plusDays(1));

        assertThat(friendship1.getUser()).isEqualTo(user1);
        assertThat(friendship1.getFriend()).isEqualTo(user2);
        assertThat(friendship1.getId()).isEqualTo(1L);

        assertThat(friendship2.getUser()).isEqualTo(user2);
        assertThat(friendship2.getFriend()).isEqualTo(user3);
        assertThat(friendship2.getId()).isEqualTo(2L);
        assertThat(friendship2.getFriendsSince()).isAfter(friendship1.getFriendsSince());
    }

    @Test
    @DisplayName("Bidirectional friendship requires two separate friendship entities")
    void bidirectionalFriendshipRequiresTwoEntities() {
        Friendship friendship1to2 = new Friendship(user1, user2);
        Friendship friendship2to1 = new Friendship(user2, user1);

        assertThat(friendship1to2.getUser()).isEqualTo(user1);
        assertThat(friendship1to2.getFriend()).isEqualTo(user2);

        assertThat(friendship2to1.getUser()).isEqualTo(user2);
        assertThat(friendship2to1.getFriend()).isEqualTo(user1);

        // Verify they are distinct objects
        assertThat(friendship1to2).isNotEqualTo(friendship2to1);
    }

    @Test
    @DisplayName("Friendship friendsSince can be updated")
    void friendshipFriendsSinceCanBeUpdated() {
        friendship = new Friendship(user1, user2);
        LocalDateTime originalTime = LocalDateTime.of(2025, 1, 1, 12, 0);
        friendship.setFriendsSince(originalTime);

        assertThat(friendship.getFriendsSince()).isEqualTo(originalTime);

        LocalDateTime newTime = LocalDateTime.of(2025, 6, 1, 14, 30);
        friendship.setFriendsSince(newTime);

        assertThat(friendship.getFriendsSince()).isEqualTo(newTime);
        assertThat(friendship.getFriendsSince()).isAfter(originalTime);
    }

    @Test
    @DisplayName("Friendship between same user and different friends should be distinct")
    void friendshipsBetweenSameUserAndDifferentFriends() {
        Friendship friendship1 = new Friendship(user1, user2);
        friendship1.setId(1L);

        Friendship friendship2 = new Friendship(user1, user3);
        friendship2.setId(2L);

        assertThat(friendship1.getUser()).isEqualTo(user1);
        assertThat(friendship1.getFriend()).isEqualTo(user2);

        assertThat(friendship2.getUser()).isEqualTo(user1);
        assertThat(friendship2.getFriend()).isEqualTo(user3);

        assertThat(friendship1.getFriend()).isNotEqualTo(friendship2.getFriend());
    }

    @Test
    @DisplayName("Friendship should maintain referential integrity with users")
    void friendshipShouldMaintainReferentialIntegrity() {
        friendship = new Friendship(user1, user2);
        
        // Modify user after friendship creation
        user1.setUsername("updated_user1");

        assertThat(friendship.getUser().getUsername()).isEqualTo("updated_user1");
        assertThat(friendship.getUser()).isEqualTo(user1);
    }

    @Test
    @DisplayName("Friendship can represent a network of friends")
    void friendshipCanRepresentNetworkOfFriends() {
        Friendship f1 = new Friendship(user1, user2);
        Friendship f2 = new Friendship(user2, user3);
        Friendship f3 = new Friendship(user1, user3);

        // User1 is friends with User2
        assertThat(f1.getUser()).isEqualTo(user1);
        assertThat(f1.getFriend()).isEqualTo(user2);

        // User2 is friends with User3
        assertThat(f2.getUser()).isEqualTo(user2);
        assertThat(f2.getFriend()).isEqualTo(user3);

        // User1 is also friends with User3
        assertThat(f3.getUser()).isEqualTo(user1);
        assertThat(f3.getFriend()).isEqualTo(user3);
    }
}
