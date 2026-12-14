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

public class JdbcAppointmentRepositoryTest extends BaseJdbcIntegrationTest {
    private JdbcAppointmentRepository repository;
    private JdbcClientRepository clientRepository;
    private JdbcMasterRepository masterRepository;
    private Client client;
    private Master master;

    @BeforeEach
    void setUp() {
        super.cleanDatabase();
        this.repository = new JdbcAppointmentRepository(dataSource);
        this.clientRepository = new JdbcClientRepository(dataSource);
        this.masterRepository = new JdbcMasterRepository(dataSource);
        this.client = clientRepository.save(new Client("Иван", "+7999", "ivan@mail.ru"));
        this.master = masterRepository.save(new Master("Анна", "парикмахер", 5));
    }

    @Test
    void saveAndFindById() {
        LocalDateTime createdAt = LocalDateTime.now().withNano(0);
        Appointment appointment = repository.save(new Appointment(
                client.getId(), master.getId(), AppointmentStatus.PLANNED, createdAt, 0.0));

        assertNotNull(appointment.getId());
        Appointment loaded = repository.findById(appointment.getId()).orElseThrow();
        assertEquals(client.getId(), loaded.getClientId());
        assertEquals(master.getId(), loaded.getMasterId());
        assertEquals(AppointmentStatus.PLANNED, loaded.getStatus());
        assertEquals(createdAt, loaded.getCreatedAt());
        assertEquals(0.0, loaded.getTotalPrice());
    }

    @Test
    void update() {
        Appointment appointment = repository.save(new Appointment(
                client.getId(), master.getId(), AppointmentStatus.PLANNED, LocalDateTime.now(), 0.0));
        appointment.setStatus(AppointmentStatus.IN_PROGRESS);
        appointment.setTotalPrice(2500.0);

        repository.save(appointment);

        Appointment loaded = repository.findById(appointment.getId()).orElseThrow();
        assertEquals(AppointmentStatus.IN_PROGRESS, loaded.getStatus());
        assertEquals(2500.0, loaded.getTotalPrice(), 0.001);
    }

    @Test
    void findByClientId_returnsOnlyClientAppointments() {
        repository.save(new Appointment(client.getId(), master.getId(),
                AppointmentStatus.PLANNED, LocalDateTime.now(), 0.0));
        repository.save(new Appointment(client.getId(), master.getId(),
                AppointmentStatus.PLANNED, LocalDateTime.now(), 0.0));
        Client other = clientRepository.save(new Client("Пётр", "+7888", ""));
        repository.save(new Appointment(other.getId(), master.getId(),
                AppointmentStatus.PLANNED, LocalDateTime.now(), 0.0));

        List<Appointment> appointments = repository.findByClientId(client.getId());
        assertEquals(2, appointments.size());
    }

    @Test
    void findByMasterId_returnsOnlyMasterAppointments() {
        repository.save(new Appointment(client.getId(), master.getId(),
                AppointmentStatus.PLANNED, LocalDateTime.now(), 0.0));

        assertEquals(1, repository.findByMasterId(master.getId()).size());
    }

    @Test
    void findByStatus_filtersByStatus() {
        repository.save(new Appointment(client.getId(), master.getId(),
                AppointmentStatus.PLANNED, LocalDateTime.now(), 0.0));
        repository.save(new Appointment(client.getId(), master.getId(),
                AppointmentStatus.DONE, LocalDateTime.now(), 0.0));

        assertEquals(1, repository.findByStatus(AppointmentStatus.PLANNED).size());
        assertEquals(1, repository.findByStatus(AppointmentStatus.DONE).size());
        assertTrue(repository.findByStatus(AppointmentStatus.CANCELLED).isEmpty());
    }

    @Test
    void deleteById() {
        Appointment appointment = repository.save(new Appointment(
                client.getId(), master.getId(), AppointmentStatus.PLANNED, LocalDateTime.now(), 0.0));

        assertTrue(repository.deleteById(appointment.getId()));
        assertFalse(repository.existsById(appointment.getId()));
        assertFalse(repository.deleteById(appointment.getId()));
    }
}
