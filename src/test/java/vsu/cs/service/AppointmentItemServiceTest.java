package vsu.cs.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import vsu.cs.domain.Appointment;
import vsu.cs.domain.AppointmentItem;
import vsu.cs.domain.AppointmentStatus;
import vsu.cs.exception.EntityNotFoundException;
import vsu.cs.exception.InvalidStateException;
import vsu.cs.exception.ValidationException;
import vsu.cs.repository.impl.InMemoryAppointmentItemRepository;
import vsu.cs.repository.impl.InMemoryAppointmentRepository;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class AppointmentItemServiceTest {

    private AppointmentItemService itemService;
    private InMemoryAppointmentItemRepository itemRepository;
    private InMemoryAppointmentRepository appointmentRepository;
    private Appointment appointment;

    @BeforeEach
    void setUp() {
        itemRepository = new InMemoryAppointmentItemRepository();
        appointmentRepository = new InMemoryAppointmentRepository();
        itemService = new AppointmentItemService(itemRepository, appointmentRepository);

        appointment = appointmentRepository.save(new Appointment(
                1L, 1L, AppointmentStatus.PLANNED, LocalDateTime.now(), 0.0));
    }

    @Test
    void addItem_recalculatesTotal() {
        itemService.addItem(appointment.getId(), "Стрижка", 1500.0, 1);
        itemService.addItem(appointment.getId(), "Укладка", 500.0, 2);

        List<AppointmentItem> items = itemService.getItems(appointment.getId());

        assertEquals(2, items.size());
        assertEquals(2500.0, appointmentRepository.findById(appointment.getId())
                .orElseThrow().getTotalPrice(), 0.001);
    }

    @Test
    void addItem_blankDescription_throws() {
        assertThrows(ValidationException.class,
                () -> itemService.addItem(appointment.getId(), " ", 100.0, 1));
    }

    @Test
    void addItem_negativePrice_throws() {
        assertThrows(ValidationException.class,
                () -> itemService.addItem(appointment.getId(), "Стрижка", -1.0, 1));
    }

    @Test
    void addItem_zeroQuantity_throws() {
        assertThrows(ValidationException.class,
                () -> itemService.addItem(appointment.getId(), "Стрижка", 100.0, 0));
    }

    @Test
    void addItem_toDoneAppointment_throws() {
        appointmentRepository.save(appointment);
        appointment.setStatus(AppointmentStatus.DONE);

        assertThrows(InvalidStateException.class,
                () -> itemService.addItem(appointment.getId(), "Стрижка", 100.0, 1));
    }

    @Test
    void removeItem_recalculatesTotal() {
        AppointmentItem first = itemService.addItem(appointment.getId(), "Стрижка", 1500.0, 1);
        itemService.addItem(appointment.getId(), "Укладка", 500.0, 1);

        itemService.removeItem(first.getId());

        assertEquals(500.0, appointmentRepository.findById(appointment.getId())
                .orElseThrow().getTotalPrice(), 0.001);
    }

    @Test
    void removeItem_missing_throws() {
        assertThrows(EntityNotFoundException.class, () -> itemService.removeItem(999L));
    }

    @Test
    void getItems_missingAppointment_throws() {
        assertThrows(EntityNotFoundException.class, () -> itemService.getItems(999L));
    }
}
