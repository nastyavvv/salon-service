package vsu.cs.repository.impl.jdbc;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import vsu.cs.domain.Appointment;
import vsu.cs.domain.AppointmentStatus;
import vsu.cs.domain.Client;
import vsu.cs.domain.Master;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class JdbcClientRepositoryTest extends BaseJdbcIntegrationTest {
    private JdbcClientRepository repository;
    private JdbcMasterRepository masterRepository;
    private JdbcAppointmentRepository appointmentRepository;

    @BeforeEach
    void setUp() {
        super.cleanDatabase();
        this.repository = new JdbcClientRepository(dataSource);
        this.masterRepository = new JdbcMasterRepository(dataSource);
        this.appointmentRepository = new JdbcAppointmentRepository(dataSource);
    }

    @Test
    void saveAndFindById() {
        Client client = new Client("Иван", "+7999", "ivan@mail.ru");
        repository.save(client);

        assertNotNull(client.getId());
        Optional<Client> loaded = repository.findById(client.getId());
        assertTrue(loaded.isPresent());
        assertEquals("Иван", loaded.get().getFullName());
        assertEquals("+7999", loaded.get().getPhone());
        assertEquals("ivan@mail.ru", loaded.get().getEmail());
    }

    @Test
    void update() {
        Client client = new Client("Иван", "+7999", "ivan@mail.ru");
        repository.save(client);

        client.setFullName("Пётр");
        client.setPhone("+2");
        repository.save(client);

        Client loaded = repository.findById(client.getId()).orElseThrow();
        assertEquals("Пётр", loaded.getFullName());
        assertEquals("+2", loaded.getPhone());
    }

    @Test
    void findAll() {
        repository.save(new Client("Иван", "+1", "a@a"));
        repository.save(new Client("Пётр", "+2", "b@b"));

        List<Client> clients = repository.findAll();
        assertEquals(2, clients.size());
    }

    @Test
    void existsById() {
        Client client = repository.save(new Client("Иван", "+7999", "ivan@mail.ru"));

        assertTrue(repository.existsById(client.getId()));
        assertFalse(repository.existsById(999L));
    }

    @Test
    void deleteById() {
        Client client = repository.save(new Client("Иван", "+7999", "ivan@mail.ru"));

        assertTrue(repository.deleteById(client.getId()));
        assertFalse(repository.findById(client.getId()).isPresent());
        assertFalse(repository.deleteById(client.getId()));
    }

    @Test
    void deleteById_cascadesAppointments() {
        Client client = repository.save(new Client("Иван", "+7999", "ivan@mail.ru"));
        Master master = masterRepository.save(new Master("Анна", "парикмахер", 5));
        appointmentRepository.save(new Appointment(client.getId(), master.getId(),
                AppointmentStatus.PLANNED, LocalDateTime.now(), 0.0));

        assertFalse(appointmentRepository.findByClientId(client.getId()).isEmpty());

        assertTrue(repository.deleteById(client.getId()));

        assertTrue(appointmentRepository.findByClientId(client.getId()).isEmpty());
    }
}
