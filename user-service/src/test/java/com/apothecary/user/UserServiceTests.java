package com.apothecary.user;

import com.apothecary.user.dto.AuthResponse;
import com.apothecary.user.dto.LoginRequest;
import com.apothecary.user.dto.RegisterRequest;
import com.apothecary.user.exception.DuplicateResourceException;
import com.apothecary.user.repository.UserRepository;
import com.apothecary.user.security.JwtUtils;
import com.apothecary.user.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class UserServiceTests {

    @Autowired
    private UserService userService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtils jwtUtils;

    @Test
    void testUserRegistrationAndPasswordHashing() {
        String testEmail = "testuser_" + System.currentTimeMillis() + "@test.com";
        RegisterRequest request = RegisterRequest.builder()
                .name("Test User")
                .email(testEmail)
                .password("TestPassword123")
                .phone("1234567890")
                .build();

        AuthResponse response = userService.register(request);

        assertNotNull(response);
        assertNotNull(response.getToken());
        assertEquals(testEmail, response.getEmail());
        assertEquals("CUSTOMER", response.getRole());

        // Verify password was hashed in database and never saved plain text
        var savedUser = userRepository.findByEmail(testEmail).orElseThrow();
        assertNotEquals("TestPassword123", savedUser.getPassword());
        assertTrue(passwordEncoder.matches("TestPassword123", savedUser.getPassword()));
    }

    @Test
    void testDuplicateEmailRegistrationThrowsException() {
        String testEmail = "duplicate_" + System.currentTimeMillis() + "@test.com";
        RegisterRequest request = RegisterRequest.builder()
                .name("First User")
                .email(testEmail)
                .password("Password123")
                .phone("1112223333")
                .build();

        userService.register(request);

        assertThrows(DuplicateResourceException.class, () -> {
            userService.register(request);
        });
    }

    @Test
    void testLoginSuccess() {
        String testEmail = "login_" + System.currentTimeMillis() + "@test.com";
        RegisterRequest regReq = RegisterRequest.builder()
                .name("Login User")
                .email(testEmail)
                .password("Secret123")
                .phone("5551234567")
                .build();
        userService.register(regReq);

        LoginRequest loginReq = LoginRequest.builder()
                .email(testEmail)
                .password("Secret123")
                .build();

        AuthResponse auth = userService.login(loginReq);
        assertNotNull(auth.getToken());
        assertEquals(testEmail, auth.getEmail());
        assertTrue(jwtUtils.validateToken(auth.getToken()));
        assertEquals(testEmail, jwtUtils.getEmailFromToken(auth.getToken()));
        assertEquals("CUSTOMER", jwtUtils.getRoleFromToken(auth.getToken()));
    }

    @Test
    void testLoginFailureInvalidPassword() {
        String testEmail = "invalidpass_" + System.currentTimeMillis() + "@test.com";
        RegisterRequest regReq = RegisterRequest.builder()
                .name("Fail User")
                .email(testEmail)
                .password("CorrectPassword")
                .phone("5559876543")
                .build();
        userService.register(regReq);

        LoginRequest loginReq = LoginRequest.builder()
                .email(testEmail)
                .password("WrongPassword")
                .build();

        assertThrows(BadCredentialsException.class, () -> {
            userService.login(loginReq);
        });
    }

    @Test
    void testJwtTokenGenerationAndClaims() {
        String token = jwtUtils.generateToken(999L, "token@apothecary.com", "ADMIN");
        assertNotNull(token);
        assertTrue(jwtUtils.validateToken(token));
        assertEquals("token@apothecary.com", jwtUtils.getEmailFromToken(token));
        assertEquals("ADMIN", jwtUtils.getRoleFromToken(token));
        assertEquals(999L, jwtUtils.getUserIdFromToken(token));
    }
}
