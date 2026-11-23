package com.example.workspace.auth.security;

import com.example.workspace.auth.config.JwtProperties;
import com.example.workspace.auth.model.Role;
import com.example.workspace.auth.model.User;
import com.example.workspace.auth.repository.UserRepository;
import com.example.workspace.auth.service.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.transaction.annotation.Transactional;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;

import java.time.Duration;
import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@Testcontainers
@DisplayName("JWT security integration")
class JwtSecurityIntegrationTest {

    @Container
    static PostgreSQLContainer postgres = new PostgreSQLContainer(
            DockerImageName.parse("postgres:16-alpine")
    );

    @DynamicPropertySource
    static void registerProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }

    private static final String PROTECTED_ENDPOINT = "/api/accounts";
    private static final String ADMIN_ENDPOINT = "/api/admin/ping";
    private static final String PUBLIC_LOGIN_ENDPOINT = "/api/auth/login";
    private static final String LOGOUT_ENDPOINT = "/api/auth/logout";

    @Autowired MockMvc mockMvc;
    @Autowired JwtService jwtService;
    @Autowired JwtProperties jwtProperties;
    @Autowired UserRepository userRepository;
    @Autowired PasswordEncoder passwordEncoder;

    @BeforeEach
    void setUp() {
        userRepository.findByLogin("alice").orElseGet(() -> {
            User u = new User();
            u.setLogin("alice");
            u.setPassword(passwordEncoder.encode("secret123"));
            u.setRole(Role.USER);
            return userRepository.save(u);
        });
        userRepository.findByLogin("admin").orElseGet(() -> {
            User u = new User();
            u.setLogin("admin");
            u.setPassword(passwordEncoder.encode("secret123"));
            u.setRole(Role.ADMIN);
            return userRepository.save(u);
        });
    }

    private UserDetails alice() {
        return org.springframework.security.core.userdetails.User
                .withUsername("alice")
                .password("x")
                .authorities(List.of(new SimpleGrantedAuthority("ROLE_USER")))
                .build();
    }

    private UserDetails admin() {
        return org.springframework.security.core.userdetails.User
                .withUsername("admin")
                .password("x")
                .authorities(List.of(new SimpleGrantedAuthority("ROLE_ADMIN")))
                .build();
    }

    private JwtService jwtWithTtl(Duration ttl) {
        return new JwtService(new JwtProperties(
                jwtProperties.secret(),
                ttl,
                jwtProperties.issuer(),
                jwtProperties.audience()));
    }

    private JwtService jwtWithForeignSecret(String secret) {
        return new JwtService(new JwtProperties(
                secret,
                jwtProperties.accessTokenTtl(),
                jwtProperties.issuer(),
                jwtProperties.audience()));
    }

    @Nested
    @DisplayName("protected endpoint")
    class ProtectedEndpoint {

        @Test
        @DisplayName("returns 401 without an Authorization header")
        void returns401WithoutToken() throws Exception {
            mockMvc.perform(get(PROTECTED_ENDPOINT))
                    .andExpect(status().isUnauthorized());
        }

        @Test
        @DisplayName("returns 200 with a valid Bearer token")
        void returns200WithValidToken() throws Exception {
            String token = jwtService.generateAccessToken(alice());

            mockMvc.perform(get(PROTECTED_ENDPOINT).header("Authorization", "Bearer " + token))
                    .andExpect(status().isOk());
        }

        @Test
        @DisplayName("returns 401 with a malformed token")
        void returns401WithMalformedToken() throws Exception {
            mockMvc.perform(get(PROTECTED_ENDPOINT).header("Authorization", "Bearer garbage.token.here"))
                    .andExpect(status().isUnauthorized());
        }

        @Test
        @DisplayName("returns 401 with a token signed by a different key")
        void returns401WithTokenSignedByDifferentKey() throws Exception {
            String token = jwtWithForeignSecret("another-secret-key-at-least-32-bytes-long!!")
                    .generateAccessToken(alice());

            mockMvc.perform(get(PROTECTED_ENDPOINT).header("Authorization", "Bearer " + token))
                    .andExpect(status().isUnauthorized());
        }

        @Test
        @DisplayName("returns 401 with an expired token")
        void returns401WithExpiredToken() throws Exception {
            String token = jwtWithTtl(Duration.ofSeconds(-60)).generateAccessToken(alice());

            mockMvc.perform(get(PROTECTED_ENDPOINT).header("Authorization", "Bearer " + token))
                    .andExpect(status().isUnauthorized());
        }

        @Test
        @DisplayName("returns 401 when the Authorization header is not a Bearer scheme")
        void returns401WithNonBearerScheme() throws Exception {
            String token = jwtService.generateAccessToken(alice());

            mockMvc.perform(get(PROTECTED_ENDPOINT).header("Authorization", "Basic " + token))
                    .andExpect(status().isUnauthorized());
        }
    }

    @Nested
    @DisplayName("admin endpoint")
    class AdminEndpoint {

        @Test
        @DisplayName("returns 403 for an authenticated user without ROLE_ADMIN")
        void returns403ForPlainUser() throws Exception {
            String token = jwtService.generateAccessToken(alice());

            mockMvc.perform(get(ADMIN_ENDPOINT).header("Authorization", "Bearer " + token))
                    .andExpect(status().isForbidden());
        }

        @Test
        @DisplayName("returns 200 for an ADMIN token")
        void returns200ForAdmin() throws Exception {
            String token = jwtService.generateAccessToken(admin());

            mockMvc.perform(get(ADMIN_ENDPOINT).header("Authorization", "Bearer " + token))
                    .andExpect(status().isOk());
        }

        @Test
        @DisplayName("returns 401 without a token")
        void returns401WithoutToken() throws Exception {
            mockMvc.perform(get(ADMIN_ENDPOINT))
                    .andExpect(status().isUnauthorized());
        }

    }

    @Nested
    @DisplayName("public endpoint")
    class PublicEndpoint {

        @Test
        @DisplayName("is accessible without a token (login reaches controller, not blocked by 401)")
        void isAccessibleWithoutToken() throws Exception {
            MockHttpServletRequestBuilder content = post(PUBLIC_LOGIN_ENDPOINT)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("""
                            {"login":"nobody","password":"wrong123"}
                            """);

            mockMvc.perform(content).andExpect(status().isUnauthorized());
        }

        @Test
        @DisplayName("is accessible with a valid token")
        void isAccessibleWithValidToken() throws Exception {
            String token = jwtService.generateAccessToken(alice());
            MockHttpServletRequestBuilder content = post(PUBLIC_LOGIN_ENDPOINT)
                    .header("Authorization", "Bearer " + token)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("""
                            {"login":"alice","password":"secret123"}
                            """);

            mockMvc.perform(content).andExpect(status().isOk());
        }

    }

    @Nested
    @DisplayName("logout endpoint")
    class LogoutEndpoint {

        @Test
        @DisplayName("returns 401 without a token")
        void returns401WithoutToken() throws Exception {
            mockMvc.perform(post(LOGOUT_ENDPOINT)).andExpect(status().isUnauthorized());
        }

        @Test
        @DisplayName("returns 204 with a valid Bearer token")
        void returns204WithValidToken() throws Exception {
            String token = jwtService.generateAccessToken(alice());

            mockMvc.perform(post(LOGOUT_ENDPOINT).header("Authorization", "Bearer " + token))
                    .andExpect(status().isNoContent());
        }

    }

}