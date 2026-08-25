package com.hotel.stayease.controller;

import com.hotel.stayease.model.User;
import com.hotel.stayease.repository.UserRepository;
import com.hotel.stayease.security.JwtFilter;
import com.hotel.stayease.security.SecurityConfig;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Optional;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = UserController.class,
        excludeFilters = @ComponentScan.Filter(type = FilterType.ASSIGNABLE_TYPE,
                classes = {SecurityConfig.class, JwtFilter.class}))
@AutoConfigureMockMvc(addFilters = false)
class UserControllerTest {

    @Autowired MockMvc mvc;
    @MockitoBean UserRepository userRepository;

    @Test
    void getManagerIdByEmail_found_returnsUserInfo() throws Exception {
        User u = new User();
        u.setId(7L); u.setName("Mgr"); u.setEmail("m@x.com"); u.setRole("MANAGER");
        when(userRepository.findByEmailIgnoreCaseAndRole("m@x.com", "MANAGER"))
                .thenReturn(Optional.of(u));

        mvc.perform(get("/api/users/manager-id").param("email", "m@x.com"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(7))
                .andExpect(jsonPath("$.name").value("Mgr"))
                .andExpect(jsonPath("$.role").value("MANAGER"));
    }

    @Test
    void getManagerIdByEmail_notFound_returns404() throws Exception {
        when(userRepository.findByEmailIgnoreCaseAndRole("nope@x.com", "MANAGER"))
                .thenReturn(Optional.empty());
        mvc.perform(get("/api/users/manager-id").param("email", "nope@x.com"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("No manager found with the given email"));
    }

    @Test
    void getAllManagers_returnsMapList() throws Exception {
        User a = new User(); a.setId(1L); a.setName("A"); a.setEmail("a@x.com"); a.setRole("MANAGER");
        User b = new User(); b.setId(2L); b.setName("B"); b.setEmail("b@x.com"); b.setRole("MANAGER");
        when(userRepository.findByRole("MANAGER")).thenReturn(List.of(a, b));

        mvc.perform(get("/api/users/managers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].managerId").value(1))
                .andExpect(jsonPath("$[0].managerName").value("A"))
                .andExpect(jsonPath("$[1].email").value("b@x.com"));
    }
}

