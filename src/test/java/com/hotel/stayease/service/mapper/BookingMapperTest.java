package com.hotel.stayease.service.mapper;

import com.hotel.stayease.dto.BookingDto;
import com.hotel.stayease.model.Booking;
import com.hotel.stayease.model.Hotel;
import com.hotel.stayease.model.Room;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class BookingMapperTest {

    @Test
    void toDto_fullBooking_mapsAllFields() {
        Hotel h = new Hotel();
        h.setId(100L);
        h.setName("Grand");
        Room r = new Room();
        r.setId(50L);
        r.setHotel(h);
        Booking b = new Booking();
        b.setId(1L);
        b.setBookingRef("REF-1");
        b.setRoom(r);
        b.setCheckInDate(LocalDate.of(2026, 1, 1));
        b.setCheckOutDate(LocalDate.of(2026, 1, 3));
        b.setTotalPrice(BigDecimal.valueOf(500));
        b.setStatus("CONFIRMED");

        BookingDto d = BookingMapper.toDto(b);
        assertEquals(1L, d.getId());
        assertEquals("REF-1", d.getBookingRef());
        assertEquals(50L, d.getRoomId());
        assertEquals(100L, d.getHotelId());
        assertEquals("Grand", d.getHotelName());
        assertEquals(LocalDate.of(2026, 1, 1), d.getCheckInDate());
        assertEquals(LocalDate.of(2026, 1, 3), d.getCheckOutDate());
        assertEquals(BigDecimal.valueOf(500), d.getTotalPrice());
        assertEquals("CONFIRMED", d.getStatus());
    }

    @Test
    void toDto_nullRoom_skipsRoomAndHotelFields() {
        Booking b = new Booking();
        b.setId(2L);
        BookingDto d = BookingMapper.toDto(b);
        assertEquals(2L, d.getId());
        assertNull(d.getRoomId());
        assertNull(d.getHotelId());
        assertNull(d.getHotelName());
    }

    @Test
    void toDto_roomWithoutHotel_setsRoomIdOnly() {
        Room r = new Room();
        r.setId(9L);
        Booking b = new Booking();
        b.setRoom(r);
        BookingDto d = BookingMapper.toDto(b);
        assertEquals(9L, d.getRoomId());
        assertNull(d.getHotelId());
        assertNull(d.getHotelName());
    }
}

