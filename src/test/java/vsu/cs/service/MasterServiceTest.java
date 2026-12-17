package vsu.cs.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import vsu.cs.domain.Appointment;
import vsu.cs.domain.AppointmentItem;
import vsu.cs.domain.AppointmentStatus;
import vsu.cs.domain.Master;
import vsu.cs.exception.EntityNotFoundException;
import vsu.cs.exception.ValidationException;
import vsu.cs.repository.impl.InMemoryAppointmentItemRepository;
import vsu.cs.repository.impl.InMemoryAppointmentRepository;
import vsu.cs.repository.impl.InMemoryMasterRepository;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class MasterServiceTest {

    private MasterService masterService;
    private InMemoryMasterRepository masterRepository;
    private InMemoryAppointmentRepository appointmentRepository;
    private InMemoryAppointmentItemRepository itemRepository;

    @BeforeEach
    void setUp() {
        masterRepository = new InMemoryMasterRepository();
        appointmentRepository = new InMemoryAppointmentRepository();
        itemRepository = new InMemoryAppointmentItemRepository();
        masterService = new MasterService(masterRepository, appointmentRepository, itemRepository);
    }

    @Test
    void createMaster_ok() {
        Master master = masterService.createMaster("Анна Соколова", "парикмахер", 6);

        assertNotNull(master.getId());
        assertEquals("парикмахер", master.getSpecialization());
        assertEquals(6, master.getExperienceYears());
    }

    @Test
    void createMaster_blankName_throws() {
        assertThrows(ValidationException.class,
                () -> masterService.createMaster(" ", "парикмахер", 3));
    }

    @Test
    void createMaster_blankSpecialization_throws() {
        assertThrows(ValidationException.class,
                () -> masterService.createMaster("Анна", " ", 3));
    }

    @Test
    void createMaster_invalidExperience_throws() {
        assertThrows(ValidationException.class,
                () -> masterService.createMaster("Анна", "парикмахер", -1));
        assertThrows(ValidationException.class,
                () -> masterService.createMaster("Анна", "парикмахер", 61));
    }

    @Test
    void updateMaster_ok() {
        Master master = masterService.createMaster("Анна", "парикмахер", 3);

        Master updated = masterService.updateMaster(master.getId(), "Анна Соколова", "колорист", 7);

        assertEquals("колорист", updated.getSpecialization());
        assertEquals(7, updated.getExperienceYears());
    }

    @Test
    void deleteMaster_cascadesAppointments() {
        Master master = masterService.createMaster("Анна", "парикмахер", 3);
        Appointment appointment = appointmentRepository.save(new Appointment(
                1L, master.getId(), AppointmentStatus.PLANNED, LocalDateTime.now(), 0));
        itemRepository.save(new AppointmentItem(appointment.getId(), "Стрижка", 1000, 1));

        masterService.deleteMaster(master.getId());

        assertFalse(masterRepository.existsById(master.getId()));
        assertFalse(appointmentRepository.existsById(appointment.getId()));
        assertTrue(itemRepository.findByAppointmentId(appointment.getId()).isEmpty());
    }

    @Test
    void getMaster_missing_throws() {
        assertThrows(EntityNotFoundException.class, () -> masterService.getMaster(999L));
    }
}
