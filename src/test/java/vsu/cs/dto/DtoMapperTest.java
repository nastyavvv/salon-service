package vsu.cs.dto;

import org.junit.jupiter.api.Test;
import vsu.cs.domain.Appointment;
import vsu.cs.domain.AppointmentItem;
import vsu.cs.domain.AppointmentStatus;
import vsu.cs.domain.Client;
import vsu.cs.domain.Master;
import vsu.cs.dto.console.DtoMapper;
import vsu.cs.dto.console.response.AppointmentItemResponse;
import vsu.cs.dto.console.response.AppointmentResponse;
import vsu.cs.dto.console.response.ClientResponse;
import vsu.cs.dto.console.response.MasterResponse;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class DtoMapperTest {

    @Test
    void clientToResponse() {
        Client client = new Client(1L, "Иван", "+7999", "ivan@mail.ru");
        ClientResponse response = DtoMapper.toResponse(client);

        assertEquals(1L, response.id());
        assertEquals("Иван", response.fullName());
        assertEquals("+7999", response.phone());
    }

    @Test
    void masterToResponse() {
        Master master = new Master(2L, "Анна", "парикмахер", 6);
        MasterResponse response = DtoMapper.toResponse(master);

        assertEquals(2L, response.id());
        assertEquals("парикмахер", response.specialization());
        assertEquals(6, response.experienceYears());
    }

    @Test
    void appointmentToResponse() {
        Appointment appointment = new Appointment(
                3L, 1L, 2L, AppointmentStatus.PLANNED, LocalDateTime.of(2026, 12, 15, 10, 0), 2500.0);
        AppointmentResponse response = DtoMapper.toResponse(appointment);

        assertEquals(3L, response.id());
        assertEquals(AppointmentStatus.PLANNED, response.status());
        assertEquals(2500.0, response.totalPrice());
    }

    @Test
    void appointmentItemToResponse() {
        AppointmentItem item = new AppointmentItem(4L, 3L, "Стрижка", 1500.0, 2);
        AppointmentItemResponse response = DtoMapper.toResponse(item);

        assertEquals(4L, response.id());
        assertEquals(3L, response.appointmentId());
        assertEquals(3000.0, response.subtotal());
    }
}
