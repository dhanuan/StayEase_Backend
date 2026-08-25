package com.hotel.stayease.service;

import com.hotel.stayease.model.Hotel;
import com.hotel.stayease.model.Room;
import com.hotel.stayease.repository.HotelRepository;
import com.hotel.stayease.repository.RoomRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RoomServiceTest {

    @Mock RoomRepository roomRepository;
    @Mock HotelRepository hotelRepository;
    @InjectMocks RoomService roomService;

    @Test
    void createRoom_success_setsHotelAndSaves() {
        Hotel h = new Hotel();
        h.setId(3L);
        Room r = new Room();
        when(hotelRepository.findById(3L)).thenReturn(Optional.of(h));
        when(roomRepository.save(any(Room.class))).thenAnswer(i -> i.getArgument(0));

        Room saved = roomService.createRoom(3L, r);

        ArgumentCaptor<Room> cap = ArgumentCaptor.forClass(Room.class);
        verify(roomRepository).save(cap.capture());
        assertSame(h, cap.getValue().getHotel());
        assertSame(r, saved);
    }

    @Test
    void createRoom_hotelNotFound_throws() {
        when(hotelRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(NoSuchElementException.class,
                () -> roomService.createRoom(99L, new Room()));
        verify(roomRepository, never()).save(any());
    }

    @Test
    void findById_delegates() {
        Room r = new Room();
        when(roomRepository.findById(1L)).thenReturn(Optional.of(r));
        assertTrue(roomService.findById(1L).isPresent());
    }

    @Test
    void update_delegates() {
        Room r = new Room();
        when(roomRepository.save(r)).thenReturn(r);
        assertSame(r, roomService.update(r));
    }

    @Test
    void delete_delegates() {
        roomService.delete(7L);
        verify(roomRepository).deleteById(7L);
    }

    @Test
    void findByHotelId_delegates() {
        when(roomRepository.findByHotelId(4L)).thenReturn(List.of(new Room(), new Room(), new Room()));
        assertEquals(3, roomService.findByHotelId(4L).size());
    }
}

