package vsu.cs;

import vsu.cs.facade.AppointmentFacade;
import vsu.cs.facade.ClientFacade;
import vsu.cs.facade.MasterFacade;
import vsu.cs.repository.AppointmentItemRepository;
import vsu.cs.repository.AppointmentRepository;
import vsu.cs.repository.ClientRepository;
import vsu.cs.repository.MasterRepository;
import vsu.cs.repository.impl.InMemoryAppointmentItemRepository;
import vsu.cs.repository.impl.InMemoryAppointmentRepository;
import vsu.cs.repository.impl.InMemoryClientRepository;
import vsu.cs.repository.impl.InMemoryMasterRepository;
import vsu.cs.service.AppointmentItemService;
import vsu.cs.service.AppointmentService;
import vsu.cs.service.ClientService;
import vsu.cs.service.MasterService;

public final class AppFactory {
    private AppFactory() {}

    public static AppContainer createInMemory() {
        ClientRepository clientRepository = new InMemoryClientRepository();
        MasterRepository masterRepository = new InMemoryMasterRepository();
        AppointmentRepository appointmentRepository = new InMemoryAppointmentRepository();
        AppointmentItemRepository itemRepository = new InMemoryAppointmentItemRepository();

        ClientService clientService = new ClientService(
                clientRepository, appointmentRepository, itemRepository);
        MasterService masterService = new MasterService(
                masterRepository, appointmentRepository, itemRepository);
        AppointmentService appointmentService = new AppointmentService(
                appointmentRepository, clientRepository, masterRepository, itemRepository);
        AppointmentItemService itemService = new AppointmentItemService(
                itemRepository, appointmentRepository);

        return new AppContainer(
                new ClientFacade(clientService),
                new MasterFacade(masterService),
                new AppointmentFacade(appointmentService, itemService)
        );
    }
}
