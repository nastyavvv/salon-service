package vsu.cs.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import vsu.cs.domain.Appointment;
import vsu.cs.domain.AppointmentItem;
import vsu.cs.domain.AppointmentStatus;
import vsu.cs.domain.Client;
import vsu.cs.exception.EntityNotFoundException;
import vsu.cs.exception.ValidationException;
import vsu.cs.repository.impl.InMemoryAppointmentItemRepository;
import vsu.cs.repository.impl.InMemoryAppointmentRepository;
import vsu.cs.repository.impl.InMemoryClientRepository;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ClientServiceTest {

    private ClientService clientService;
    private InMemoryClientRepository clientRepository;
    private InMemoryAppointmentRepository appointmentRepository;
    private InMemoryAppointmentItemRepository itemRepository;

    @BeforeEach
    void setUp() {
        clientRepository = new InMemoryClientRepository();
        appointmentRepository = new InMemoryAppointmentRepository();
        itemRepository = new InMemoryAppointmentItemRepository();
        clientService = new ClientService(clientRepository, appointmentRepository, itemRepository);
    }

    @Test
    void createClient_ok() {
        Client client = clientService.createClient("Иван Петров", "+7999", "ivan@mail.ru");

        assertNotNull(client.getId());
        assertEquals("Иван Петров", client.getFullName());
        assertEquals(1, clientService.getAllClients().size());
    }

    @Test
    void createClient_blankName_throws() {
        assertThrows(ValidationException.class, () -> clientService.createClient("  ", "+7999", ""));
    }

    @Test
    void updateClient_ok() {
        Client client = clientService.createClient("Иван", "+7999", "ivan@mail.ru");

        Client updated = clientService.updateClient(client.getId(), "Пётр", "+7888", "petr@mail.ru");

        assertEquals("Пётр", updated.getFullName());
        assertEquals("+7888", updated.getPhone());
        assertEquals("petr@mail.ru", updated.getEmail());
    }

    @Test
    void updateClient_missing_throws() {
        assertThrows(EntityNotFoundException.class,
                () -> clientService.updateClient(999L, "Пётр", "+7888", ""));
    }

    @Test
    void getClient_missing_throws() {
        assertThrows(EntityNotFoundException.class, () -> clientService.getClient(999L));
    }

    @Test
    void deleteClient_cascadesAppointmentsAndItems() {
        Client client = clientService.createClient("Иван", "+7999", "");
        Appointment appointment = appointmentRepository.save(new Appointment(
                client.getId(), 1L, AppointmentStatus.PLANNED, LocalDateTime.now(), 0));
        itemRepository.save(new AppointmentItem(appointment.getId(), "Стрижка", 1000, 1));

        clientService.deleteClient(client.getId());

        assertFalse(clientRepository.existsById(client.getId()));
        assertFalse(appointmentRepository.existsById(appointment.getId()));
        assertTrue(itemRepository.findByAppointmentId(appointment.getId()).isEmpty());
    }

    @Test
    void deleteClient_missing_throws() {
        assertThrows(EntityNotFoundException.class, () -> clientService.deleteClient(999L));
    }
}
