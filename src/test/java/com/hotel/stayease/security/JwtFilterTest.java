package com.hotel.stayease.security;

import com.hotel.stayease.model.User;
import com.hotel.stayease.repository.UserRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class JwtFilterTest {

    @Mock JwtUtil jwtUtil;
    @Mock UserRepository userRepository;
    @Mock TokenBlacklist tokenBlacklist;
    @InjectMocks JwtFilter filter;

    @AfterEach
    void clear() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void noAuthHeader_doesNotAuthenticate() throws Exception {
        MockHttpServletRequest req = new MockHttpServletRequest();
        MockHttpServletResponse resp = new MockHttpServletResponse();
        FilterChain chain = mock(FilterChain.class);

        filter.doFilter(req, resp, chain);

        assertNull(SecurityContextHolder.getContext().getAuthentication());
        verify(chain).doFilter(req, resp);
        verifyNoInteractions(jwtUtil, userRepository);
    }

    @Test
    void nonBearerHeader_ignored() throws Exception {
        MockHttpServletRequest req = new MockHttpServletRequest();
        req.addHeader("Authorization", "Basic xyz");
        FilterChain chain = mock(FilterChain.class);

        filter.doFilter(req, new MockHttpServletResponse(), chain);

        assertNull(SecurityContextHolder.getContext().getAuthentication());
        verifyNoInteractions(jwtUtil);
    }

    @Test
    void validToken_authenticatesWithRole() throws Exception {
        MockHttpServletRequest req = new MockHttpServletRequest();
        req.addHeader("Authorization", "Bearer TOKEN");
        MockHttpServletResponse resp = new MockHttpServletResponse();
        FilterChain chain = mock(FilterChain.class);

        User u = new User();
        u.setEmail("a@x.com");
        u.setRole("ADMIN");

        when(tokenBlacklist.isBlacklisted("TOKEN")).thenReturn(false);
        when(jwtUtil.validateToken("TOKEN")).thenReturn(true);
        when(jwtUtil.extractSubject("TOKEN")).thenReturn("a@x.com");
        when(userRepository.findByEmail("a@x.com")).thenReturn(Optional.of(u));

        filter.doFilter(req, resp, chain);

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        assertNotNull(auth);
        assertEquals("a@x.com", auth.getPrincipal());
        assertTrue(auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN")));
        verify(chain).doFilter(req, resp);
    }

    @Test
    void blacklistedToken_notAuthenticated() throws Exception {
        MockHttpServletRequest req = new MockHttpServletRequest();
        req.addHeader("Authorization", "Bearer TOKEN");
        FilterChain chain = mock(FilterChain.class);

        when(tokenBlacklist.isBlacklisted("TOKEN")).thenReturn(true);

        filter.doFilter(req, new MockHttpServletResponse(), chain);

        assertNull(SecurityContextHolder.getContext().getAuthentication());
        verify(jwtUtil, never()).extractSubject(anyString());
    }

    @Test
    void invalidToken_notAuthenticated() throws Exception {
        MockHttpServletRequest req = new MockHttpServletRequest();
        req.addHeader("Authorization", "Bearer BAD");
        FilterChain chain = mock(FilterChain.class);

        when(tokenBlacklist.isBlacklisted("BAD")).thenReturn(false);
        when(jwtUtil.validateToken("BAD")).thenReturn(false);

        filter.doFilter(req, new MockHttpServletResponse(), chain);

        assertNull(SecurityContextHolder.getContext().getAuthentication());
        verify(userRepository, never()).findByEmail(anyString());
    }

    @Test
    void validToken_butUserMissing_doesNotAuthenticate() throws Exception {
        MockHttpServletRequest req = new MockHttpServletRequest();
        req.addHeader("Authorization", "Bearer TOKEN");
        FilterChain chain = mock(FilterChain.class);

        when(tokenBlacklist.isBlacklisted("TOKEN")).thenReturn(false);
        when(jwtUtil.validateToken("TOKEN")).thenReturn(true);
        when(jwtUtil.extractSubject("TOKEN")).thenReturn("ghost@x.com");
        when(userRepository.findByEmail("ghost@x.com")).thenReturn(Optional.empty());

        filter.doFilter(req, new MockHttpServletResponse(), chain);

        assertNull(SecurityContextHolder.getContext().getAuthentication());
    }
}


