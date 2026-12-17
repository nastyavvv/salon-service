package vsu.cs.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import vsu.cs.AppContainer;
import vsu.cs.AppFactory;
import vsu.cs.domain.Appointment;
import vsu.cs.domain.AppointmentItem;
import vsu.cs.domain.AppointmentStatus;
import vsu.cs.exception.EntityNotFoundException;
import vsu.cs.exception.InvalidStateException;
import vsu.cs.exception.ValidationException;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AppointmentItemServiceTest {

    private AppContainer container;
    private Appointment appointment;

    @BeforeEach
    void setUp() {
        container = AppFactory.createInMemory();
        var client = container.clientFacade.create("Иван", "+7999", "");
        var master = container.masterFacade.create("Анна", "парикмахер", 5);
        appointment = container.appointmentFacade.create(client.getId(), master.getId());
    }

    @Test
    void addItem_recalculatesTotal() {
        container.appointmentFacade.addItem(appointment.getId(), "Стрижка", 1500.0, 1);
        container.appointmentFacade.addItem(appointment.getId(), "Укладка", 500.0, 2);

        List<AppointmentItem> items = container.appointmentFacade.getItems(appointment.getId());

        assertEquals(2, items.size());
        assertEquals(2500.0, container.appointmentFacade.get(appointment.getId()).getTotalPrice(), 0.001);
    }

    @Test
    void removeItem_recalculatesTotal() {
        AppointmentItem first = container.appointmentFacade.addItem(appointment.getId(), "Стрижка", 1500.0, 1);
        container.appointmentFacade.addItem(appointment.getId(), "Укладка", 500.0, 1);

        container.appointmentFacade.removeItem(first.getId());

        assertEquals(500.0, container.appointmentFacade.get(appointment.getId()).getTotalPrice(), 0.001);
    }

    @Test
    void addItem_blankDescription_throws() {
        assertThrows(ValidationException.class,
                () -> container.appointmentFacade.addItem(appointment.getId(), " ", 100.0, 1));
    }

    @Test
    void addItem_negativePrice_throws() {
        assertThrows(ValidationException.class,
                () -> container.appointmentFacade.addItem(appointment.getId(), "Стрижка", -1.0, 1));
    }

    @Test
    void addItem_zeroQuantity_throws() {
        assertThrows(ValidationException.class,
                () -> container.appointmentFacade.addItem(appointment.getId(), "Стрижка", 100.0, 0));
    }

    @Test
    void addItem_toDoneAppointment_throws() {
        container.appointmentFacade.changeStatus(appointment.getId(), AppointmentStatus.IN_PROGRESS);
        container.appointmentFacade.changeStatus(appointment.getId(), AppointmentStatus.DONE);

        assertThrows(InvalidStateException.class,
                () -> container.appointmentFacade.addItem(appointment.getId(), "Стрижка", 100.0, 1));
    }

    @Test
    void removeItem_missing_throws() {
        assertThrows(EntityNotFoundException.class, () -> container.appointmentFacade.removeItem(999L));
    }

    @Test
    void getItems_missingAppointment_throws() {
        assertThrows(EntityNotFoundException.class, () -> container.appointmentFacade.getItems(999L));
    }
}
