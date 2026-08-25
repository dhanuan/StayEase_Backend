package com.hotel.stayease.service;

import com.hotel.stayease.dto.AuthResponse;
import com.hotel.stayease.model.User;
import com.hotel.stayease.repository.UserRepository;
import com.hotel.stayease.security.JwtUtil;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock AuthenticationManager authenticationManager;
    @Mock JwtUtil jwtUtil;
    @Mock UserService userService;
    @Mock UserRepository userRepository;
    @InjectMocks AuthService authService;

    @Test
    void login_success_returnsTokenRoleEmail() {
        User u = new User();
        u.setEmail("a@x.com");
        u.setRole("ADMIN");
        Authentication auth = new UsernamePasswordAuthenticationToken("a@x.com", "pw");
        when(authenticationManager.authenticate(any())).thenReturn(auth);
        when(jwtUtil.generateToken("a@x.com")).thenReturn("TOKEN");
        when(userRepository.findByEmail("a@x.com")).thenReturn(Optional.of(u));

        AuthResponse resp = authService.login("a@x.com", "pw");
        assertEquals("TOKEN", resp.getToken());
        assertEquals("ADMIN", resp.getRole());
        assertEquals("a@x.com", resp.getEmail());
    }

    @Test
    void login_badCredentials_bubblesUp() {
        when(authenticationManager.authenticate(any())).thenThrow(new BadCredentialsException("bad"));
        assertThrows(BadCredentialsException.class, () -> authService.login("a@x.com", "wrong"));
        verifyNoInteractions(jwtUtil);
    }

    @Test
    void login_userMissingAfterAuth_throws() {
        when(authenticationManager.authenticate(any())).thenReturn(new UsernamePasswordAuthenticationToken("g@x.com", "pw"));
        when(jwtUtil.generateToken("g@x.com")).thenReturn("T");
        when(userRepository.findByEmail("g@x.com")).thenReturn(Optional.empty());
        RuntimeException ex = assertThrows(RuntimeException.class, () -> authService.login("g@x.com", "pw"));
        assertTrue(ex.getMessage().contains("not found"));
    }

    @Test
    void register_delegatesToUserService() {
        User u = new User();
        when(userService.register("N", "e@x.com", "pw")).thenReturn(u);
        assertSame(u, authService.register("N", "e@x.com", "pw"));
    }

    @Test
    void registerWithRole_delegatesToUserService() {
        User u = new User();
        when(userService.register("N", "e@x.com", "pw", "MANAGER")).thenReturn(u);
        assertSame(u, authService.registerWithRole("N", "e@x.com", "pw", "MANAGER"));
    }
}

