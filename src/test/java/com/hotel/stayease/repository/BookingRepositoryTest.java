package com.hotel.stayease.repository;

import com.hotel.stayease.model.Booking;
import com.hotel.stayease.model.Hotel;
import com.hotel.stayease.model.Room;
import com.hotel.stayease.model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
class BookingRepositoryTest {

    @Autowired BookingRepository bookingRepository;
    @Autowired RoomRepository roomRepository;
    @Autowired HotelRepository hotelRepository;
    @Autowired UserRepository userRepository;

    private Room room;
    private User user;

    @BeforeEach
    void seed() {
        Hotel h = new Hotel();
        h.setName("H"); h.setCity("City"); h.setManagerId(1L); h.setStarRating(3);
        h = hotelRepository.save(h);

        room = new Room();
        room.setHotel(h);
        room.setRoomNumber("101");
        room.setRoomType("SINGLE");
        room.setPricePerNight(BigDecimal.valueOf(100));
        room.setMaxOccupancy(2);
        room.setActive(true);
        room = roomRepository.save(room);

        user = new User();
        user.setName("U"); user.setEmail("u@x.com"); user.setPassword("PW"); user.setRole("GUEST");
        user = userRepository.save(user);
    }

    private Booking save(LocalDate in, LocalDate out, String status) {
        Booking b = new Booking();
        b.setRoom(room);
        b.setUser(user);
        b.setCheckInDate(in);
        b.setCheckOutDate(out);
        b.setTotalPrice(BigDecimal.TEN);
        b.setStatus(status);
        return bookingRepository.save(b);
    }

    @Test
    void findByUser_returnsAllBookingsForUser() {
        save(LocalDate.of(2026, 1, 1), LocalDate.of(2026, 1, 2), "CONFIRMED");
        save(LocalDate.of(2026, 2, 1), LocalDate.of(2026, 2, 3), "CONFIRMED");
        assertEquals(2, bookingRepository.findByUser(user).size());
    }

    @Test
    void findOverlappingBookings_detectsOverlap() {
        save(LocalDate.of(2026, 1, 5), LocalDate.of(2026, 1, 10), "CONFIRMED");
        List<Booking> overlaps = bookingRepository.findOverlappingBookings(room,
                LocalDate.of(2026, 1, 8), LocalDate.of(2026, 1, 12));
        assertEquals(1, overlaps.size());
    }

    @Test
    void findOverlappingBookings_noOverlap_returnsEmpty() {
        save(LocalDate.of(2026, 1, 1), LocalDate.of(2026, 1, 5), "CONFIRMED");
        List<Booking> overlaps = bookingRepository.findOverlappingBookings(room,
                LocalDate.of(2026, 1, 5), LocalDate.of(2026, 1, 10));
        assertTrue(overlaps.isEmpty());
    }

    @Test
    void findOverlappingBookings_ignoresCancelled() {
        save(LocalDate.of(2026, 1, 1), LocalDate.of(2026, 1, 10), "CANCELLED");
        List<Booking> overlaps = bookingRepository.findOverlappingBookings(room,
                LocalDate.of(2026, 1, 3), LocalDate.of(2026, 1, 5));
        assertTrue(overlaps.isEmpty());
    }

    @Test
    void findOverlappingBookings_containedRange() {
        save(LocalDate.of(2026, 1, 1), LocalDate.of(2026, 1, 20), "CONFIRMED");
        List<Booking> overlaps = bookingRepository.findOverlappingBookings(room,
                LocalDate.of(2026, 1, 5), LocalDate.of(2026, 1, 10));
        assertEquals(1, overlaps.size());
    }
}

