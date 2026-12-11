package vsu.cs.service;

import vsu.cs.domain.Appointment;
import vsu.cs.domain.AppointmentStatus;
import vsu.cs.exception.EntityNotFoundException;
import vsu.cs.repository.AppointmentItemRepository;
import vsu.cs.repository.AppointmentRepository;
import vsu.cs.repository.ClientRepository;
import vsu.cs.repository.MasterRepository;
import vsu.cs.utils.Validator;

import java.time.LocalDateTime;
import java.util.List;

public class AppointmentService {
    private final AppointmentRepository appointmentRepository;
    private final ClientRepository clientRepository;
    private final MasterRepository masterRepository;
    private final AppointmentItemRepository itemRepository;

    public AppointmentService(AppointmentRepository appointmentRepository,
                              ClientRepository clientRepository,
                              MasterRepository masterRepository,
                              AppointmentItemRepository itemRepository) {
        this.appointmentRepository = appointmentRepository;
        this.clientRepository = clientRepository;
        this.masterRepository = masterRepository;
        this.itemRepository = itemRepository;
    }

    public Appointment createAppointment(Long clientId, Long masterId) {
        if (!clientRepository.existsById(clientId)) {
            throw new EntityNotFoundException("Client not found: " + clientId);
        }
        if (!masterRepository.existsById(masterId)) {
            throw new EntityNotFoundException("Master not found: " + masterId);
        }
        Appointment appointment = new Appointment(
                clientId, masterId, AppointmentStatus.PLANNED, LocalDateTime.now(), 0.0);
        return appointmentRepository.save(appointment);
    }

    public List<Appointment> getAllAppointments() {
        return appointmentRepository.findAll();
    }

    public Appointment getAppointment(Long id) {
        return appointmentRepository.findById(id).orElseThrow(
                () -> new EntityNotFoundException("Appointment not found: " + id)
        );
    }

    public List<Appointment> getAppointmentsByClient(Long clientId) {
        if (!clientRepository.existsById(clientId)) {
            throw new EntityNotFoundException("Client not found: " + clientId);
        }
        return appointmentRepository.findByClientId(clientId);
    }

    public List<Appointment> getAppointmentsByMaster(Long masterId) {
        if (!masterRepository.existsById(masterId)) {
            throw new EntityNotFoundException("Master not found: " + masterId);
        }
        return appointmentRepository.findByMasterId(masterId);
    }

    public List<Appointment> getAppointmentsByStatus(AppointmentStatus status) {
        return appointmentRepository.findByStatus(status);
    }

    public void deleteAppointment(Long id) {
        if (!appointmentRepository.existsById(id)) {
            throw new EntityNotFoundException("Appointment not found: " + id);
        }
        itemRepository.deleteByAppointmentId(id);
        appointmentRepository.deleteById(id);
    }

    public Appointment changeStatus(Long appointmentId, AppointmentStatus newStatus) {
        Appointment appointment = appointmentRepository.findById(appointmentId).orElseThrow(
                () -> new EntityNotFoundException("Appointment not found: " + appointmentId)
        );

        if (appointment.getStatus() == newStatus) {
            return appointment;
        }

        Validator.requireAllowedTransitionChangeStatus(appointment.getStatus(), newStatus);

        appointment.setStatus(newStatus);
        return appointmentRepository.save(appointment);
    }
}
