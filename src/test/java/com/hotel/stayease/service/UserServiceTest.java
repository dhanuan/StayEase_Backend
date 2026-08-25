package com.hotel.stayease.service;

import com.hotel.stayease.model.User;
import com.hotel.stayease.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock UserRepository userRepository;
    @Mock PasswordEncoder passwordEncoder;
    @InjectMocks UserService userService;

    @Test
    void register_defaultsToGuest_andEncodesPassword() {
        when(passwordEncoder.encode("secret")).thenReturn("ENC");
        when(userRepository.save(any(User.class))).thenAnswer(i -> i.getArgument(0));

        User u = userService.register("Alice", "alice@x.com", "secret");

        ArgumentCaptor<User> cap = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(cap.capture());
        User saved = cap.getValue();
        assertEquals("Alice", saved.getName());
        assertEquals("alice@x.com", saved.getEmail());
        assertEquals("ENC", saved.getPassword());
        assertEquals("GUEST", saved.getRole());
        assertSame(saved, u);
    }

    @Test
    void register_withExplicitRole_setsRole() {
        when(passwordEncoder.encode("pw")).thenReturn("ENC");
        when(userRepository.save(any(User.class))).thenAnswer(i -> i.getArgument(0));

        User u = userService.register("Bob", "b@x.com", "pw", "MANAGER");
        assertEquals("MANAGER", u.getRole());
    }

    @Test
    void register_withNullRole_defaultsToGuest() {
        when(passwordEncoder.encode("pw")).thenReturn("ENC");
        when(userRepository.save(any(User.class))).thenAnswer(i -> i.getArgument(0));

        User u = userService.register("Bob", "b@x.com", "pw", null);
        assertEquals("GUEST", u.getRole());
    }

    @Test
    void findByEmail_delegatesToRepository() {
        User u = new User();
        when(userRepository.findByEmail("q@x.com")).thenReturn(Optional.of(u));
        assertSame(u, userService.findByEmail("q@x.com").orElseThrow());
    }

    @Test
    void findByEmail_missing_returnsEmpty() {
        when(userRepository.findByEmail("no@x.com")).thenReturn(Optional.empty());
        assertTrue(userService.findByEmail("no@x.com").isEmpty());
    }
}

