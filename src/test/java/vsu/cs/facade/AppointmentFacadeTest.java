package vsu.cs.facade;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import vsu.cs.AppContainer;
import vsu.cs.AppFactory;
import vsu.cs.domain.Appointment;
import vsu.cs.domain.AppointmentItem;
import vsu.cs.domain.AppointmentStatus;
import vsu.cs.domain.Client;
import vsu.cs.domain.Master;
import vsu.cs.exception.EntityNotFoundException;
import vsu.cs.exception.InvalidStateException;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class AppointmentFacadeTest {

    private AppointmentFacade facade;
    private Client client;
    private Master master;

    @BeforeEach
    void setUp() {
        AppContainer container = AppFactory.createInMemory();
        facade = container.appointmentFacade;
        client = container.clientFacade.create("Иван", "+7999", "ivan@mail.ru");
        master = container.masterFacade.create("Анна", "парикмахер", 5);
    }

    @Test
    void createAppointment_plannedStatusAndZeroTotal() {
        Appointment appointment = facade.create(client.getId(), master.getId());

        assertEquals(AppointmentStatus.PLANNED, appointment.getStatus());
        assertEquals(0.0, appointment.getTotalPrice());
    }

    @Test
    void createAppointment_missingClient_throws() {
        assertThrows(EntityNotFoundException.class, () -> facade.create(999L, master.getId()));
    }

    @Test
    void addItems_recalculatesTotal() {
        Appointment appointment = facade.create(client.getId(), master.getId());
        facade.addItem(appointment.getId(), "Стрижка", 1500.0, 1);
        facade.addItem(appointment.getId(), "Укладка", 500.0, 2);

        List<AppointmentItem> items = facade.getItems(appointment.getId());

        assertEquals(2, items.size());
        assertEquals(2500.0, facade.get(appointment.getId()).getTotalPrice(), 0.001);
    }

    @Test
    void addItem_toDoneAppointment_throws() {
        Appointment appointment = facade.create(client.getId(), master.getId());
        facade.changeStatus(appointment.getId(), AppointmentStatus.IN_PROGRESS);
        facade.changeStatus(appointment.getId(), AppointmentStatus.DONE);

        assertThrows(InvalidStateException.class,
                () -> facade.addItem(appointment.getId(), "Стрижка", 100.0, 1));
    }

    @Test
    void changeStatus_allowedTransition() {
        Appointment appointment = facade.create(client.getId(), master.getId());
        facade.changeStatus(appointment.getId(), AppointmentStatus.IN_PROGRESS);
        facade.changeStatus(appointment.getId(), AppointmentStatus.DONE);

        assertEquals(AppointmentStatus.DONE, facade.get(appointment.getId()).getStatus());
    }

    @Test
    void deleteAppointment_removesItems() {
        Appointment appointment = facade.create(client.getId(), master.getId());
        facade.addItem(appointment.getId(), "Стрижка", 100.0, 1);

        facade.delete(appointment.getId());

        assertThrows(EntityNotFoundException.class, () -> facade.get(appointment.getId()));
        assertThrows(EntityNotFoundException.class, () -> facade.getItems(appointment.getId()));
    }
}
