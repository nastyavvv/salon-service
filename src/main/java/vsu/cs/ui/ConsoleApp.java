package vsu.cs.ui;

import vsu.cs.facade.AppointmentFacade;
import vsu.cs.facade.ClientFacade;
import vsu.cs.facade.MasterFacade;
import vsu.cs.ui.controllers.AppointmentController;
import vsu.cs.ui.controllers.ClientController;
import vsu.cs.ui.controllers.MasterController;

public class ConsoleApp {
    private final ConsoleIO io;
    private final ClientController clientController;
    private final MasterController masterController;
    private final AppointmentController appointmentController;

    public ConsoleApp(ClientFacade clientFacade, MasterFacade masterFacade, AppointmentFacade appointmentFacade) {
        this.io = new ConsoleIO();
        this.clientController = new ClientController(clientFacade, io);
        this.masterController = new MasterController(masterFacade, io);
        this.appointmentController = new AppointmentController(appointmentFacade, io);
    }

    public void start() {
        new Menu(io, "Salon Service")
                .add("clients", "Clients", clientController::run)
                .add("masters", "Masters", masterController::run)
                .add("appointments", "Appointments", appointmentController::run)
                .exit("exit", "Exit")
                .run();
        System.out.println("Bye.");
    }
}
