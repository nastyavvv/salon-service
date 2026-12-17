package vsu.cs.repository.impl.jdbc;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import vsu.cs.domain.Appointment;
import vsu.cs.domain.AppointmentStatus;
import vsu.cs.domain.Client;
import vsu.cs.domain.Master;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class JdbcMasterRepositoryTest extends BaseJdbcIntegrationTest {
    private JdbcMasterRepository repository;
    private JdbcClientRepository clientRepository;
    private JdbcAppointmentRepository appointmentRepository;

    @BeforeEach
    void setUp() {
        super.cleanDatabase();
        this.repository = new JdbcMasterRepository(dataSource);
        this.clientRepository = new JdbcClientRepository(dataSource);
        this.appointmentRepository = new JdbcAppointmentRepository(dataSource);
    }

    @Test
    void saveAndFindById() {
        Master master = new Master("Анна Соколова", "парикмахер", 6);
        repository.save(master);

        assertNotNull(master.getId());
        Master loaded = repository.findById(master.getId()).orElseThrow();
        assertEquals("Анна Соколова", loaded.getFullName());
        assertEquals("парикмахер", loaded.getSpecialization());
        assertEquals(6, loaded.getExperienceYears());
    }

    @Test
    void update() {
        Master master = repository.save(new Master("Анна", "парикмахер", 3));
        master.setSpecialization("колорист");
        master.setExperienceYears(7);
        repository.save(master);

        Master loaded = repository.findById(master.getId()).orElseThrow();
        assertEquals("колорист", loaded.getSpecialization());
        assertEquals(7, loaded.getExperienceYears());
    }

    @Test
    void findAll() {
        repository.save(new Master("Анна", "парикмахер", 3));
        repository.save(new Master("Ирина", "мастер маникюра", 5));

        List<Master> masters = repository.findAll();
        assertEquals(2, masters.size());
    }

    @Test
    void deleteById() {
        Master master = repository.save(new Master("Анна", "парикмахер", 3));

        assertTrue(repository.deleteById(master.getId()));
        assertFalse(repository.existsById(master.getId()));
        assertFalse(repository.deleteById(master.getId()));
    }

    @Test
    void deleteById_cascadesAppointments() {
        Master master = repository.save(new Master("Анна", "парикмахер", 3));
        Client client = clientRepository.save(new Client("Иван", "+7999", ""));
        appointmentRepository.save(new Appointment(client.getId(), master.getId(),
                AppointmentStatus.PLANNED, LocalDateTime.now(), 0.0));

        assertTrue(repository.deleteById(master.getId()));

        assertTrue(appointmentRepository.findByMasterId(master.getId()).isEmpty());
    }
}
