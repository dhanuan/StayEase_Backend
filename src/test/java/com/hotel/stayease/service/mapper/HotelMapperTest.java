package com.hotel.stayease.service.mapper;

import com.hotel.stayease.dto.HotelDto;
import com.hotel.stayease.model.Hotel;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class HotelMapperTest {

    @Test
    void toDto_mapsAllFields() {
        Hotel h = new Hotel();
        h.setId(5L);
        h.setName("Sea View");
        h.setCity("Mumbai");
        h.setStarRating(4);
        h.setDescription("Nice");
        h.setCoverImageUrl("http://img");

        HotelDto d = HotelMapper.toDto(h);
        assertEquals(5L, d.getId());
        assertEquals("Sea View", d.getName());
        assertEquals("Mumbai", d.getCity());
        assertEquals(4, d.getStarRating());
        assertEquals("Nice", d.getDescription());
        assertEquals("http://img", d.getCoverImageUrl());
    }
}

