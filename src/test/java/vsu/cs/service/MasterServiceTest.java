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

class MasterServiceTest {

    private AppContainer container;

    @BeforeEach
    void setUp() {
        container = AppFactory.createInMemory();
    }

    @Test
    void createMaster_ok() {
        Master master = container.masterFacade.create("Анна Соколова", "парикмахер", 6);

        assertNotNull(master.getId());
        assertEquals("парикмахер", master.getSpecialization());
        assertEquals(6, master.getExperienceYears());
    }

    @Test
    void createMaster_blankSpecialization_throws() {
        assertThrows(ValidationException.class,
                () -> container.masterFacade.create("Анна", " ", 3));
    }

    @Test
    void createMaster_invalidExperience_throws() {
        assertThrows(ValidationException.class,
                () -> container.masterFacade.create("Анна", "парикмахер", -1));
        assertThrows(ValidationException.class,
                () -> container.masterFacade.create("Анна", "парикмахер", 61));
    }

    @Test
    void getMaster_missing_throws() {
        assertThrows(EntityNotFoundException.class, () -> container.masterFacade.get(999L));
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
