package com.hotel.stayease.service;

import com.hotel.stayease.model.Hotel;
import com.hotel.stayease.model.Room;
import com.hotel.stayease.repository.HotelRepository;
import com.hotel.stayease.repository.RoomRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class HotelServiceTest {

    @Mock HotelRepository hotelRepository;
    @Mock RoomRepository roomRepository;
    @InjectMocks HotelService hotelService;

    @Test
    void findByCity_delegates() {
        Hotel h = new Hotel();
        when(hotelRepository.findByCityIgnoreCase("Pune")).thenReturn(List.of(h));
        assertEquals(1, hotelService.findByCity("Pune").size());
    }

    @Test
    void findByManagerId_delegates() {
        when(hotelRepository.findByManagerId(7L)).thenReturn(List.of(new Hotel(), new Hotel()));
        assertEquals(2, hotelService.findByManagerId(7L).size());
    }

    @Test
    void findAll_delegates() {
        when(hotelRepository.findAll()).thenReturn(List.of(new Hotel()));
        assertEquals(1, hotelService.findAll().size());
    }

    @Test
    void findById_present() {
        Hotel h = new Hotel();
        when(hotelRepository.findById(1L)).thenReturn(Optional.of(h));
        assertTrue(hotelService.findById(1L).isPresent());
    }

    @Test
    void findById_empty() {
        when(hotelRepository.findById(99L)).thenReturn(Optional.empty());
        assertTrue(hotelService.findById(99L).isEmpty());
    }

    @Test
    void save_delegates() {
        Hotel h = new Hotel();
        when(hotelRepository.save(h)).thenReturn(h);
        assertSame(h, hotelService.save(h));
    }

    @Test
    void delete_delegates() {
        hotelService.delete(42L);
        verify(hotelRepository).deleteById(42L);
    }

    @Test
    void findAvailableRooms_delegatesWithParams() {
        LocalDate in = LocalDate.of(2026, 1, 1);
        LocalDate out = LocalDate.of(2026, 1, 5);
        when(roomRepository.findAvailableRooms(3L, in, out)).thenReturn(List.of(new Room()));
        List<Room> rooms = hotelService.findAvailableRooms(3L, in, out);
        assertEquals(1, rooms.size());
        verify(roomRepository).findAvailableRooms(3L, in, out);
    }
}

