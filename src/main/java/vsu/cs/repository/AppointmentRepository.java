package vsu.cs.repository;

import vsu.cs.domain.Appointment;
import vsu.cs.domain.AppointmentStatus;

import java.util.List;

public interface AppointmentRepository extends Repository<Appointment, Long> {
    List<Appointment> findByClientId(Long clientId);
    List<Appointment> findByMasterId(Long masterId);
    List<Appointment> findByStatus(AppointmentStatus status);
}
