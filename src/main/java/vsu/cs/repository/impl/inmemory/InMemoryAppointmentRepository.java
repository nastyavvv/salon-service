package vsu.cs.repository.impl.inmemory;

import vsu.cs.domain.Appointment;
import vsu.cs.domain.AppointmentStatus;
import vsu.cs.repository.AppointmentRepository;

import java.util.List;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicLong;

public class InMemoryAppointmentRepository extends InMemoryRepository<Appointment, Long>
        implements AppointmentRepository {

    public InMemoryAppointmentRepository() {
        super(new AtomicLong(0)::incrementAndGet);
    }

    @Override
    public List<Appointment> findByClientId(Long clientId) {
        return storage.values().stream()
                .filter(appointment -> Objects.equals(appointment.getClientId(), clientId))
                .toList();
    }

    @Override
    public List<Appointment> findByMasterId(Long masterId) {
        return storage.values().stream()
                .filter(appointment -> Objects.equals(appointment.getMasterId(), masterId))
                .toList();
    }

    @Override
    public List<Appointment> findByStatus(AppointmentStatus status) {
        return storage.values().stream()
                .filter(appointment -> appointment.getStatus() == status)
                .toList();
    }
}
