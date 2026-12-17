package vsu.cs;

import vsu.cs.facade.AppointmentFacade;
import vsu.cs.facade.ClientFacade;
import vsu.cs.facade.MasterFacade;

public final class AppContainer {
    public final ClientFacade clientFacade;
    public final MasterFacade masterFacade;
    public final AppointmentFacade appointmentFacade;

    public AppContainer(ClientFacade clientFacade, MasterFacade masterFacade,
                        AppointmentFacade appointmentFacade) {
        this.clientFacade = clientFacade;
        this.masterFacade = masterFacade;
        this.appointmentFacade = appointmentFacade;
    }
}
