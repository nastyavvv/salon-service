package vsu.cs.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import vsu.cs.AppContainer;
import vsu.cs.AppFactory;
import vsu.cs.domain.Appointment;
import vsu.cs.domain.AppointmentStatus;
import vsu.cs.domain.Client;
import vsu.cs.domain.Master;
import vsu.cs.exception.EntityNotFoundException;
import vsu.cs.exception.InvalidStateException;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AppointmentServiceTest {

    private AppContainer container;
    private Client client;
    private Master master;

    @BeforeEach
    void setUp() {
        container = AppFactory.createInMemory();
        client = container.clientFacade.create("Иван", "+7999", "");
        master = container.masterFacade.create("Анна", "парикмахер", 5);
    }

    @Test
    void createAppointment_ok() {
        Appointment appointment = container.appointmentFacade.create(client.getId(), master.getId());

        assertEquals(AppointmentStatus.PLANNED, appointment.getStatus());
        assertEquals(0.0, appointment.getTotalPrice());
    }

    @Test
    void createAppointment_missingClient_throws() {
        assertThrows(EntityNotFoundException.class,
                () -> container.appointmentFacade.create(999L, master.getId()));
    }

    @Test
    void createAppointment_missingMaster_throws() {
        assertThrows(EntityNotFoundException.class,
                () -> container.appointmentFacade.create(client.getId(), 999L));
    }

    @Test
    void getByClient_returnsOnlyClientAppointments() {
        container.appointmentFacade.create(client.getId(), master.getId());
        container.appointmentFacade.create(client.getId(), master.getId());

        List<Appointment> appointments = container.appointmentFacade.getByClient(client.getId());

        assertEquals(2, appointments.size());
    }

    @Test
    void getByClient_missingClient_throws() {
        assertThrows(EntityNotFoundException.class, () -> container.appointmentFacade.getByClient(999L));
    }

    @Test
    void getByMaster_ok() {
        container.appointmentFacade.create(client.getId(), master.getId());

        assertEquals(1, container.appointmentFacade.getByMaster(master.getId()).size());
    }

    @Test
    void getByStatus_ok() {
        Appointment first = container.appointmentFacade.create(client.getId(), master.getId());
        container.appointmentFacade.create(client.getId(), master.getId());
        container.appointmentFacade.changeStatus(first.getId(), AppointmentStatus.IN_PROGRESS);

        assertEquals(1, container.appointmentFacade.getByStatus(AppointmentStatus.IN_PROGRESS).size());
        assertEquals(1, container.appointmentFacade.getByStatus(AppointmentStatus.PLANNED).size());
    }

    @Test
    void changeStatus_allowedTransitions() {
        Appointment appointment = container.appointmentFacade.create(client.getId(), master.getId());

        container.appointmentFacade.changeStatus(appointment.getId(), AppointmentStatus.IN_PROGRESS);
        Appointment done = container.appointmentFacade.changeStatus(appointment.getId(), AppointmentStatus.DONE);

        assertEquals(AppointmentStatus.DONE, done.getStatus());
    }

    @Test
    void changeStatus_sameStatus_noop() {
        Appointment appointment = container.appointmentFacade.create(client.getId(), master.getId());

        Appointment same = container.appointmentFacade.changeStatus(appointment.getId(), AppointmentStatus.PLANNED);

        assertEquals(AppointmentStatus.PLANNED, same.getStatus());
    }

    @Test
    void changeStatus_plannedToDone_throws() {
        Appointment appointment = container.appointmentFacade.create(client.getId(), master.getId());

        assertThrows(InvalidStateException.class,
                () -> container.appointmentFacade.changeStatus(appointment.getId(), AppointmentStatus.DONE));
    }

    @Test
    void changeStatus_fromDone_throws() {
        Appointment appointment = container.appointmentFacade.create(client.getId(), master.getId());
        container.appointmentFacade.changeStatus(appointment.getId(), AppointmentStatus.IN_PROGRESS);
        container.appointmentFacade.changeStatus(appointment.getId(), AppointmentStatus.DONE);

        assertThrows(InvalidStateException.class,
                () -> container.appointmentFacade.changeStatus(appointment.getId(), AppointmentStatus.IN_PROGRESS));
    }

    @Test
    void deleteAppointment_cascadesItems() {
        Appointment appointment = container.appointmentFacade.create(client.getId(), master.getId());
        container.appointmentFacade.addItem(appointment.getId(), "Стрижка", 1000.0, 1);

        container.appointmentFacade.delete(appointment.getId());

        assertThrows(EntityNotFoundException.class,
                () -> container.appointmentFacade.get(appointment.getId()));
        assertThrows(EntityNotFoundException.class,
                () -> container.appointmentFacade.getItems(appointment.getId()));
    }

    @Test
    void deleteAppointment_missing_throws() {
        assertThrows(EntityNotFoundException.class, () -> container.appointmentFacade.delete(999L));
    }

    @Test
    void getAppointment_missing_throws() {
        assertThrows(EntityNotFoundException.class, () -> container.appointmentFacade.get(999L));
    }
}
