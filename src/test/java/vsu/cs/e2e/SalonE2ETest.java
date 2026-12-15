package vsu.cs.e2e;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import vsu.cs.AppContainer;
import vsu.cs.AppFactory;
import vsu.cs.domain.Appointment;
import vsu.cs.domain.AppointmentStatus;
import vsu.cs.domain.Client;
import vsu.cs.domain.Master;
import vsu.cs.exception.EntityNotFoundException;
import vsu.cs.repository.impl.jdbc.BaseJdbcIntegrationTest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class SalonE2ETest extends BaseJdbcIntegrationTest {
    private AppContainer container;

    @BeforeEach
    void setUp() {
        super.cleanDatabase();
        this.container = AppFactory.createJdbc(dataSource);
    }

    @Test
    void fullFlow_createClientMasterAppointmentAddItemsAndChangeStatus() {
        Client client = container.clientFacade.create("Иван", "+7999", "ivan@mail.ru");
        assertNotNull(client.getId());

        Master master = container.masterFacade.create("Анна", "парикмахер", 6);
        assertNotNull(master.getId());

        Appointment appointment = container.appointmentFacade.create(client.getId(), master.getId());
        assertEquals(AppointmentStatus.PLANNED, appointment.getStatus());
        assertEquals(0.0, appointment.getTotalPrice());

        container.appointmentFacade.addItem(appointment.getId(), "Стрижка", 1500.0, 1);
        container.appointmentFacade.addItem(appointment.getId(), "Укладка", 500.0, 2);

        Appointment updated = container.appointmentFacade.get(appointment.getId());
        assertEquals(2500.0, updated.getTotalPrice(), 0.001);

        container.appointmentFacade.changeStatus(appointment.getId(), AppointmentStatus.IN_PROGRESS);
        container.appointmentFacade.changeStatus(appointment.getId(), AppointmentStatus.DONE);

        assertEquals(AppointmentStatus.DONE,
                container.appointmentFacade.get(appointment.getId()).getStatus());
    }

    @Test
    void deleteClient_cascadesEverything() {
        Client client = container.clientFacade.create("Иван", "+7999", "ivan@mail.ru");
        Master master = container.masterFacade.create("Анна", "парикмахер", 3);
        Appointment appointment = container.appointmentFacade.create(client.getId(), master.getId());
        container.appointmentFacade.addItem(appointment.getId(), "Стрижка", 1500.0, 1);

        container.clientFacade.delete(client.getId());

        assertThrows(EntityNotFoundException.class, () -> container.clientFacade.get(client.getId()));
        assertThrows(EntityNotFoundException.class,
                () -> container.appointmentFacade.get(appointment.getId()));
        assertThrows(EntityNotFoundException.class,
                () -> container.appointmentFacade.getItems(appointment.getId()));
    }

    @Test
    void deleteMaster_cascadesAppointments() {
        Client client = container.clientFacade.create("Иван", "+7999", "ivan@mail.ru");
        Master master = container.masterFacade.create("Анна", "парикмахер", 3);
        Appointment appointment = container.appointmentFacade.create(client.getId(), master.getId());
        container.appointmentFacade.addItem(appointment.getId(), "Стрижка", 1500.0, 1);

        container.masterFacade.delete(master.getId());

        assertThrows(EntityNotFoundException.class, () -> container.masterFacade.get(master.getId()));
        assertThrows(EntityNotFoundException.class,
                () -> container.appointmentFacade.get(appointment.getId()));
    }
}
