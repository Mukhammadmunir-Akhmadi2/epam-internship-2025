package com.epam.edp.demo;

import com.epam.edp.demo.dto.SignInRequestBody;
import com.epam.edp.demo.dto.SignInRespondBody;
import com.epam.edp.demo.dto.SignUpRequestBody;
import com.epam.edp.demo.enums.Role;
import com.epam.edp.demo.exceptions.UserAlreadyExitsException;
import com.epam.edp.demo.model.UserProfile;
import com.epam.edp.demo.security.JwtTokenProvider;
import com.epam.edp.demo.service.impl.AuthServiceImpl;
import com.epam.edp.demo.service.impl.UserServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AuthServiceImplTest {

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private UserServiceImpl userService;

    @Mock
    private JwtTokenProvider jwtTokenProvider;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private AuthServiceImpl authService;

    private final String validPassword = "StrongP@ss1";

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testLoginSuccess() {
        SignInRequestBody request = new SignInRequestBody("user@example.com", validPassword);
        UserProfile user = new UserProfile();
        user.setEmail("user@example.com");
        user.setPassword("hashedPassword");
        user.setFirstName("John");
        user.setLastName("Doe");
        user.setUserId("123");
        user.setRole(Role.USER);

        when(userService.getUserByEmail("user@example.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches(validPassword, "hashedPassword")).thenReturn(true);
        when(jwtTokenProvider.generateJwtToken(user)).thenReturn("fake-jwt");

        SignInRespondBody result = authService.login(request);

        assertNotNull(result);
        assertEquals("fake-jwt", result.getToken());
        assertEquals("user@example.com", result.getUser().getEmail());
        verify(authenticationManager).authenticate(any(UsernamePasswordAuthenticationToken.class));
    }

    @Test
    void testLoginInvalidPassword() {
        SignInRequestBody request = new SignInRequestBody("user@example.com", validPassword);
        UserProfile user = new UserProfile();
        user.setEmail("user@example.com");
        user.setPassword("hashedPassword");

        when(userService.getUserByEmail("user@example.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches(validPassword, "hashedPassword")).thenReturn(false);

        assertThrows(BadCredentialsException.class, () -> authService.login(request));
    }

    @Test
    void testLoginUserNotFound() {
        SignInRequestBody request = new SignInRequestBody("missing@example.com", validPassword);
        when(userService.getUserByEmail("missing@example.com")).thenReturn(Optional.empty());

        assertThrows(UsernameNotFoundException.class, () -> authService.login(request));
    }

    @Test
    void testSignupNewUser() {
        SignUpRequestBody request = new SignUpRequestBody();
        request.setEmail("new@example.com");
        request.setPassword(validPassword);

        when(userService.getUserByEmail("new@example.com")).thenReturn(Optional.empty());
        when(passwordEncoder.encode(validPassword)).thenReturn("encodedPass");

        String result = authService.signup(request);

        assertEquals("User successfully registered", result);
        verify(userService).saveUser(any(UserProfile.class));
    }

    @Test
    void testSignupUserAlreadyExists() {
        SignUpRequestBody request = new SignUpRequestBody();
        request.setEmail("existing@example.com");
        request.setPassword(validPassword);

        UserProfile existingUser = new UserProfile();
        existingUser.setEmail("existing@example.com");
        existingUser.setAccountCreated(true);

        when(userService.getUserByEmail("existing@example.com")).thenReturn(Optional.of(existingUser));

        assertThrows(UserAlreadyExitsException.class, () -> authService.signup(request));
    }

    @Test
    void testSignupTempUserReplaces() {
        SignUpRequestBody request = new SignUpRequestBody();
        request.setEmail("temp@example.com");
        request.setPassword(validPassword);

        UserProfile tempUser = new UserProfile();
        tempUser.setEmail("temp@example.com");
        tempUser.setAccountCreated(false);
        tempUser.setUserId("tempId");

        when(userService.getUserByEmail("temp@example.com")).thenReturn(Optional.of(tempUser));
        when(passwordEncoder.encode(validPassword)).thenReturn("encodedPass");

        String result = authService.signup(request);

        assertEquals("User successfully registered", result);
        verify(userService).deleteUser("tempId");
        verify(userService).saveUser(any(UserProfile.class));
    }
}