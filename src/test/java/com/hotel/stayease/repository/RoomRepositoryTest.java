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
class RoomRepositoryTest {

    @Autowired RoomRepository roomRepository;
    @Autowired HotelRepository hotelRepository;
    @Autowired BookingRepository bookingRepository;
    @Autowired UserRepository userRepository;

    private Hotel hotel;
    private Room activeRoomA;
    private Room activeRoomB;
    private Room inactiveRoom;
    private User user;

    @BeforeEach
    void seed() {
        hotel = new Hotel();
        hotel.setName("H1");
        hotel.setCity("City");
        hotel.setManagerId(1L);
        hotel.setStarRating(4);
        hotel = hotelRepository.save(hotel);

        activeRoomA = saveRoom("A", true);
        activeRoomB = saveRoom("B", true);
        inactiveRoom = saveRoom("C", false);

        user = new User();
        user.setName("U");
        user.setEmail("u@x.com");
        user.setPassword("PW");
        user.setRole("GUEST");
        user = userRepository.save(user);
    }

    private Room saveRoom(String num, boolean active) {
        Room r = new Room();
        r.setHotel(hotel);
        r.setRoomNumber(num);
        r.setRoomType("SINGLE");
        r.setPricePerNight(BigDecimal.valueOf(100));
        r.setMaxOccupancy(2);
        r.setActive(active);
        return roomRepository.save(r);
    }

    private Booking saveBooking(Room room, LocalDate in, LocalDate out, String status) {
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
    void findByHotelId_returnsAll() {
        List<Room> rooms = roomRepository.findByHotelId(hotel.getId());
        assertEquals(3, rooms.size());
    }

    @Test
    void findAvailableRooms_excludesInactive() {
        List<Room> rooms = roomRepository.findAvailableRooms(hotel.getId(),
                LocalDate.of(2026, 1, 1), LocalDate.of(2026, 1, 5));
        assertEquals(2, rooms.size());
        assertTrue(rooms.stream().noneMatch(r -> r.getId().equals(inactiveRoom.getId())));
    }

    @Test
    void findAvailableRooms_excludesBookedOverlap() {
        saveBooking(activeRoomA, LocalDate.of(2026, 1, 2), LocalDate.of(2026, 1, 4), "CONFIRMED");
        List<Room> rooms = roomRepository.findAvailableRooms(hotel.getId(),
                LocalDate.of(2026, 1, 1), LocalDate.of(2026, 1, 5));
        assertEquals(1, rooms.size());
        assertEquals(activeRoomB.getId(), rooms.get(0).getId());
    }

    @Test
    void findAvailableRooms_ignoresCancelledBookings() {
        saveBooking(activeRoomA, LocalDate.of(2026, 1, 2), LocalDate.of(2026, 1, 4), "CANCELLED");
        List<Room> rooms = roomRepository.findAvailableRooms(hotel.getId(),
                LocalDate.of(2026, 1, 1), LocalDate.of(2026, 1, 5));
        assertEquals(2, rooms.size());
    }

    @Test
    void findAvailableRooms_bookingBeforeRange_notExcluded() {
        saveBooking(activeRoomA, LocalDate.of(2025, 12, 1), LocalDate.of(2025, 12, 5), "CONFIRMED");
        List<Room> rooms = roomRepository.findAvailableRooms(hotel.getId(),
                LocalDate.of(2026, 1, 1), LocalDate.of(2026, 1, 5));
        assertEquals(2, rooms.size());
    }
}

