package vsu.cs.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import vsu.cs.domain.Appointment;
import vsu.cs.domain.AppointmentItem;
import vsu.cs.domain.AppointmentStatus;
import vsu.cs.domain.Client;
import vsu.cs.domain.Master;
import vsu.cs.exception.EntityNotFoundException;
import vsu.cs.exception.InvalidStateException;
import vsu.cs.repository.impl.InMemoryAppointmentItemRepository;
import vsu.cs.repository.impl.InMemoryAppointmentRepository;
import vsu.cs.repository.impl.InMemoryClientRepository;
import vsu.cs.repository.impl.InMemoryMasterRepository;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class AppointmentServiceTest {

    private AppointmentService appointmentService;
    private InMemoryAppointmentRepository appointmentRepository;
    private InMemoryAppointmentItemRepository itemRepository;
    private Client client;
    private Master master;

    @BeforeEach
    void setUp() {
        appointmentRepository = new InMemoryAppointmentRepository();
        itemRepository = new InMemoryAppointmentItemRepository();
        InMemoryClientRepository clientRepository = new InMemoryClientRepository();
        InMemoryMasterRepository masterRepository = new InMemoryMasterRepository();

        appointmentService = new AppointmentService(
                appointmentRepository, clientRepository, masterRepository, itemRepository);

        client = clientRepository.save(new Client("Иван", "+7999", "ivan@mail.ru"));
        master = masterRepository.save(new Master("Анна", "парикмахер", 5));
    }

    @Test
    void createAppointment_ok() {
        Appointment appointment = appointmentService.createAppointment(client.getId(), master.getId());

        assertNotNull(appointment.getId());
        assertEquals(client.getId(), appointment.getClientId());
        assertEquals(master.getId(), appointment.getMasterId());
        assertEquals(AppointmentStatus.PLANNED, appointment.getStatus());
        assertEquals(0.0, appointment.getTotalPrice());
    }

    @Test
    void createAppointment_missingClient_throws() {
        assertThrows(EntityNotFoundException.class,
                () -> appointmentService.createAppointment(999L, master.getId()));
    }

    @Test
    void createAppointment_missingMaster_throws() {
        assertThrows(EntityNotFoundException.class,
                () -> appointmentService.createAppointment(client.getId(), 999L));
    }

    @Test
    void getAppointmentsByClient_ok() {
        appointmentService.createAppointment(client.getId(), master.getId());
        appointmentService.createAppointment(client.getId(), master.getId());

        List<Appointment> appointments = appointmentService.getAppointmentsByClient(client.getId());

        assertEquals(2, appointments.size());
    }

    @Test
    void getAppointmentsByClient_missingClient_throws() {
        assertThrows(EntityNotFoundException.class,
                () -> appointmentService.getAppointmentsByClient(999L));
    }

    @Test
    void getAppointmentsByMaster_ok() {
        appointmentService.createAppointment(client.getId(), master.getId());

        assertEquals(1, appointmentService.getAppointmentsByMaster(master.getId()).size());
    }

    @Test
    void getAppointmentsByStatus_ok() {
        Appointment first = appointmentService.createAppointment(client.getId(), master.getId());
        appointmentService.createAppointment(client.getId(), master.getId());
        appointmentService.changeStatus(first.getId(), AppointmentStatus.IN_PROGRESS);

        assertEquals(1, appointmentService.getAppointmentsByStatus(AppointmentStatus.IN_PROGRESS).size());
        assertEquals(1, appointmentService.getAppointmentsByStatus(AppointmentStatus.PLANNED).size());
    }

    @Test
    void changeStatus_allowedTransitions() {
        Appointment appointment = appointmentService.createAppointment(client.getId(), master.getId());

        appointmentService.changeStatus(appointment.getId(), AppointmentStatus.IN_PROGRESS);
        Appointment done = appointmentService.changeStatus(appointment.getId(), AppointmentStatus.DONE);

        assertEquals(AppointmentStatus.DONE, done.getStatus());
    }

    @Test
    void changeStatus_sameStatus_noop() {
        Appointment appointment = appointmentService.createAppointment(client.getId(), master.getId());

        Appointment same = appointmentService.changeStatus(appointment.getId(), AppointmentStatus.PLANNED);

        assertEquals(AppointmentStatus.PLANNED, same.getStatus());
    }

    @Test
    void changeStatus_plannedToDone_throws() {
        Appointment appointment = appointmentService.createAppointment(client.getId(), master.getId());

        assertThrows(InvalidStateException.class,
                () -> appointmentService.changeStatus(appointment.getId(), AppointmentStatus.DONE));
    }

    @Test
    void changeStatus_fromDone_throws() {
        Appointment appointment = appointmentService.createAppointment(client.getId(), master.getId());
        appointmentService.changeStatus(appointment.getId(), AppointmentStatus.IN_PROGRESS);
        appointmentService.changeStatus(appointment.getId(), AppointmentStatus.DONE);

        assertThrows(InvalidStateException.class,
                () -> appointmentService.changeStatus(appointment.getId(), AppointmentStatus.IN_PROGRESS));
    }

    @Test
    void deleteAppointment_cascadesItems() {
        Appointment appointment = appointmentService.createAppointment(client.getId(), master.getId());
        itemRepository.save(new AppointmentItem(appointment.getId(), "Стрижка", 1000, 1));

        appointmentService.deleteAppointment(appointment.getId());

        assertFalse(appointmentRepository.existsById(appointment.getId()));
        assertTrue(itemRepository.findByAppointmentId(appointment.getId()).isEmpty());
    }

    @Test
    void getAppointment_missing_throws() {
        assertThrows(EntityNotFoundException.class, () -> appointmentService.getAppointment(999L));
    }
}
