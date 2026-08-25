package com.hotel.stayease.service;

import com.hotel.stayease.model.Booking;
import com.hotel.stayease.model.Room;
import com.hotel.stayease.model.User;
import com.hotel.stayease.repository.BookingRepository;
import com.hotel.stayease.repository.RoomRepository;
import com.hotel.stayease.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookingServiceTest {

    @Mock BookingRepository bookingRepository;
    @Mock RoomRepository roomRepository;
    @Mock UserRepository userRepository;
    @InjectMocks BookingService bookingService;

    private User user() {
        User u = new User();
        u.setId(1L);
        u.setEmail("guest@x.com");
        return u;
    }

    private Room room() {
        Room r = new Room();
        r.setId(10L);
        r.setPricePerNight(BigDecimal.valueOf(100));
        return r;
    }

    @Test
    void createBooking_success_persistsAndCalculatesTotal() {
        LocalDate in = LocalDate.now().plusDays(1);
        LocalDate out = in.plusDays(3);

        when(userRepository.findByEmail("guest@x.com")).thenReturn(Optional.of(user()));
        when(roomRepository.findById(10L)).thenReturn(Optional.of(room()));
        when(bookingRepository.findOverlappingBookings(any(Room.class), any(), any()))
                .thenReturn(Collections.emptyList());
        when(bookingRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        Booking b = bookingService.createBooking("guest@x.com", 10L, in, out);

        assertNotNull(b);
        assertEquals(BigDecimal.valueOf(300), b.getTotalPrice());
        assertEquals("CONFIRMED", b.getStatus());
        assertEquals(in, b.getCheckInDate());
        assertEquals(out, b.getCheckOutDate());

        ArgumentCaptor<Booking> captor = ArgumentCaptor.forClass(Booking.class);
        verify(bookingRepository).save(captor.capture());
        assertSame(b, captor.getValue());
    }

    @Test
    void createBooking_overlap_throwsRuntime() {
        LocalDate in = LocalDate.now().plusDays(1);
        LocalDate out = in.plusDays(2);

        when(userRepository.findByEmail("guest@x.com")).thenReturn(Optional.of(user()));
        when(roomRepository.findById(10L)).thenReturn(Optional.of(room()));
        when(bookingRepository.findOverlappingBookings(any(Room.class), any(), any()))
                .thenReturn(List.of(new Booking()));

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> bookingService.createBooking("guest@x.com", 10L, in, out));
        assertTrue(ex.getMessage().contains("not available"));
        verify(bookingRepository, never()).save(any());
    }

    @Test
    void createBooking_userNotFound_throws() {
        when(userRepository.findByEmail("missing@x.com")).thenReturn(Optional.empty());
        assertThrows(NoSuchElementException.class,
                () -> bookingService.createBooking("missing@x.com", 10L, LocalDate.now(), LocalDate.now().plusDays(1)));
    }

    @Test
    void createBooking_roomNotFound_throws() {
        when(userRepository.findByEmail("guest@x.com")).thenReturn(Optional.of(user()));
        when(roomRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(NoSuchElementException.class,
                () -> bookingService.createBooking("guest@x.com", 99L, LocalDate.now(), LocalDate.now().plusDays(1)));
    }

    @Test
    void createBooking_oneNightTotal() {
        LocalDate in = LocalDate.now().plusDays(1);
        LocalDate out = in.plusDays(1);
        when(userRepository.findByEmail("guest@x.com")).thenReturn(Optional.of(user()));
        when(roomRepository.findById(10L)).thenReturn(Optional.of(room()));
        when(bookingRepository.findOverlappingBookings(any(), any(), any())).thenReturn(List.of());
        when(bookingRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        Booking b = bookingService.createBooking("guest@x.com", 10L, in, out);
        assertEquals(BigDecimal.valueOf(100), b.getTotalPrice());
    }

    @Test
    void getBookingsForUser_returnsList() {
        User u = user();
        when(userRepository.findByEmail("guest@x.com")).thenReturn(Optional.of(u));
        when(bookingRepository.findByUser(u)).thenReturn(List.of(new Booking(), new Booking()));

        List<Booking> list = bookingService.getBookingsForUser("guest@x.com");
        assertEquals(2, list.size());
    }

    @Test
    void getBookingsForUser_userNotFound_throws() {
        when(userRepository.findByEmail("nope@x.com")).thenReturn(Optional.empty());
        assertThrows(NoSuchElementException.class,
                () -> bookingService.getBookingsForUser("nope@x.com"));
    }

    @Test
    void cancelBooking_byOwner_setsStatusCancelled() {
        User owner = user();
        Booking b = new Booking();
        b.setId(5L);
        b.setUser(owner);
        b.setStatus("CONFIRMED");
        when(bookingRepository.findById(5L)).thenReturn(Optional.of(b));

        bookingService.cancelBooking(5L, "guest@x.com");

        assertEquals("CANCELLED", b.getStatus());
        verify(bookingRepository).save(b);
    }

    @Test
    void cancelBooking_notOwner_throws() {
        User owner = user();
        Booking b = new Booking();
        b.setId(5L);
        b.setUser(owner);
        when(bookingRepository.findById(5L)).thenReturn(Optional.of(b));

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> bookingService.cancelBooking(5L, "other@x.com"));
        assertTrue(ex.getMessage().contains("Not authorized"));
        verify(bookingRepository, never()).save(any());
    }

    @Test
    void cancelBooking_notFound_throws() {
        when(bookingRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(NoSuchElementException.class,
                () -> bookingService.cancelBooking(99L, "anyone@x.com"));
    }
}
