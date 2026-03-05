package com.pinecone.service;

import com.pinecone.dto.AuthResponse;
import com.pinecone.dto.LoginRequest;
import com.pinecone.dto.RegisterRequest;
import com.pinecone.entity.User;
import com.pinecone.repository.UserRepository;
import com.pinecone.util.JwtUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtUtil jwtUtil;

    @InjectMocks
    private AuthService authService;

    private User activeUser;

    @BeforeEach
    void setUp() {
        activeUser = User.builder()
                .id(1L)
                .firstName("John")
                .lastName("Doe")
                .email("john.doe@example.com")
                .password("$2a$10$encodedPassword")
                .phoneNumber("1234567890")
                .active(true)
                .build();
    }

    @Test
    void register_WithValidData_ShouldReturnAuthResponse() {
        RegisterRequest request = new RegisterRequest(
                "John", "Doe", "john.doe@example.com", "securePass1", "1234567890"
        );

        when(userRepository.existsByEmail("john.doe@example.com")).thenReturn(false);
        when(passwordEncoder.encode("securePass1")).thenReturn("$2a$10$encodedPassword");
        when(userRepository.save(any(User.class))).thenReturn(activeUser);
        when(jwtUtil.generateToken("john.doe@example.com")).thenReturn("jwt-token-value");

        AuthResponse response = authService.register(request);

        assertThat(response).isNotNull();
        assertThat(response.getToken()).isEqualTo("jwt-token-value");
        assertThat(response.getType()).isEqualTo("Bearer");
        assertThat(response.getUserId()).isEqualTo(1L);
        assertThat(response.getEmail()).isEqualTo("john.doe@example.com");
        assertThat(response.getFirstName()).isEqualTo("John");
        assertThat(response.getLastName()).isEqualTo("Doe");

        verify(userRepository).existsByEmail("john.doe@example.com");
        verify(passwordEncoder).encode("securePass1");
        verify(userRepository).save(any(User.class));
        verify(jwtUtil).generateToken("john.doe@example.com");
    }

    @Test
    void register_WithDuplicateEmail_ShouldThrowRuntimeException() {
        RegisterRequest request = new RegisterRequest(
                "John", "Doe", "john.doe@example.com", "securePass1", null
        );

        when(userRepository.existsByEmail("john.doe@example.com")).thenReturn(true);

        assertThatThrownBy(() -> authService.register(request))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("Email already registered");

        verify(userRepository).existsByEmail("john.doe@example.com");
        verify(userRepository, never()).save(any());
        verify(jwtUtil, never()).generateToken(any());
    }

    @Test
    void register_ShouldEncodePasswordBeforeSaving() {
        RegisterRequest request = new RegisterRequest(
                "Jane", "Smith", "jane@example.com", "rawPassword", null
        );

        User savedUser = User.builder()
                .id(2L)
                .firstName("Jane")
                .lastName("Smith")
                .email("jane@example.com")
                .password("$2a$10$hashedRawPassword")
                .active(true)
                .build();

        when(userRepository.existsByEmail("jane@example.com")).thenReturn(false);
        when(passwordEncoder.encode("rawPassword")).thenReturn("$2a$10$hashedRawPassword");
        when(userRepository.save(any(User.class))).thenReturn(savedUser);
        when(jwtUtil.generateToken("jane@example.com")).thenReturn("some-token");

        authService.register(request);

        verify(passwordEncoder).encode("rawPassword");
        verify(userRepository).save(argThat(user ->
                user.getPassword().equals("$2a$10$hashedRawPassword") &&
                !user.getPassword().equals("rawPassword")
        ));
    }

    @Test
    void login_WithValidCredentials_ShouldReturnAuthResponse() {
        LoginRequest request = new LoginRequest("john.doe@example.com", "securePass1");

        when(userRepository.findByEmail("john.doe@example.com")).thenReturn(Optional.of(activeUser));
        when(passwordEncoder.matches("securePass1", "$2a$10$encodedPassword")).thenReturn(true);
        when(jwtUtil.generateToken("john.doe@example.com")).thenReturn("jwt-token-value");

        AuthResponse response = authService.login(request);

        assertThat(response).isNotNull();
        assertThat(response.getToken()).isEqualTo("jwt-token-value");
        assertThat(response.getType()).isEqualTo("Bearer");
        assertThat(response.getUserId()).isEqualTo(1L);
        assertThat(response.getEmail()).isEqualTo("john.doe@example.com");
        assertThat(response.getFirstName()).isEqualTo("John");
        assertThat(response.getLastName()).isEqualTo("Doe");

        verify(userRepository).findByEmail("john.doe@example.com");
        verify(passwordEncoder).matches("securePass1", "$2a$10$encodedPassword");
        verify(jwtUtil).generateToken("john.doe@example.com");
    }

    @Test
    void login_WithNonExistentEmail_ShouldThrowRuntimeException() {
        LoginRequest request = new LoginRequest("unknown@example.com", "anyPassword");

        when(userRepository.findByEmail("unknown@example.com")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> authService.login(request))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("Invalid email or password");

        verify(userRepository).findByEmail("unknown@example.com");
        verify(passwordEncoder, never()).matches(any(), any());
        verify(jwtUtil, never()).generateToken(any());
    }

    @Test
    void login_WithWrongPassword_ShouldThrowRuntimeException() {
        LoginRequest request = new LoginRequest("john.doe@example.com", "wrongPassword");

        when(userRepository.findByEmail("john.doe@example.com")).thenReturn(Optional.of(activeUser));
        when(passwordEncoder.matches("wrongPassword", "$2a$10$encodedPassword")).thenReturn(false);

        assertThatThrownBy(() -> authService.login(request))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("Invalid email or password");

        verify(userRepository).findByEmail("john.doe@example.com");
        verify(passwordEncoder).matches("wrongPassword", "$2a$10$encodedPassword");
        verify(jwtUtil, never()).generateToken(any());
    }

    @Test
    void login_WithInactiveAccount_ShouldThrowRuntimeException() {
        User inactiveUser = User.builder()
                .id(2L)
                .firstName("Inactive")
                .lastName("User")
                .email("inactive@example.com")
                .password("$2a$10$encodedPassword")
                .active(false)
                .build();

        LoginRequest request = new LoginRequest("inactive@example.com", "securePass1");

        when(userRepository.findByEmail("inactive@example.com")).thenReturn(Optional.of(inactiveUser));
        when(passwordEncoder.matches("securePass1", "$2a$10$encodedPassword")).thenReturn(true);

        assertThatThrownBy(() -> authService.login(request))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("User account is not active");

        verify(userRepository).findByEmail("inactive@example.com");
        verify(passwordEncoder).matches("securePass1", "$2a$10$encodedPassword");
        verify(jwtUtil, never()).generateToken(any());
    }
}
