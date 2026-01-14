package es.us.dp1.lx_yy_25_26.my_game.user;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.StreamSupport;

@CrossOrigin(
    origins = "http://localhost:3000",
    methods = {RequestMethod.GET, RequestMethod.POST, RequestMethod.PUT, RequestMethod.DELETE, RequestMethod.OPTIONS}
)
@RestController
@RequestMapping("/api/v1/users")
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "User Management", description = "Admin API for managing users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final AuthoritiesService authoritiesService;
    private final PasswordEncoder passwordEncoder;

    // DTO for authority responses
    @Getter
    @Setter
    public static class AuthorityResponse {
        private Integer id;
        private String authority;

        public static AuthorityResponse fromEntity(Authorities auth) {
            AuthorityResponse dto = new AuthorityResponse();
            dto.setId(auth.getId());
            dto.setAuthority(auth.getAuthority());
            return dto;
        }
    }

    // DTO for user responses (without password)
    @Getter
    @Setter
    public static class UserResponse {
        private Integer id;
        private String username;
        private String emailAddress;
        private Integer age;
        private LocalDate joinDate;
        private String nationality;
        private AuthorityResponse authority;

        public static UserResponse fromEntity(User user) {
            UserResponse dto = new UserResponse();
            dto.setId(user.getId());
            dto.setUsername(user.getUsername());
            dto.setEmailAddress(user.getEmailAdress());
            dto.setAge(user.getAge());
            dto.setJoinDate(user.getJoinDate());
            dto.setNationality(user.getNationality());
            if (user.getAuthority() != null) {
                dto.setAuthority(AuthorityResponse.fromEntity(user.getAuthority()));
            }
            return dto;
        }
    }

    // DTO for creating/updating users
    @Getter
    @Setter
    public static class UserRequest {
        private String username;
        private String password; // optional for updates
        private String emailAddress;
        private Integer age;
        private String nationality;
        private String authority; // ADMIN or PLAYER
    }

    /**
     * Get all users (Admin only)
     */
    @GetMapping
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<List<UserResponse>> getAllUsers() {
        Iterable<User> users = userService.findAll();
        List<UserResponse> response = StreamSupport.stream(users.spliterator(), false)
                .map(UserResponse::fromEntity)
                .toList();
        return ResponseEntity.ok(response);
    }

    /**
     * Get user by ID (Admin only)
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<UserResponse> getUserById(@PathVariable Integer id) {
        User user = userService.findUser(id);
        return ResponseEntity.ok(UserResponse.fromEntity(user));
    }

    /**
     * Search users by username (Admin only)
     */
    @GetMapping("/search")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<List<UserResponse>> searchUsers(@RequestParam String username) {
        List<User> users = userService.searchUser(username);
        List<UserResponse> response = users.stream()
                .map(UserResponse::fromEntity)
                .toList();
        return ResponseEntity.ok(response);
    }

    /**
     * Create a new user (Admin only)
     */
    @PostMapping
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<UserResponse> createUser(@Valid @RequestBody UserRequest request) {
        // Check if username already exists
        if (userService.existsUser(request.getUsername())) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }

        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setEmailAdress(request.getEmailAddress());
        user.setAge(request.getAge());
        user.setNationality(request.getNationality());
        user.setJoinDate(LocalDate.now());

        // Set authority (default to PLAYER if not specified)
        String authorityStr = request.getAuthority() != null ? request.getAuthority().toUpperCase() : "PLAYER";
        Authorities authority = authoritiesService.findByAuthority(authorityStr);
        user.setAuthority(authority);

        User savedUser = userService.saveUser(user);
        return ResponseEntity.status(HttpStatus.CREATED).body(UserResponse.fromEntity(savedUser));
    }

    /**
     * Update an existing user (Admin only)
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<UserResponse> updateUser(@PathVariable Integer id, @Valid @RequestBody UserRequest request) {
        User existingUser = userService.findUser(id);

        // Update only provided fields
        if (request.getUsername() != null && !request.getUsername().equals(existingUser.getUsername())) {
            // Check if new username is already taken
            if (userService.existsUser(request.getUsername())) {
                return ResponseEntity.status(HttpStatus.CONFLICT).build();
            }
            existingUser.setUsername(request.getUsername());
        }

        if (request.getPassword() != null && !request.getPassword().isEmpty()) {
            existingUser.setPassword(passwordEncoder.encode(request.getPassword()));
        }

        if (request.getEmailAddress() != null) {
            existingUser.setEmailAdress(request.getEmailAddress());
        }

        if (request.getAge() != null) {
            existingUser.setAge(request.getAge());
        }

        if (request.getNationality() != null) {
            existingUser.setNationality(request.getNationality());
        }

        if (request.getAuthority() != null) {
            Authorities authority = authoritiesService.findByAuthority(request.getAuthority().toUpperCase());
            existingUser.setAuthority(authority);
        }

        User updatedUser = userService.saveUser(existingUser);
        return ResponseEntity.ok(UserResponse.fromEntity(updatedUser));
    }

    /**
     * Delete a user (Admin only)
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<Void> deleteUser(@PathVariable Integer id) {
        userService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * Get all available authorities (Admin only)
     */
    @GetMapping("/authorities")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<List<AuthorityResponse>> getAuthorities() {
        Iterable<Authorities> authorities = authoritiesService.findAll();
        List<AuthorityResponse> response = StreamSupport.stream(authorities.spliterator(), false)
                .map(AuthorityResponse::fromEntity)
                .toList();
        return ResponseEntity.ok(response);
    }
}
