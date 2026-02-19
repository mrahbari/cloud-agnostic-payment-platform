package com.payment.identity;

import com.payment.common.security.JwtTokenProvider;
import com.payment.identity.dto.AuthenticationRequest;
import com.payment.identity.dto.RegisterUserRequest;
import com.payment.identity.service.UserUseCase;
import com.payment.identity.domain.User;
import com.payment.identity.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.KafkaContainer;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration tests for Identity Service using Testcontainers.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
class IdentityServiceIntegrationTest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:15-alpine")
            .withDatabaseName("identity_test")
            .withUsername("postgres")
            .withPassword("postgres");

    @Container
    static KafkaContainer kafka = new KafkaContainer(
            DockerImageName.parse("confluentinc/cp-kafka:7.5.0"));

    @DynamicPropertySource
    static void configureTestProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
        registry.add("spring.kafka.bootstrap-servers", kafka::getBootstrapServers);
    }

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtTokenProvider jwtTokenProvider;

    @BeforeEach
    void setUp() {
        userRepository.deleteAll();
    }

    @Test
    @DisplayName("Should register a new user successfully")
    void testUserRegistration() throws Exception {
        RegisterUserRequest request = RegisterUserRequest.builder()
                .email("test@example.com")
                .password("SecurePass123!")
                .firstName("John")
                .lastName("Doe")
                .build();

        mockMvc.perform(post("/api/v1/users/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"test@example.com\",\"password\":\"SecurePass123!\",\"firstName\":\"John\",\"lastName\":\"Doe\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.email").value("test@example.com"))
                .andExpect(jsonPath("$.data.firstName").value("John"))
                .andExpect(jsonPath("$.data.lastName").value("Doe"))
                .andExpect(jsonPath("$.data.status").value("PENDING_VERIFICATION"));
    }

    @Test
    @DisplayName("Should reject duplicate user registration")
    void testDuplicateUserRegistration() throws Exception {
        // Register first user
        User user = User.builder()
                .email("duplicate@example.com")
                .passwordHash(passwordEncoder.encode("SecurePass123!"))
                .firstName("John")
                .lastName("Doe")
                .build();
        userRepository.save(user);

        // Try to register same email
        mockMvc.perform(post("/api/v1/users/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"duplicate@example.com\",\"password\":\"SecurePass123!\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.success").value(false));
    }

    @Test
    @DisplayName("Should authenticate user and return JWT token")
    void testAuthentication() throws Exception {
        // Create user
        User user = User.builder()
                .email("auth@example.com")
                .passwordHash(passwordEncoder.encode("SecurePass123!"))
                .firstName("Jane")
                .lastName("Doe")
                .build();
        user.verifyEmail();
        userRepository.save(user);

        // Authenticate
        mockMvc.perform(post("/api/v1/users/authenticate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"auth@example.com\",\"password\":\"SecurePass123!\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.accessToken").exists())
                .andExpect(jsonPath("$.data.tokenType").value("Bearer"))
                .andExpect(jsonPath("$.data.expiresIn").value(86400L));
    }

    @Test
    @DisplayName("Should reject invalid credentials")
    void testInvalidCredentials() throws Exception {
        mockMvc.perform(post("/api/v1/users/authenticate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"nonexistent@example.com\",\"password\":\"WrongPass123!\"}"))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Should get user by ID when authenticated")
    void testGetUserById() throws Exception {
        // Create user
        User user = User.builder()
                .email("getuser@example.com")
                .passwordHash(passwordEncoder.encode("SecurePass123!"))
                .firstName("Test")
                .lastName("User")
                .build();
        user.verifyEmail();
        User savedUser = userRepository.save(user);

        // Get user (admin endpoint for simplicity)
        mockMvc.perform(get("/api/v1/users/{userId}", savedUser.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.email").value("getuser@example.com"))
                .andExpect(jsonPath("$.data.firstName").value("Test"))
                .andExpect(jsonPath("$.data.lastName").value("User"));
    }

    @Test
    @DisplayName("Should validate email format during registration")
    void testEmailValidation() throws Exception {
        mockMvc.perform(post("/api/v1/users/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"invalid-email\",\"password\":\"SecurePass123!\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.email").exists());
    }

    @Test
    @DisplayName("Should validate password length during registration")
    void testPasswordValidation() throws Exception {
        mockMvc.perform(post("/api/v1/users/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"test@example.com\",\"password\":\"short\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.password").exists());
    }

    @Test
    @DisplayName("JWT token should contain user claims")
    void testJwtTokenClaims() {
        User user = User.builder()
                .email("claims@example.com")
                .passwordHash(passwordEncoder.encode("SecurePass123!"))
                .firstName("Claims")
                .lastName("Test")
                .build();
        user.verifyEmail();
        userRepository.save(user);

        var userDetails = new com.payment.common.security.UserDetailsImpl(
                user.getId().toString(),
                user.getEmail(),
                user.getPasswordHash(),
                java.util.List.of("ROLE_USER")
        );

        String token = jwtTokenProvider.createToken(userDetails);

        assertThat(token).isNotNull();
        assertThat(jwtTokenProvider.validateToken(token)).isTrue();
        assertThat(jwtTokenProvider.getUserIdFromToken(token)).isEqualTo(user.getId().toString());
    }
}
