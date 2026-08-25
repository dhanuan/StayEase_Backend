package com.hotel.stayease.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import com.hotel.stayease.model.Hotel;
import com.hotel.stayease.model.Room;
import com.hotel.stayease.model.User;
import com.hotel.stayease.repository.HotelRepository;
import com.hotel.stayease.repository.RoomRepository;
import com.hotel.stayease.repository.UserRepository;
import com.hotel.stayease.security.JwtFilter;
import com.hotel.stayease.security.SecurityConfig;
import com.hotel.stayease.service.RoomService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = RoomController.class,
        excludeFilters = @ComponentScan.Filter(type = FilterType.ASSIGNABLE_TYPE,
                classes = {SecurityConfig.class, JwtFilter.class}))
@AutoConfigureMockMvc(addFilters = false)
class RoomControllerTest {

    @Autowired MockMvc mvc;
    ObjectMapper mapper = new ObjectMapper().registerModule(new JavaTimeModule());
    @MockitoBean RoomService roomService;
    @MockitoBean HotelRepository hotelRepository;
    @MockitoBean RoomRepository roomRepository;
    @MockitoBean UserRepository userRepository;

    private User manager;
    private Hotel hotel;

    @BeforeEach
    void setUp() {
        manager = new User(); manager.setId(1L); manager.setEmail("m@x.com"); manager.setRole("MANAGER");
        hotel = new Hotel(); hotel.setId(10L); hotel.setName("H"); hotel.setManagerId(1L);
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("m@x.com", null, List.of()));
    }

    @AfterEach
    void clear() { SecurityContextHolder.clearContext(); }

    private Room sampleRoom() {
        Room r = new Room();
        r.setId(50L);
        r.setRoomNumber("101");
        r.setRoomType("SUITE");
        r.setPricePerNight(BigDecimal.valueOf(200));
        r.setMaxOccupancy(2);
        r.setActive(true);
        r.setHotel(hotel);
        return r;
    }

    @Test
    void getAllRoomsByHotel_hotelExists_returnsList() throws Exception {
        when(hotelRepository.findById(10L)).thenReturn(Optional.of(hotel));
        when(roomService.findByHotelId(10L)).thenReturn(List.of(sampleRoom()));
        mvc.perform(get("/api/hotels/{hotelId}/rooms/all", 10))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(50));
    }

    @Test
    void getAllRoomsByHotel_notFound_returns404() throws Exception {
        when(hotelRepository.findById(99L)).thenReturn(Optional.empty());
        mvc.perform(get("/api/hotels/{hotelId}/rooms/all", 99))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Hotel not found"));
    }

    @Test
    void createRoom_byOwningManager_returns201() throws Exception {
        Room in = new Room(); in.setRoomNumber("102");
        when(userRepository.findByEmail("m@x.com")).thenReturn(Optional.of(manager));
        when(hotelRepository.findById(10L)).thenReturn(Optional.of(hotel));
        when(roomService.createRoom(eq(10L), any(Room.class))).thenReturn(sampleRoom());

        mvc.perform(post("/api/hotels/{hotelId}/rooms", 10)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(in)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.roomNumber").value("101"));
    }

    @Test
    void createRoom_byDifferentManager_returns403() throws Exception {
        User other = new User(); other.setId(2L); other.setRole("MANAGER");
        when(userRepository.findByEmail("m@x.com")).thenReturn(Optional.of(other));
        when(hotelRepository.findById(10L)).thenReturn(Optional.of(hotel));

        mvc.perform(post("/api/hotels/{hotelId}/rooms", 10)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isForbidden());
        verify(roomService, never()).createRoom(anyLong(), any());
    }

    @Test
    void updateRoom_byOwningManager_returnsOk() throws Exception {
        Room existing = sampleRoom();
        Room update = new Room(); update.setRoomNumber("999");
        when(userRepository.findByEmail("m@x.com")).thenReturn(Optional.of(manager));
        when(roomService.findById(50L)).thenReturn(Optional.of(existing));
        when(roomService.update(any(Room.class))).thenAnswer(i -> i.getArgument(0));

        mvc.perform(put("/api/rooms/{id}", 50)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(update)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.roomNumber").value("999"));
    }

    @Test
    void updateRoom_byDifferentManager_returns403() throws Exception {
        User other = new User(); other.setId(2L);
        Room existing = sampleRoom();
        when(userRepository.findByEmail("m@x.com")).thenReturn(Optional.of(other));
        when(roomService.findById(50L)).thenReturn(Optional.of(existing));

        mvc.perform(put("/api/rooms/{id}", 50)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void deleteRoom_byOwningManager_returns204() throws Exception {
        Room existing = sampleRoom();
        when(userRepository.findByEmail("m@x.com")).thenReturn(Optional.of(manager));
        when(roomService.findById(50L)).thenReturn(Optional.of(existing));

        mvc.perform(delete("/api/rooms/{id}", 50))
                .andExpect(status().isNoContent());
        verify(roomService).delete(50L);
    }

    @Test
    void deleteRoom_byDifferentManager_returns403() throws Exception {
        User other = new User(); other.setId(2L);
        Room existing = sampleRoom();
        when(userRepository.findByEmail("m@x.com")).thenReturn(Optional.of(other));
        when(roomService.findById(50L)).thenReturn(Optional.of(existing));

        mvc.perform(delete("/api/rooms/{id}", 50))
                .andExpect(status().isForbidden());
        verify(roomService, never()).delete(anyLong());
    }

    @Test
    void toggleStatus_flipsAndReturnsDto() throws Exception {
        Room existing = sampleRoom(); // active = true
        when(userRepository.findByEmail("m@x.com")).thenReturn(Optional.of(manager));
        when(roomService.findById(50L)).thenReturn(Optional.of(existing));
        when(roomService.update(any(Room.class))).thenAnswer(i -> i.getArgument(0));

        mvc.perform(patch("/api/rooms/{id}/status", 50))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.active").value(false));
    }
}

