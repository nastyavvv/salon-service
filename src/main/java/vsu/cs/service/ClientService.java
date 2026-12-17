package vsu.cs.service;

import vsu.cs.domain.Appointment;
import vsu.cs.domain.Client;
import vsu.cs.exception.EntityNotFoundException;
import vsu.cs.repository.AppointmentItemRepository;
import vsu.cs.repository.AppointmentRepository;
import vsu.cs.repository.ClientRepository;
import vsu.cs.utils.Validator;

import java.util.List;

public class ClientService {
    private final ClientRepository clientRepository;
    private final AppointmentRepository appointmentRepository;
    private final AppointmentItemRepository itemRepository;

    public ClientService(ClientRepository clientRepository,
                         AppointmentRepository appointmentRepository,
                         AppointmentItemRepository itemRepository) {
        this.clientRepository = clientRepository;
        this.appointmentRepository = appointmentRepository;
        this.itemRepository = itemRepository;
    }

    public Client createClient(String fullName, String phone, String email) {
        Validator.requireNotBlank(fullName, "Client full name");
        return clientRepository.save(new Client(fullName, phone, email));
    }

    public Client updateClient(Long id, String fullName, String phone, String email) {
        Client client = clientRepository.findById(id).orElseThrow(
                () -> new EntityNotFoundException("Client not found: " + id)
        );

        Validator.requireNotBlank(fullName, "Client full name");

        client.setFullName(fullName);
        client.setPhone(phone);
        client.setEmail(email);

        return clientRepository.save(client);
    }

    public List<Client> getAllClients() {
        return clientRepository.findAll();
    }

    public Client getClient(Long id) {
        return clientRepository.findById(id).orElseThrow(
                () -> new EntityNotFoundException("Client not found: " + id)
        );
    }

    public void deleteClient(Long id) {
        if (!clientRepository.existsById(id)) {
            throw new EntityNotFoundException("Client not found: " + id);
        }
        for (Appointment appointment : appointmentRepository.findByClientId(id)) {
            itemRepository.deleteByAppointmentId(appointment.getId());
            appointmentRepository.deleteById(appointment.getId());
        }
        clientRepository.deleteById(id);
    }
}
