package com.hotel.stayease.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import com.hotel.stayease.model.Hotel;
import com.hotel.stayease.model.Room;
import com.hotel.stayease.model.User;
import com.hotel.stayease.repository.UserRepository;
import com.hotel.stayease.security.JwtFilter;
import com.hotel.stayease.security.SecurityConfig;
import com.hotel.stayease.service.HotelService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = HotelController.class,
        excludeFilters = @ComponentScan.Filter(type = FilterType.ASSIGNABLE_TYPE,
                classes = {SecurityConfig.class, JwtFilter.class}))
@AutoConfigureMockMvc(addFilters = false)
class HotelControllerTest {

    @Autowired MockMvc mvc;
    ObjectMapper mapper = new ObjectMapper().registerModule(new JavaTimeModule());
    @MockitoBean HotelService hotelService;
    @MockitoBean UserRepository userRepository;

    private Hotel hotel(long id, String name, String city, int stars, Long managerId) {
        Hotel h = new Hotel();
        h.setId(id); h.setName(name); h.setCity(city); h.setStarRating(stars); h.setManagerId(managerId);
        return h;
    }

    @Test
    void search_returnsFilteredByCityAndStars() throws Exception {
        when(hotelService.findByCity("Mumbai")).thenReturn(List.of(
                hotel(1L, "Grand", "Mumbai", 5, 1L),
                hotel(2L, "Budget", "Mumbai", 2, 1L)));

        mvc.perform(get("/api/hotels").param("city", "Mumbai").param("minStars", "4"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].name").value("Grand"));
    }

    @Test
    void search_pagination_respectsPageAndSize() throws Exception {
        when(hotelService.findByCity("X")).thenReturn(List.of(
                hotel(1L, "A", "X", 3, 1L),
                hotel(2L, "B", "X", 3, 1L),
                hotel(3L, "C", "X", 3, 1L)));

        mvc.perform(get("/api/hotels").param("city", "X").param("page", "1").param("size", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].name").value("C"));
    }

    @Test
    void listAll_noParams_returnsAll() throws Exception {
        when(hotelService.findAll()).thenReturn(List.of(hotel(1L, "A", "X", 3, 1L)));
        mvc.perform(get("/api/hotels/all"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("A"));
    }

    @Test
    void listAll_filterByName() throws Exception {
        when(hotelService.findAll()).thenReturn(List.of(
                hotel(1L, "Grand Plaza", "X", 3, 1L),
                hotel(2L, "Cheap Inn", "X", 3, 1L)));
        mvc.perform(get("/api/hotels/all").param("name", "grand"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].name").value("Grand Plaza"));
    }

    @Test
    void getByManager_returnsMappedDto() throws Exception {
        when(hotelService.findByManagerId(7L)).thenReturn(List.of(hotel(9L, "N", "C", 4, 7L)));
        mvc.perform(get("/api/hotels/by-manager/{id}", 7))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].hotelId").value(9))
                .andExpect(jsonPath("$[0].hotelName").value("N"))
                .andExpect(jsonPath("$[0].city").value("C"));
    }

    @Test
    void availableRooms_returnsRoomDtos() throws Exception {
        Room r = new Room(); r.setId(50L); r.setRoomNumber("101");
        when(hotelService.findAvailableRooms(1L, LocalDate.of(2026, 1, 1), LocalDate.of(2026, 1, 3)))
                .thenReturn(List.of(r));
        mvc.perform(get("/api/hotels/{id}/rooms", 1)
                        .param("checkIn", "2026-01-01").param("checkOut", "2026-01-03"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].roomNumber").value("101"));
    }

    @Test
    void createHotel_missingManagerId_returns400() throws Exception {
        Hotel h = new Hotel(); h.setName("X");
        mvc.perform(post("/api/hotels")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(h)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("managerId is required"));
    }

    @Test
    void createHotel_managerNotFound_returns400() throws Exception {
        Hotel h = new Hotel(); h.setName("X"); h.setManagerId(99L);
        when(userRepository.findById(99L)).thenReturn(Optional.empty());
        mvc.perform(post("/api/hotels")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(h)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Manager not valid"));
    }

    @Test
    void createHotel_notManagerRole_returns400() throws Exception {
        Hotel h = new Hotel(); h.setName("X"); h.setManagerId(5L);
        User u = new User(); u.setId(5L); u.setRole("GUEST");
        when(userRepository.findById(5L)).thenReturn(Optional.of(u));
        mvc.perform(post("/api/hotels")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(h)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createHotel_validManager_returns201() throws Exception {
        Hotel h = new Hotel(); h.setName("X"); h.setManagerId(5L);
        User u = new User(); u.setId(5L); u.setRole("MANAGER");
        when(userRepository.findById(5L)).thenReturn(Optional.of(u));
        when(hotelService.save(any(Hotel.class))).thenAnswer(i -> {
            Hotel saved = i.getArgument(0);
            saved.setId(42L);
            return saved;
        });
        mvc.perform(post("/api/hotels")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(h)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(42));
    }

    @Test
    void updateHotel_returnsUpdatedDto() throws Exception {
        Hotel h = new Hotel(); h.setName("Renamed");
        when(hotelService.save(any(Hotel.class))).thenAnswer(i -> i.getArgument(0));
        mvc.perform(put("/api/hotels/{id}", 7)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(h)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(7))
                .andExpect(jsonPath("$.name").value("Renamed"));
    }

    @Test
    void deleteHotel_returnsMessage() throws Exception {
        mvc.perform(delete("/api/hotels/{id}", 3))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Hotel deleted"))
                .andExpect(jsonPath("$.id").value(3));
    }
}


