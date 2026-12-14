package vsu.cs.repository;

import vsu.cs.domain.AppointmentItem;

import java.util.List;

public interface AppointmentItemRepository extends Repository<AppointmentItem, Long> {
    List<AppointmentItem> findByAppointmentId(Long appointmentId);
    boolean deleteByAppointmentId(Long appointmentId);
}
