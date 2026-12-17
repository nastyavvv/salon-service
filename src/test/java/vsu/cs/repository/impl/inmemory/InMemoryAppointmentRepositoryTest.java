package vsu.cs.repository.impl.inmemory;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import vsu.cs.domain.Appointment;
import vsu.cs.domain.AppointmentStatus;
import vsu.cs.repository.impl.inmemory.InMemoryAppointmentRepository;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class InMemoryAppointmentRepositoryTest {

    private InMemoryAppointmentRepository repository;

    @BeforeEach
    void setUp() {
        repository = new InMemoryAppointmentRepository();
    }

    @Test
    void findByClientId_returnsOnlyClientAppointments() {
        repository.save(new Appointment(1L, 10L, AppointmentStatus.PLANNED, LocalDateTime.now(), 0));
        repository.save(new Appointment(2L, 10L, AppointmentStatus.PLANNED, LocalDateTime.now(), 0));
        repository.save(new Appointment(1L, 20L, AppointmentStatus.PLANNED, LocalDateTime.now(), 0));

        List<Appointment> result = repository.findByClientId(1L);

        assertEquals(2, result.size());
    }

    @Test
    void findByMasterId_returnsOnlyMasterAppointments() {
        repository.save(new Appointment(1L, 10L, AppointmentStatus.PLANNED, LocalDateTime.now(), 0));
        repository.save(new Appointment(2L, 20L, AppointmentStatus.PLANNED, LocalDateTime.now(), 0));

        assertEquals(1, repository.findByMasterId(20L).size());
    }

    @Test
    void findByStatus_filtersByStatus() {
        repository.save(new Appointment(1L, 10L, AppointmentStatus.PLANNED, LocalDateTime.now(), 0));
        repository.save(new Appointment(2L, 10L, AppointmentStatus.DONE, LocalDateTime.now(), 0));

        assertEquals(1, repository.findByStatus(AppointmentStatus.DONE).size());
        assertEquals(1, repository.findByStatus(AppointmentStatus.PLANNED).size());
        assertEquals(0, repository.findByStatus(AppointmentStatus.CANCELLED).size());
    }
}
