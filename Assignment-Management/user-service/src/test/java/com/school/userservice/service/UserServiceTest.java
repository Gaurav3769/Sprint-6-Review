package com.school.userservice.service;

import com.school.userservice.dto.LoginRequest;
import com.school.userservice.dto.LoginResponse;
import com.school.userservice.dto.RegisterRequest;
import com.school.userservice.entity.Role;
import com.school.userservice.entity.User;
import com.school.userservice.repository.UserRepository;
import com.school.userservice.util.JwtUtil;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private JwtUtil jwtUtil;

    @InjectMocks
    private UserService userService;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
    }

    // ---------------- REGISTER TEST CASES ----------------

    @Test
    void register_shouldRegisterStudentSuccessfully() {

        RegisterRequest request = new RegisterRequest();
        request.setName("Gaurav");
        request.setEmail("gaurav@gmail.com");
        request.setPassword("12345");

        when(userRepository.existsByEmail(request.getEmail())).thenReturn(false);
        when(passwordEncoder.encode(request.getPassword())).thenReturn("encodedPass");

        User savedUser = User.builder()
                .id(1L)
                .name("Gaurav")
                .email("gaurav@gmail.com")
                .password("encodedPass")
                .role(Role.STUDENT)
                .build();

        when(userRepository.save(any(User.class))).thenReturn(savedUser);

        User result = userService.register(request);

        assertNotNull(result);
        assertEquals("Gaurav", result.getName());
        assertEquals("gaurav@gmail.com", result.getEmail());
        assertEquals(Role.STUDENT, result.getRole());

        verify(userRepository, times(1)).save(any(User.class));
    }

    @Test
    void register_shouldThrowExceptionIfEmailAlreadyExists() {

        RegisterRequest request = new RegisterRequest();
        request.setEmail("gaurav@gmail.com");

        when(userRepository.existsByEmail(request.getEmail())).thenReturn(true);

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> userService.register(request));

        assertEquals("Email already registered", ex.getMessage());

        verify(userRepository, never()).save(any(User.class));
    }


    // ---------------- LOGIN TEST CASES ----------------

    @Test
    void login_shouldLoginSuccessfullyAndReturnToken() {

        LoginRequest request = new LoginRequest();
        request.setEmail("gaurav@gmail.com");
        request.setPassword("12345");

        User user = User.builder()
                .id(10L)
                .name("Gaurav")
                .email("gaurav@gmail.com")
                .password("encodedPass")
                .role(Role.STUDENT)
                .build();

        when(userRepository.findByEmail(request.getEmail()))
                .thenReturn(Optional.of(user));

        when(jwtUtil.generateToken(user.getId(), user.getEmail(), user.getRole().name()))
                .thenReturn("jwt-token-123");

        LoginResponse response = userService.login(request);

        assertNotNull(response);
        assertEquals("jwt-token-123", response.getToken());
        assertEquals("STUDENT", response.getRole());

        verify(authenticationManager, times(1)).authenticate(
                any(UsernamePasswordAuthenticationToken.class)
        );
    }

    @Test
    void login_shouldThrowExceptionIfUserNotFound() {

        LoginRequest request = new LoginRequest();
        request.setEmail("unknown@gmail.com");
        request.setPassword("12345");

        when(userRepository.findByEmail(request.getEmail()))
                .thenReturn(Optional.empty());

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> userService.login(request));

        assertEquals("User not found", ex.getMessage());
    }

    // ---------------- ROLE TEST CASES ----------------

    @Test
    void getRoleById_shouldReturnRoleSuccessfully() {

        User user = User.builder()
                .id(5L)
                .email("abc@gmail.com")
                .role(Role.STUDENT)
                .build();

        when(userRepository.findById(5L)).thenReturn(Optional.of(user));

        String role = userService.getRoleById(5L);

        assertEquals("STUDENT", role);
    }

    @Test
    void getRoleById_shouldThrowExceptionIfUserNotFound() {

        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> userService.getRoleById(99L));

        assertEquals("User not found", ex.getMessage());
    }
}
