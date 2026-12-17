package vsu.cs.facade;

import vsu.cs.domain.Appointment;
import vsu.cs.domain.AppointmentItem;
import vsu.cs.domain.AppointmentStatus;
import vsu.cs.service.AppointmentItemService;
import vsu.cs.service.AppointmentService;

import java.util.List;

public final class AppointmentFacade {
    private final AppointmentService appointmentService;
    private final AppointmentItemService itemService;

    public AppointmentFacade(AppointmentService appointmentService, AppointmentItemService itemService) {
        this.appointmentService = appointmentService;
        this.itemService = itemService;
    }

    public Appointment create(Long clientId, Long masterId) {
        return appointmentService.createAppointment(clientId, masterId);
    }

    public List<Appointment> getAll() {
        return appointmentService.getAllAppointments();
    }

    public Appointment get(Long id) {
        return appointmentService.getAppointment(id);
    }

    public List<Appointment> getByClient(Long clientId) {
        return appointmentService.getAppointmentsByClient(clientId);
    }

    public List<Appointment> getByMaster(Long masterId) {
        return appointmentService.getAppointmentsByMaster(masterId);
    }

    public List<Appointment> getByStatus(AppointmentStatus status) {
        return appointmentService.getAppointmentsByStatus(status);
    }

    public void delete(Long id) {
        appointmentService.deleteAppointment(id);
    }

    public Appointment changeStatus(Long id, AppointmentStatus newStatus) {
        return appointmentService.changeStatus(id, newStatus);
    }

    public AppointmentItem addItem(Long appointmentId, String description, double price, int quantity) {
        return itemService.addItem(appointmentId, description, price, quantity);
    }

    public void removeItem(Long itemId) {
        itemService.removeItem(itemId);
    }

    public List<AppointmentItem> getItems(Long appointmentId) {
        return itemService.getItems(appointmentId);
    }
}
