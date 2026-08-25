package com.hotel.stayease.service.mapper;

import com.hotel.stayease.dto.RoomDto;
import com.hotel.stayease.model.Room;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class RoomMapperTest {

    @Test
    void toDto_mapsAllFields_activeTrue() {
        Room r = new Room();
        r.setId(9L);
        r.setRoomNumber("101");
        r.setRoomType("SUITE");
        r.setPricePerNight(BigDecimal.valueOf(250));
        r.setMaxOccupancy(3);
        r.setDescription("Big room");
        r.setImageUrl("http://img");
        r.setActive(true);

        RoomDto d = RoomMapper.toDto(r);
        assertEquals(9L, d.getId());
        assertEquals("101", d.getRoomNumber());
        assertEquals("SUITE", d.getRoomType());
        assertEquals(BigDecimal.valueOf(250), d.getPricePerNight());
        assertEquals(3, d.getMaxOccupancy());
        assertEquals("Big room", d.getDescription());
        assertEquals("http://img", d.getImageUrl());
        assertTrue(d.isActive());
    }

    @Test
    void toDto_inactiveRoom() {
        Room r = new Room();
        r.setActive(false);
        RoomDto d = RoomMapper.toDto(r);
        assertFalse(d.isActive());
    }
}

