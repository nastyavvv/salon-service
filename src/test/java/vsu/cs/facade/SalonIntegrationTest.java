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

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SalonIntegrationTest {

    private AppContainer container;

    @BeforeEach
    void setUp() {
        container = AppFactory.createInMemory();
    }

    @Test
    void fullFlow_createClientMasterAppointmentItems_changeStatus() {
        Client client = container.clientFacade.create("Иван", "+7999", "ivan@mail.ru");
        assertNotNull(client.getId());

        Master master = container.masterFacade.create("Анна", "парикмахер", 6);
        assertNotNull(master.getId());

        Appointment appointment = container.appointmentFacade.create(client.getId(), master.getId());
        assertEquals(AppointmentStatus.PLANNED, appointment.getStatus());
        assertEquals(0.0, appointment.getTotalPrice());

        container.appointmentFacade.addItem(appointment.getId(), "Стрижка", 1500.0, 1);
        container.appointmentFacade.addItem(appointment.getId(), "Укладка", 500.0, 2);

        List<AppointmentItem> items = container.appointmentFacade.getItems(appointment.getId());
        assertEquals(2, items.size());
        assertEquals(2500.0, container.appointmentFacade.get(appointment.getId()).getTotalPrice(), 0.001);

        container.appointmentFacade.changeStatus(appointment.getId(), AppointmentStatus.IN_PROGRESS);
        container.appointmentFacade.changeStatus(appointment.getId(), AppointmentStatus.DONE);
        assertEquals(AppointmentStatus.DONE,
                container.appointmentFacade.get(appointment.getId()).getStatus());
    }

    @Test
    void deleteClient_cascadesAppointmentsAndItems() {
        Client client = container.clientFacade.create("Иван", "+7999", "");
        Master master = container.masterFacade.create("Анна", "парикмахер", 3);
        Appointment appointment = container.appointmentFacade.create(client.getId(), master.getId());
        container.appointmentFacade.addItem(appointment.getId(), "Стрижка", 100.0, 1);

        container.clientFacade.delete(client.getId());

        assertThrows(EntityNotFoundException.class, () -> container.clientFacade.get(client.getId()));
        assertThrows(EntityNotFoundException.class,
                () -> container.appointmentFacade.get(appointment.getId()));
    }

    @Test
    void deleteMaster_cascadesAppointments() {
        Client client = container.clientFacade.create("Иван", "+7999", "");
        Master master = container.masterFacade.create("Анна", "парикмахер", 3);
        Appointment appointment = container.appointmentFacade.create(client.getId(), master.getId());

        container.masterFacade.delete(master.getId());

        assertThrows(EntityNotFoundException.class, () -> container.masterFacade.get(master.getId()));
        assertThrows(EntityNotFoundException.class,
                () -> container.appointmentFacade.get(appointment.getId()));
    }
}
