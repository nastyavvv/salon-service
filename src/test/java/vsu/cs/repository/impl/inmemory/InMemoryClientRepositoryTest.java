package vsu.cs.repository.impl.inmemory;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import vsu.cs.domain.Client;
import vsu.cs.repository.impl.inmemory.InMemoryClientRepository;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class InMemoryClientRepositoryTest {

    private InMemoryClientRepository repository;

    @BeforeEach
    void setUp() {
        repository = new InMemoryClientRepository();
    }

    @Test
    void save_assignsIdWhenNull() {
        Client client = repository.save(new Client("Иван", "+7999", "ivan@mail.ru"));
        assertNotNull(client.getId());
        assertEquals(1L, client.getId());
    }

    @Test
    void save_keepsIdWhenPresent() {
        Client client = repository.save(new Client(42L, "Иван", "+7999", "ivan@mail.ru"));
        assertEquals(42L, client.getId());
        assertTrue(repository.existsById(42L));
    }

    @Test
    void findById_returnsEmptyForMissing() {
        assertTrue(repository.findById(999L).isEmpty());
    }

    @Test
    void findById_returnsClient() {
        Client saved = repository.save(new Client("Иван", "+7999", "ivan@mail.ru"));
        Optional<Client> found = repository.findById(saved.getId());
        assertTrue(found.isPresent());
        assertEquals("Иван", found.get().getFullName());
    }

    @Test
    void findAll_returnsInInsertionOrder() {
        repository.save(new Client("A", "1", "a@a"));
        repository.save(new Client("B", "2", "b@b"));
        repository.save(new Client("C", "3", "c@c"));

        List<Client> all = repository.findAll();

        assertEquals(3, all.size());
        assertEquals("A", all.get(0).getFullName());
        assertEquals("C", all.get(2).getFullName());
    }

    @Test
    void deleteById_removesClient() {
        Client saved = repository.save(new Client("Иван", "+7999", "ivan@mail.ru"));
        repository.deleteById(saved.getId());
        assertFalse(repository.existsById(saved.getId()));
    }

    @Test
    void update_overwritesExisting() {
        Client saved = repository.save(new Client("Иван", "+7999", "ivan@mail.ru"));
        saved.setFullName("Пётр");
        repository.save(saved);
        assertEquals("Пётр", repository.findById(saved.getId()).orElseThrow().getFullName());
    }
}
