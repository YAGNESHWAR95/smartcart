package com.smartcart.auth;

import com.smartcart.auth.dto.AuthResponse;
import com.smartcart.auth.dto.LoginRequest;
import com.smartcart.auth.dto.RegisterRequest;
import com.smartcart.auth.service.AuthService;
import com.smartcart.exception.BadRequestException;
import com.smartcart.exception.DuplicateResourceException;
import com.smartcart.security.JwtService;
import com.smartcart.user.document.Role;
import com.smartcart.user.document.User;
import com.smartcart.user.repository.UserRepository;
import com.smartcart.user.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private AuthenticationManager authenticationManager;

    private PasswordEncoder passwordEncoder;
    private JwtService jwtService;
    private UserService userService;
    private AuthService authService;

    @BeforeEach
    void setUp() {
        passwordEncoder = new BCryptPasswordEncoder();
        jwtService = new JwtService("TestJwtSecretKeyForSmartCartUnitTests2026LongEnough", 3600000L);
        userService = new UserService(userRepository);
        authService = new AuthService(userRepository, userService, passwordEncoder, jwtService, authenticationManager);
    }

    @Test
    void registerHashesPasswordAndReturnsJwt() {
        RegisterRequest request = new RegisterRequest("Aarav Sharma", "Aarav@Example.com", "Secret@123", "Secret@123");
        when(userRepository.existsByEmailIgnoreCase("aarav@example.com")).thenReturn(false);
        when(userRepository.save(any(User.class))).thenAnswer(inv -> {
            User u = inv.getArgument(0);
            u.setId("user-1");
            return u;
        });

        AuthResponse response = authService.register(request);

        assertThat(response.token()).isNotBlank();
        assertThat(jwtService.isTokenValid(response.token())).isTrue();
        assertThat(response.user().email()).isEqualTo("aarav@example.com");
        assertThat(response.user().role()).isEqualTo(Role.CUSTOMER);
        verify(userRepository).save(any(User.class));
    }

    @Test
    void registerRejectsPasswordMismatch() {
        RegisterRequest request = new RegisterRequest("Aarav", "aarav@example.com", "Secret@123", "Different@123");
        assertThatThrownBy(() -> authService.register(request))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("do not match");
    }

    @Test
    void registerRejectsDuplicateEmail() {
        RegisterRequest request = new RegisterRequest("Aarav", "aarav@example.com", "Secret@123", "Secret@123");
        when(userRepository.existsByEmailIgnoreCase("aarav@example.com")).thenReturn(true);

        assertThatThrownBy(() -> authService.register(request))
                .isInstanceOf(DuplicateResourceException.class);
    }

    @Test
    void loginAuthenticatesAndReturnsJwt() {
        User user = new User("Admin", "admin@smartcart.com", passwordEncoder.encode("Admin@123"), Role.ADMIN);
        user.setId("admin-1");
        when(userRepository.findByEmailIgnoreCase("admin@smartcart.com")).thenReturn(Optional.of(user));

        AuthResponse response = authService.login(new LoginRequest("admin@smartcart.com", "Admin@123"));

        verify(authenticationManager).authenticate(any(UsernamePasswordAuthenticationToken.class));
        assertThat(response.user().role()).isEqualTo(Role.ADMIN);
        assertThat(jwtService.extractEmail(response.token())).isEqualTo("admin@smartcart.com");
    }
}
