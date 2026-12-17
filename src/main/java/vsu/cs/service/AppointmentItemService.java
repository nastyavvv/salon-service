package vsu.cs.service;

import vsu.cs.domain.Appointment;
import vsu.cs.domain.AppointmentItem;
import vsu.cs.exception.EntityNotFoundException;
import vsu.cs.repository.AppointmentItemRepository;
import vsu.cs.repository.AppointmentRepository;
import vsu.cs.utils.Validator;

import java.util.List;

public class AppointmentItemService {
    private final AppointmentItemRepository itemRepository;
    private final AppointmentRepository appointmentRepository;

    public AppointmentItemService(AppointmentItemRepository itemRepository,
                                  AppointmentRepository appointmentRepository) {
        this.itemRepository = itemRepository;
        this.appointmentRepository = appointmentRepository;
    }

    public AppointmentItem addItem(Long appointmentId, String description, double price, int quantity) {
        Appointment appointment = findAppointment(appointmentId);

        Validator.requireAppointmentEditable(appointment);
        Validator.requireNotBlank(description, "Item description");
        Validator.requirePositive(price, "Item price");
        Validator.requirePositive(quantity, "Item quantity");

        AppointmentItem item = itemRepository.save(
                new AppointmentItem(appointmentId, description, price, quantity));
        recalculateTotal(appointmentId);
        return item;
    }

    public void removeItem(Long itemId) {
        AppointmentItem item = itemRepository.findById(itemId).orElseThrow(
                () -> new EntityNotFoundException("Item not found: " + itemId)
        );
        Appointment appointment = findAppointment(item.getAppointmentId());

        Validator.requireAppointmentEditable(appointment);

        itemRepository.deleteById(itemId);
        recalculateTotal(appointment.getId());
    }

    public List<AppointmentItem> getItems(Long appointmentId) {
        findAppointment(appointmentId);
        return itemRepository.findByAppointmentId(appointmentId);
    }

    private Appointment findAppointment(Long appointmentId) {
        return appointmentRepository.findById(appointmentId).orElseThrow(
                () -> new EntityNotFoundException("Appointment not found: " + appointmentId)
        );
    }

    private void recalculateTotal(Long appointmentId) {
        Appointment appointment = findAppointment(appointmentId);
        double total = itemRepository.findByAppointmentId(appointmentId).stream()
                .mapToDouble(AppointmentItem::getSubtotal)
                .sum();
        appointment.setTotalPrice(total);
        appointmentRepository.save(appointment);
    }
}
