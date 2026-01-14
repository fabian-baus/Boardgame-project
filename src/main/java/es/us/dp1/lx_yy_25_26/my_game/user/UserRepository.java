package es.us.dp1.lx_yy_25_26.my_game.user;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;


public interface UserRepository extends  CrudRepository<User, Integer>{


	Optional<User> findByUsername(String username);

	Boolean existsByUsername(String username);

	Optional<User> findById(Integer id);

	@Query("SELECT u FROM User u WHERE u.authority.authority = :auth")
	Iterable<User> findAllByAuthority(String auth);

	List<User> findByUsernameContainingIgnoreCase(String usernamePart);

	@Query("SELECT u FROM User u WHERE u.isBot = true")
	Iterable<User> findAllBots();
}
