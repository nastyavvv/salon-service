package vsu.cs.repository.impl;

import vsu.cs.domain.AppointmentItem;
import vsu.cs.repository.AppointmentItemRepository;

import java.util.List;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicLong;

public class InMemoryAppointmentItemRepository extends InMemoryRepository<AppointmentItem, Long>
        implements AppointmentItemRepository {

    public InMemoryAppointmentItemRepository() {
        super(new AtomicLong(0)::incrementAndGet);
    }

    @Override
    public List<AppointmentItem> findByAppointmentId(Long appointmentId) {
        return storage.values().stream()
                .filter(item -> Objects.equals(item.getAppointmentId(), appointmentId))
                .toList();
    }

    @Override
    public void deleteByAppointmentId(Long appointmentId) {
        storage.values().removeIf(item -> Objects.equals(item.getAppointmentId(), appointmentId));
    }
}
