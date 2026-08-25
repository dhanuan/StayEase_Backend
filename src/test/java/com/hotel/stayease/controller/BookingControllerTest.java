package com.hotel.stayease.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import com.hotel.stayease.dto.BookingRequest;
import com.hotel.stayease.model.Booking;
import com.hotel.stayease.model.Hotel;
import com.hotel.stayease.model.Room;
import com.hotel.stayease.security.JwtFilter;
import com.hotel.stayease.security.SecurityConfig;
import com.hotel.stayease.service.BookingService;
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
import java.time.LocalDate;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = BookingController.class,
        excludeFilters = @ComponentScan.Filter(type = FilterType.ASSIGNABLE_TYPE,
                classes = {SecurityConfig.class, JwtFilter.class}))
@AutoConfigureMockMvc(addFilters = false)
class BookingControllerTest {

    @Autowired MockMvc mvc;
    ObjectMapper mapper = new ObjectMapper().registerModule(new JavaTimeModule());
    @MockitoBean BookingService bookingService;

    @BeforeEach
    void setAuth() {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("guest@x.com", null, List.of()));
    }

    @AfterEach
    void clear() { SecurityContextHolder.clearContext(); }

    private Booking sampleBooking() {
        Hotel h = new Hotel(); h.setId(1L); h.setName("H");
        Room r = new Room(); r.setId(10L); r.setHotel(h);
        Booking b = new Booking();
        b.setId(100L);
        b.setRoom(r);
        b.setCheckInDate(LocalDate.now().plusDays(1));
        b.setCheckOutDate(LocalDate.now().plusDays(3));
        b.setTotalPrice(BigDecimal.valueOf(200));
        b.setStatus("CONFIRMED");
        return b;
    }

    @Test
    void createBooking_success_returns201WithDto() throws Exception {
        BookingRequest req = new BookingRequest();
        req.setRoomId(10L);
        req.setCheckInDate(LocalDate.now().plusDays(1));
        req.setCheckOutDate(LocalDate.now().plusDays(3));

        when(bookingService.createBooking(eq("guest@x.com"), eq(10L), any(), any()))
                .thenReturn(sampleBooking());

        mvc.perform(post("/api/bookings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(100))
                .andExpect(jsonPath("$.roomId").value(10))
                .andExpect(jsonPath("$.hotelId").value(1))
                .andExpect(jsonPath("$.status").value("CONFIRMED"));
    }

    @Test
    void createBooking_pastDate_returns400() throws Exception {
        BookingRequest req = new BookingRequest();
        req.setRoomId(10L);
        req.setCheckInDate(LocalDate.now().minusDays(2));
        req.setCheckOutDate(LocalDate.now().plusDays(1));

        mvc.perform(post("/api/bookings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(req)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createBooking_missingFields_returns400() throws Exception {
        mvc.perform(post("/api/bookings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void myBookings_returnsList() throws Exception {
        when(bookingService.getBookingsForUser("guest@x.com"))
                .thenReturn(List.of(sampleBooking()));

        mvc.perform(get("/api/bookings/mine"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(100));
    }

    @Test
    void cancel_success_returnsOk() throws Exception {
        mvc.perform(put("/api/bookings/{id}/cancel", 5L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Booking cancelled"))
                .andExpect(jsonPath("$.id").value(5));
        verify(bookingService).cancelBooking(5L, "guest@x.com");
    }
}

