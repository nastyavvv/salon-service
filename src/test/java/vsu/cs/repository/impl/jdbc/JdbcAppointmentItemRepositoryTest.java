package vsu.cs.repository.impl.jdbc;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import vsu.cs.domain.Appointment;
import vsu.cs.domain.AppointmentItem;
import vsu.cs.domain.AppointmentStatus;
import vsu.cs.domain.Client;
import vsu.cs.domain.Master;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class JdbcAppointmentItemRepositoryTest extends BaseJdbcIntegrationTest {
    private JdbcAppointmentItemRepository repository;
    private JdbcAppointmentRepository appointmentRepository;
    private Appointment appointment;

    @BeforeEach
    void setUp() {
        super.cleanDatabase();
        this.repository = new JdbcAppointmentItemRepository(dataSource);
        this.appointmentRepository = new JdbcAppointmentRepository(dataSource);

        Client client = new JdbcClientRepository(dataSource).save(new Client("Иван", "+7999", ""));
        Master master = new JdbcMasterRepository(dataSource).save(new Master("Анна", "парикмахер", 5));
        this.appointment = appointmentRepository.save(new Appointment(
                client.getId(), master.getId(), AppointmentStatus.PLANNED, LocalDateTime.now(), 0.0));
    }

    @Test
    void saveAndFindById() {
        AppointmentItem item = repository.save(new AppointmentItem(
                appointment.getId(), "Стрижка", 1500.0, 1));

        assertNotNull(item.getId());
        AppointmentItem loaded = repository.findById(item.getId()).orElseThrow();
        assertEquals(appointment.getId(), loaded.getAppointmentId());
        assertEquals("Стрижка", loaded.getDescription());
        assertEquals(1500.0, loaded.getPrice(), 0.001);
        assertEquals(1, loaded.getQuantity());
    }

    @Test
    void save_recalculatesAppointmentTotal() {
        repository.save(new AppointmentItem(appointment.getId(), "Стрижка", 1500.0, 1));
        repository.save(new AppointmentItem(appointment.getId(), "Укладка", 500.0, 2));

        Appointment updated = appointmentRepository.findById(appointment.getId()).orElseThrow();
        assertEquals(2500.0, updated.getTotalPrice(), 0.001);
    }

    @Test
    void update_recalculatesAppointmentTotal() {
        AppointmentItem item = repository.save(new AppointmentItem(
                appointment.getId(), "Стрижка", 1500.0, 1));

        item.setPrice(2000.0);
        item.setQuantity(2);
        repository.save(item);

        assertEquals(4000.0, appointmentRepository.findById(appointment.getId())
                .orElseThrow().getTotalPrice(), 0.001);
    }

    @Test
    void deleteById_recalculatesAppointmentTotal() {
        AppointmentItem first = repository.save(new AppointmentItem(
                appointment.getId(), "Стрижка", 1500.0, 1));
        repository.save(new AppointmentItem(appointment.getId(), "Укладка", 500.0, 1));

        assertTrue(repository.deleteById(first.getId()));

        assertEquals(500.0, appointmentRepository.findById(appointment.getId())
                .orElseThrow().getTotalPrice(), 0.001);
    }

    @Test
    void findByAppointmentId_returnsItemsOfAppointment() {
        repository.save(new AppointmentItem(appointment.getId(), "Стрижка", 1000.0, 1));
        repository.save(new AppointmentItem(appointment.getId(), "Укладка", 500.0, 1));

        List<AppointmentItem> items = repository.findByAppointmentId(appointment.getId());
        assertEquals(2, items.size());
    }

    @Test
    void deleteByAppointmentId_removesAllItsItems() {
        repository.save(new AppointmentItem(appointment.getId(), "Стрижка", 1000.0, 1));
        repository.save(new AppointmentItem(appointment.getId(), "Укладка", 500.0, 1));

        assertTrue(repository.deleteByAppointmentId(appointment.getId()));
        assertTrue(repository.findByAppointmentId(appointment.getId()).isEmpty());
        assertFalse(repository.deleteByAppointmentId(appointment.getId()));
    }
}
