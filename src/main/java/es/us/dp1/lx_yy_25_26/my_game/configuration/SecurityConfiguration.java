package es.us.dp1.lx_yy_25_26.my_game.configuration;

import javax.sql.DataSource;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.security.servlet.PathRequest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import static org.springframework.security.config.Customizer.withDefaults;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import es.us.dp1.lx_yy_25_26.my_game.configuration.jwt.AuthEntryPointJwt;
import es.us.dp1.lx_yy_25_26.my_game.configuration.jwt.AuthTokenFilter;
import es.us.dp1.lx_yy_25_26.my_game.configuration.services.UserDetailsServiceImpl;

@Configuration
@EnableWebSecurity
public class SecurityConfiguration {

    @Autowired
    UserDetailsServiceImpl userDetailsService;

    @Autowired
    private AuthEntryPointJwt unauthorizedHandler;

    @Autowired
    DataSource dataSource;

    private static final String ADMIN = "ADMIN";
    private static final String PLAYER = "PLAYER";

    @Bean
    protected SecurityFilterChain configure(HttpSecurity http) throws Exception {

        http
                .cors(withDefaults())
                // Si usas H2, conviene ignorar su CSRF:
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .headers(headers -> headers.frameOptions(frame -> frame.disable()))
                .exceptionHandling(ex -> ex.authenticationEntryPoint(unauthorizedHandler))

                .authorizeHttpRequests(auth -> auth
                        // Recursos estáticos comunes (css, js, images, webjars…) públicos
                        .requestMatchers(PathRequest.toStaticResources().atCommonLocations()).permitAll()
                        // H2 Console accesible
                        .requestMatchers(PathRequest.toH2Console()).permitAll()
                        .requestMatchers("/h2-console/**").permitAll()

                        // Raíz / páginas públicas
                        .requestMatchers("/", "/oups").permitAll()

                        // Swagger / OpenAPI accesible
                        .requestMatchers(
                                "/v3/api-docs/**",
                                "/swagger-ui.html",
                                "/swagger-ui/**",
                                "/swagger-resources/**",
                                "/api/v1/sector-templates/**")
                        .permitAll()

                        // API pública
                        .requestMatchers("/api/v1/auth/**").permitAll()
                        .requestMatchers("/api/v1/developers").permitAll()
                        .requestMatchers("/api/v1/plan").permitAll()
                        .requestMatchers("/api/v1/matches/*/plan").permitAll()

                        // API restringida para usuarios autenticados

                        .requestMatchers(HttpMethod.GET, "/api/v1/friends/**").authenticated()
                        .requestMatchers(HttpMethod.POST, "/api/v1/friends/**").authenticated()

                        // Achievements - player endpoint
                        .requestMatchers(HttpMethod.GET, "/api/v1/achievements/me").authenticated()

                        // Achievements - admin management
                        .requestMatchers(HttpMethod.GET, "/api/v1/achievements").hasAuthority(ADMIN)
                        .requestMatchers(HttpMethod.GET, "/api/v1/achievements/**").hasAuthority(ADMIN)
                        .requestMatchers(HttpMethod.POST, "/api/v1/achievements/**").hasAuthority(ADMIN)
                        .requestMatchers(HttpMethod.PUT, "/api/v1/achievements/**").hasAuthority(ADMIN)
                        .requestMatchers(HttpMethod.DELETE, "/api/v1/achievements/**").hasAuthority(ADMIN)

                        // API restringida para administradores
                        .requestMatchers(HttpMethod.DELETE, "/api/v1/users/**").hasAuthority(ADMIN)
                        .requestMatchers(HttpMethod.PUT, "/api/v1/users/**").hasAuthority(ADMIN)
                        .requestMatchers(HttpMethod.POST, "/api/v1/users").hasAuthority(ADMIN)
                        // Allow authenticated users to search and view users (needed for chat and
                        // friends)
                        .requestMatchers(HttpMethod.GET, "/api/v1/users/**").authenticated()
                        .requestMatchers("/api/v1/matches/**").hasAnyAuthority(PLAYER, ADMIN)
                        .requestMatchers(HttpMethod.GET, "/api/v1/statistics/**").hasAnyAuthority(PLAYER, ADMIN)

                        .requestMatchers("/api/v1/chat/**").hasAnyAuthority(PLAYER, ADMIN)
                        .requestMatchers("/api/v1/chat/**").authenticated()

                        .requestMatchers("/api/v1/notifications/**").authenticated()
                        .requestMatchers("/api/v1/game-invites/**").authenticated()

                        // Websockets
                        .requestMatchers("/ws/**").permitAll()

                        // El resto denegado
                        .anyRequest().denyAll())

                .addFilterBefore(authenticationJwtTokenFilter(), UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.addAllowedOrigin("http://localhost:3000");
        configuration.addAllowedMethod("*");
        configuration.addAllowedHeader("*");
        configuration.setAllowCredentials(true);
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }

    @Bean
    public AuthTokenFilter authenticationJwtTokenFilter() {
        return new AuthTokenFilter();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

}
