package com.hotel.stayease.repository;

import com.hotel.stayease.model.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
class UserRepositoryTest {

    @Autowired UserRepository userRepository;

    private User create(String name, String email, String role) {
        User u = new User();
        u.setName(name);
        u.setEmail(email);
        u.setPassword("PW");
        u.setRole(role);
        return userRepository.save(u);
    }

    @Test
    void findByEmail_returnsUser() {
        create("Alice", "alice@x.com", "GUEST");
        Optional<User> found = userRepository.findByEmail("alice@x.com");
        assertTrue(found.isPresent());
        assertEquals("Alice", found.get().getName());
    }

    @Test
    void findByEmail_missing_returnsEmpty() {
        assertTrue(userRepository.findByEmail("no@x.com").isEmpty());
    }

    @Test
    void findByEmailIgnoreCaseAndRole_matches() {
        create("Bob", "bob@x.com", "MANAGER");
        Optional<User> found = userRepository.findByEmailIgnoreCaseAndRole("BOB@X.COM", "MANAGER");
        assertTrue(found.isPresent());
    }

    @Test
    void findByEmailIgnoreCaseAndRole_wrongRole_returnsEmpty() {
        create("Cara", "cara@x.com", "GUEST");
        assertTrue(userRepository.findByEmailIgnoreCaseAndRole("cara@x.com", "MANAGER").isEmpty());
    }

    @Test
    void findByRole_returnsFiltered() {
        create("Dave", "d@x.com", "MANAGER");
        create("Eve", "e@x.com", "MANAGER");
        create("Fay", "f@x.com", "GUEST");
        List<User> managers = userRepository.findByRole("MANAGER");
        assertEquals(2, managers.size());
    }
}

