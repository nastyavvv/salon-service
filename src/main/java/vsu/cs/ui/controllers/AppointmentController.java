package vsu.cs.ui.controllers;

import vsu.cs.domain.Appointment;
import vsu.cs.domain.AppointmentItem;
import vsu.cs.domain.AppointmentStatus;
import vsu.cs.dto.console.DtoMapper;
import vsu.cs.dto.console.response.AppointmentItemResponse;
import vsu.cs.dto.console.response.AppointmentResponse;
import vsu.cs.facade.AppointmentFacade;
import vsu.cs.ui.ConsoleIO;
import vsu.cs.ui.Menu;

import java.util.List;

public class AppointmentController {
    private final AppointmentFacade facade;
    private final ConsoleIO io;

    public AppointmentController(AppointmentFacade facade, ConsoleIO io) {
        this.facade = facade;
        this.io = io;
    }

    public void run() {
        new Menu(io, "Appointments")
                .add("all", "List all", this::listAll)
                .add("by-client", "List by client", this::listByClient)
                .add("by-master", "List by master", this::listByMaster)
                .add("by-status", "List by status", this::listByStatus)
                .add("create", "Create", this::create)
                .add("items", "Show items", this::showItems)
                .add("add-item", "Add item", this::addItem)
                .add("remove-item", "Remove item", this::removeItem)
                .add("change-status", "Change status", this::changeStatus)
                .add("delete", "Delete (cascade)", this::delete)
                .run();
    }

    private void listAll() {
        printAppointments(facade.getAll().stream().map(DtoMapper::toResponse).toList());
    }

    private void listByClient() {
        Long clientId = io.readLong("Client id: ");
        printAppointments(facade.getByClient(clientId).stream().map(DtoMapper::toResponse).toList());
    }

    private void listByMaster() {
        Long masterId = io.readLong("Master id: ");
        printAppointments(facade.getByMaster(masterId).stream().map(DtoMapper::toResponse).toList());
    }

    private void listByStatus() {
        AppointmentStatus status = io.readStatus();
        printAppointments(facade.getByStatus(status).stream().map(DtoMapper::toResponse).toList());
    }

    private void printAppointments(List<AppointmentResponse> appointments) {
        if (appointments.isEmpty()) {
            System.out.println("(no appointments)");
            return;
        }
        appointments.forEach(System.out::println);
    }

    private void create() {
        Long clientId = io.readLong("Client id: ");
        Long masterId = io.readLong("Master id: ");
        Appointment created = facade.create(clientId, masterId);
        System.out.println("Created: " + DtoMapper.toResponse(created));
    }

    private void showItems() {
        Long appointmentId = io.readLong("Appointment id: ");
        List<AppointmentItemResponse> items = facade.getItems(appointmentId).stream()
                .map(DtoMapper::toResponse)
                .toList();
        if (items.isEmpty()) {
            System.out.println("(no items)");
            return;
        }
        items.forEach(System.out::println);
        double total = items.stream().mapToDouble(AppointmentItemResponse::subtotal).sum();
        System.out.println("Total sum: " + total);
    }

    private void addItem() {
        Long appointmentId = io.readLong("Appointment id: ");
        String description = io.readLine("Description: ");
        double price = io.readDouble("Price: ");
        int quantity = io.readInt("Quantity: ");
        AppointmentItem added = facade.addItem(appointmentId, description, price, quantity);
        System.out.println("Added: " + DtoMapper.toResponse(added));
    }

    private void removeItem() {
        Long itemId = io.readLong("Item id: ");
        facade.removeItem(itemId);
        System.out.println("Removed item " + itemId + ".");
    }

    private void changeStatus() {
        Long appointmentId = io.readLong("Appointment id: ");
        AppointmentStatus status = io.readStatus();
        Appointment changed = facade.changeStatus(appointmentId, status);
        System.out.println("Updated: " + DtoMapper.toResponse(changed));
    }

    private void delete() {
        Long id = io.readLong("Appointment id: ");
        facade.delete(id);
        System.out.println("Deleted appointment " + id + " (with items).");
    }
}
