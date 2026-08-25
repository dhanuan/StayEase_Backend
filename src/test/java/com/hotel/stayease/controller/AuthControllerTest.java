package com.hotel.stayease.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import com.hotel.stayease.dto.AuthRequest;
import com.hotel.stayease.dto.AuthResponse;
import com.hotel.stayease.dto.RegisterAdminRequest;
import com.hotel.stayease.dto.RegisterRequest;
import com.hotel.stayease.model.User;
import com.hotel.stayease.security.JwtFilter;
import com.hotel.stayease.security.SecurityConfig;
import com.hotel.stayease.security.TokenBlacklist;
import com.hotel.stayease.service.AuthService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = AuthController.class,
        excludeFilters = @ComponentScan.Filter(type = FilterType.ASSIGNABLE_TYPE,
                classes = {SecurityConfig.class, JwtFilter.class}))
@AutoConfigureMockMvc(addFilters = false)
class AuthControllerTest {

    @Autowired MockMvc mvc;
    ObjectMapper mapper = new ObjectMapper().registerModule(new JavaTimeModule());

    @MockitoBean AuthService authService;
    @MockitoBean TokenBlacklist tokenBlacklist;

    private MockHttpServletRequestBuilder json(MockHttpServletRequestBuilder rb, Object body) throws Exception {
        return rb.contentType(MediaType.APPLICATION_JSON).content(mapper.writeValueAsString(body));
    }

    @Test
    void register_valid_returns201WithEmail() throws Exception {
        RegisterRequest req = new RegisterRequest();
        req.setName("Alice");
        req.setEmail("alice@x.com");
        req.setPassword("secret1");
        User u = new User(); u.setEmail("alice@x.com");
        when(authService.register("Alice", "alice@x.com", "secret1")).thenReturn(u);

        mvc.perform(json(post("/api/auth/register"), req))
                .andExpect(status().isCreated())
                .andExpect(content().string("alice@x.com"));
    }

    @Test
    void register_invalid_returns400() throws Exception {
        RegisterRequest req = new RegisterRequest();
        req.setName("");
        req.setEmail("bad");
        req.setPassword("x");
        mvc.perform(json(post("/api/auth/register"), req))
                .andExpect(status().isBadRequest());
    }

    @Test
    void login_success_returns200WithToken() throws Exception {
        AuthRequest req = new AuthRequest();
        req.setEmail("a@x.com"); req.setPassword("pw");
        when(authService.login("a@x.com", "pw")).thenReturn(new AuthResponse("TOK", "ADMIN", "a@x.com"));

        mvc.perform(json(post("/api/auth/login"), req))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value("TOK"))
                .andExpect(jsonPath("$.role").value("ADMIN"))
                .andExpect(jsonPath("$.email").value("a@x.com"));
    }

    @Test
    void registerAdmin_valid_returns201() throws Exception {
        RegisterAdminRequest req = new RegisterAdminRequest();
        req.setName("M"); req.setEmail("m@x.com"); req.setPassword("secret1"); req.setRole("MANAGER");
        User u = new User(); u.setEmail("m@x.com"); u.setRole("MANAGER");
        when(authService.registerWithRole("M", "m@x.com", "secret1", "MANAGER")).thenReturn(u);

        mvc.perform(json(post("/api/auth/register-admin"), req))
                .andExpect(status().isCreated())
                .andExpect(content().string("m@x.com (MANAGER)"));
    }

    @Test
    void registerAdmin_invalidRole_returns400() throws Exception {
        RegisterAdminRequest req = new RegisterAdminRequest();
        req.setName("M"); req.setEmail("m@x.com"); req.setPassword("secret1"); req.setRole("HACKER");
        mvc.perform(json(post("/api/auth/register-admin"), req))
                .andExpect(status().isBadRequest());
    }

    @Test
    void logout_withBearer_blacklistsToken() throws Exception {
        mvc.perform(post("/api/auth/logout").header("Authorization", "Bearer XYZ"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Logout successful"));
        verify(tokenBlacklist).blacklist("XYZ");
    }

    @Test
    void logout_withoutBearer_stillReturnsOk() throws Exception {
        mvc.perform(post("/api/auth/logout"))
                .andExpect(status().isOk());
        verify(tokenBlacklist, never()).blacklist(anyString());
    }
}

