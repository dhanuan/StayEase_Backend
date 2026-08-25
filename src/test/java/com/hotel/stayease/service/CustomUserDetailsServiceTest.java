package com.hotel.stayease.service;

import com.hotel.stayease.model.User;
import com.hotel.stayease.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CustomUserDetailsServiceTest {

    @Mock UserRepository userRepository;
    @InjectMocks CustomUserDetailsService service;

    @Test
    void loadUserByUsername_returnsAuthorityWithRolePrefix() {
        User u = new User();
        u.setEmail("m@x.com");
        u.setPassword("ENC");
        u.setRole("MANAGER");
        when(userRepository.findByEmail("m@x.com")).thenReturn(Optional.of(u));

        UserDetails details = service.loadUserByUsername("m@x.com");
        assertEquals("m@x.com", details.getUsername());
        assertEquals("ENC", details.getPassword());
        assertTrue(details.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_MANAGER")));
    }

    @Test
    void loadUserByUsername_notFound_throws() {
        when(userRepository.findByEmail("nope@x.com")).thenReturn(Optional.empty());
        assertThrows(UsernameNotFoundException.class,
                () -> service.loadUserByUsername("nope@x.com"));
    }
}

