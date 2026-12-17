package vsu.cs.dto.console;

import vsu.cs.domain.Appointment;
import vsu.cs.domain.AppointmentItem;
import vsu.cs.domain.Client;
import vsu.cs.domain.Master;
import vsu.cs.dto.console.response.AppointmentItemResponse;
import vsu.cs.dto.console.response.AppointmentResponse;
import vsu.cs.dto.console.response.ClientResponse;
import vsu.cs.dto.console.response.MasterResponse;

public final class DtoMapper {

    private DtoMapper() {}

    public static ClientResponse toResponse(Client client) {
        return new ClientResponse(client.getId(), client.getFullName(), client.getPhone(), client.getEmail());
    }

    public static MasterResponse toResponse(Master master) {
        return new MasterResponse(master.getId(), master.getFullName(),
                master.getSpecialization(), master.getExperienceYears());
    }

    public static AppointmentResponse toResponse(Appointment appointment) {
        return new AppointmentResponse(appointment.getId(), appointment.getClientId(),
                appointment.getMasterId(), appointment.getStatus(),
                appointment.getCreatedAt(), appointment.getTotalPrice());
    }

    public static AppointmentItemResponse toResponse(AppointmentItem item) {
        return new AppointmentItemResponse(item.getId(), item.getAppointmentId(),
                item.getDescription(), item.getPrice(), item.getQuantity(), item.getSubtotal());
    }
}
