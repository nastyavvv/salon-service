package vsu.cs.ui.controllers;

import vsu.cs.domain.Master;
import vsu.cs.dto.console.DtoMapper;
import vsu.cs.dto.console.response.MasterResponse;
import vsu.cs.facade.MasterFacade;
import vsu.cs.ui.ConsoleIO;
import vsu.cs.ui.Menu;

import java.util.List;

public class MasterController {
    private final MasterFacade facade;
    private final ConsoleIO io;

    public MasterController(MasterFacade facade, ConsoleIO io) {
        this.facade = facade;
        this.io = io;
    }

    public void run() {
        new Menu(io, "Masters")
                .add("list", "List all", this::list)
                .add("create", "Create", this::create)
                .add("update", "Update", this::update)
                .add("delete", "Delete (cascade)", this::delete)
                .run();
    }

    private void list() {
        List<MasterResponse> masters = facade.getAll().stream().map(DtoMapper::toResponse).toList();
        if (masters.isEmpty()) {
            System.out.println("(no masters)");
            return;
        }
        masters.forEach(System.out::println);
    }

    private void create() {
        String fullName = io.readLine("Full name: ");
        String specialization = io.readLine("Specialization: ");
        int experience = io.readInt("Experience years: ");
        Master created = facade.create(fullName, specialization, experience);
        System.out.println("Created: " + DtoMapper.toResponse(created));
    }

    private void update() {
        Long id = io.readLong("Master id: ");
        String fullName = io.readLine("Full name: ");
        String specialization = io.readLine("Specialization: ");
        int experience = io.readInt("Experience years: ");
        Master updated = facade.update(id, fullName, specialization, experience);
        System.out.println("Updated: " + DtoMapper.toResponse(updated));
    }

    private void delete() {
        Long id = io.readLong("Master id: ");
        facade.delete(id);
        System.out.println("Deleted master " + id + " (with appointments, items).");
    }
}
