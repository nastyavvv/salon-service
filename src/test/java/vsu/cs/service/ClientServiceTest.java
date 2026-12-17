package vsu.cs.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import vsu.cs.AppContainer;
import vsu.cs.AppFactory;
import vsu.cs.domain.Appointment;
import vsu.cs.domain.Client;
import vsu.cs.domain.Master;
import vsu.cs.exception.EntityNotFoundException;
import vsu.cs.exception.ValidationException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ClientServiceTest {

    private AppContainer container;

    @BeforeEach
    void setUp() {
        container = AppFactory.createInMemory();
    }

    @Test
    void createClient_ok() {
        Client client = container.clientFacade.create("Иван Петров", "+7999", "ivan@mail.ru");

        assertNotNull(client.getId());
        assertEquals("Иван Петров", client.getFullName());
        assertEquals(1, container.clientFacade.getAll().size());
    }

    @Test
    void createClient_blankName_throws() {
        assertThrows(ValidationException.class,
                () -> container.clientFacade.create("  ", "+7999", ""));
    }

    @Test
    void getClient_missing_throws() {
        assertThrows(EntityNotFoundException.class, () -> container.clientFacade.get(999L));
    }

    @Test
    void deleteClient_missing_throws() {
        assertThrows(EntityNotFoundException.class, () -> container.clientFacade.delete(999L));
    }

    @Test
    void deleteClient_cascadesAppointmentsAndItems() {
        Client client = container.clientFacade.create("Иван", "+7999", "");
        Master master = container.masterFacade.create("Анна", "парикмахер", 3);
        Appointment appointment = container.appointmentFacade.create(client.getId(), master.getId());
        container.appointmentFacade.addItem(appointment.getId(), "Стрижка", 1000.0, 1);

        container.clientFacade.delete(client.getId());

        assertThrows(EntityNotFoundException.class, () -> container.clientFacade.get(client.getId()));
        assertThrows(EntityNotFoundException.class,
                () -> container.appointmentFacade.get(appointment.getId()));
        assertThrows(EntityNotFoundException.class,
                () -> container.appointmentFacade.getItems(appointment.getId()));
    }
}
