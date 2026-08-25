package com.hotel.stayease.repository;

import com.hotel.stayease.model.Hotel;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
class HotelRepositoryTest {

    @Autowired HotelRepository hotelRepository;

    private Hotel create(String name, String city, Long managerId, int stars) {
        Hotel h = new Hotel();
        h.setName(name);
        h.setCity(city);
        h.setManagerId(managerId);
        h.setStarRating(stars);
        return hotelRepository.save(h);
    }

    @Test
    void findByCityIgnoreCase_matchesRegardlessOfCase() {
        create("Grand", "Mumbai", 1L, 4);
        create("Seaside", "MUMBAI", 2L, 5);
        create("Hilltop", "Pune", 3L, 3);
        List<Hotel> mumbai = hotelRepository.findByCityIgnoreCase("mumbai");
        assertEquals(2, mumbai.size());
    }

    @Test
    void findByCityIgnoreCase_noMatch_returnsEmpty() {
        create("H", "Pune", 1L, 3);
        assertTrue(hotelRepository.findByCityIgnoreCase("Delhi").isEmpty());
    }

    @Test
    void findByManagerId_returnsHotelsForManager() {
        create("A", "X", 10L, 3);
        create("B", "Y", 10L, 4);
        create("C", "Z", 20L, 5);
        List<Hotel> h10 = hotelRepository.findByManagerId(10L);
        assertEquals(2, h10.size());
    }

    @Test
    void findByManagerId_none_returnsEmpty() {
        assertTrue(hotelRepository.findByManagerId(999L).isEmpty());
    }
}

