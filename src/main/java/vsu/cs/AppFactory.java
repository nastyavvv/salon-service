package vsu.cs;

import vsu.cs.domain.Appointment;
import vsu.cs.domain.AppointmentItem;
import vsu.cs.domain.AppointmentStatus;
import vsu.cs.domain.Client;
import vsu.cs.domain.Master;
import vsu.cs.facade.AppointmentFacade;
import vsu.cs.facade.ClientFacade;
import vsu.cs.facade.MasterFacade;
import vsu.cs.repository.AppointmentItemRepository;
import vsu.cs.repository.AppointmentRepository;
import vsu.cs.repository.ClientRepository;
import vsu.cs.repository.MasterRepository;
import vsu.cs.repository.impl.inmemory.InMemoryAppointmentItemRepository;
import vsu.cs.repository.impl.inmemory.InMemoryAppointmentRepository;
import vsu.cs.repository.impl.inmemory.InMemoryClientRepository;
import vsu.cs.repository.impl.inmemory.InMemoryMasterRepository;
import vsu.cs.repository.impl.jdbc.JdbcAppointmentItemRepository;
import vsu.cs.repository.impl.jdbc.JdbcAppointmentRepository;
import vsu.cs.repository.impl.jdbc.JdbcClientRepository;
import vsu.cs.repository.impl.jdbc.JdbcMasterRepository;
import vsu.cs.service.AppointmentItemService;
import vsu.cs.service.AppointmentService;
import vsu.cs.service.ClientService;
import vsu.cs.service.MasterService;

import javax.sql.DataSource;
import java.util.List;
import java.util.Optional;

public final class AppFactory {
    private AppFactory() {}

    public static AppContainer createInMemory() {
        ClientRepository clientRepository = new InMemoryClientRepository();
        MasterRepository masterRepository = new InMemoryMasterRepository();
        AppointmentRepository appointmentRepository = new InMemoryAppointmentRepository();
        AppointmentItemRepository itemRepository = new InMemoryAppointmentItemRepository();

        AppointmentRepository cascadingAppointmentRepository =
                createCascadingAppointmentRepository(appointmentRepository, itemRepository);
        ClientRepository cascadingClientRepository =
                createCascadingClientRepository(clientRepository, cascadingAppointmentRepository);
        MasterRepository cascadingMasterRepository =
                createCascadingMasterRepository(masterRepository, cascadingAppointmentRepository);
        AppointmentItemRepository recalculatingItemRepository =
                createRecalculatingItemRepository(itemRepository, cascadingAppointmentRepository);

        return createContainer(cascadingClientRepository, cascadingMasterRepository,
                cascadingAppointmentRepository, recalculatingItemRepository);
    }

    public static AppContainer createJdbc(DataSource dataSource) {
        ClientRepository clientRepository = new JdbcClientRepository(dataSource);
        MasterRepository masterRepository = new JdbcMasterRepository(dataSource);
        AppointmentRepository appointmentRepository = new JdbcAppointmentRepository(dataSource);
        AppointmentItemRepository itemRepository = new JdbcAppointmentItemRepository(dataSource);

        return createContainer(clientRepository, masterRepository, appointmentRepository, itemRepository);
    }

    private static AppContainer createContainer(ClientRepository clientRepository,
                                                MasterRepository masterRepository,
                                                AppointmentRepository appointmentRepository,
                                                AppointmentItemRepository itemRepository) {
        ClientService clientService = new ClientService(clientRepository);
        MasterService masterService = new MasterService(masterRepository);
        AppointmentService appointmentService = new AppointmentService(
                appointmentRepository, clientRepository, masterRepository);
        AppointmentItemService itemService = new AppointmentItemService(itemRepository, appointmentRepository);

        return new AppContainer(
                new ClientFacade(clientService),
                new MasterFacade(masterService),
                new AppointmentFacade(appointmentService, itemService)
        );
    }

    private static ClientRepository createCascadingClientRepository(ClientRepository delegate,
                                                                    AppointmentRepository appointmentRepository) {
        return new ClientRepository() {
            @Override public Client save(Client client) { return delegate.save(client); }
            @Override public Optional<Client> findById(Long id) { return delegate.findById(id); }
            @Override public List<Client> findAll() { return delegate.findAll(); }
            @Override public boolean existsById(Long id) { return delegate.existsById(id); }

            @Override
            public boolean deleteById(Long id) {
                for (Appointment appointment : appointmentRepository.findByClientId(id)) {
                    appointmentRepository.deleteById(appointment.getId());
                }
                return delegate.deleteById(id);
            }
        };
    }

    private static MasterRepository createCascadingMasterRepository(MasterRepository delegate,
                                                                    AppointmentRepository appointmentRepository) {
        return new MasterRepository() {
            @Override public Master save(Master master) { return delegate.save(master); }
            @Override public Optional<Master> findById(Long id) { return delegate.findById(id); }
            @Override public List<Master> findAll() { return delegate.findAll(); }
            @Override public boolean existsById(Long id) { return delegate.existsById(id); }

            @Override
            public boolean deleteById(Long id) {
                for (Appointment appointment : appointmentRepository.findByMasterId(id)) {
                    appointmentRepository.deleteById(appointment.getId());
                }
                return delegate.deleteById(id);
            }
        };
    }

    private static AppointmentRepository createCascadingAppointmentRepository(AppointmentRepository delegate,
                                                                             AppointmentItemRepository itemRepository) {
        return new AppointmentRepository() {
            @Override public Appointment save(Appointment appointment) { return delegate.save(appointment); }
            @Override public Optional<Appointment> findById(Long id) { return delegate.findById(id); }
            @Override public List<Appointment> findAll() { return delegate.findAll(); }
            @Override public List<Appointment> findByClientId(Long id) { return delegate.findByClientId(id); }
            @Override public List<Appointment> findByMasterId(Long id) { return delegate.findByMasterId(id); }
            @Override public List<Appointment> findByStatus(AppointmentStatus status) { return delegate.findByStatus(status); }
            @Override public boolean existsById(Long id) { return delegate.existsById(id); }

            @Override
            public boolean deleteById(Long id) {
                itemRepository.deleteByAppointmentId(id);
                return delegate.deleteById(id);
            }
        };
    }

    private static AppointmentItemRepository createRecalculatingItemRepository(AppointmentItemRepository delegate,
                                                                              AppointmentRepository appointmentRepository) {
        return new AppointmentItemRepository() {
            @Override public Optional<AppointmentItem> findById(Long id) { return delegate.findById(id); }
            @Override public List<AppointmentItem> findAll() { return delegate.findAll(); }
            @Override public List<AppointmentItem> findByAppointmentId(Long id) { return delegate.findByAppointmentId(id); }
            @Override public boolean existsById(Long id) { return delegate.existsById(id); }
            @Override public boolean deleteByAppointmentId(Long id) { return delegate.deleteByAppointmentId(id); }

            @Override
            public AppointmentItem save(AppointmentItem item) {
                AppointmentItem saved = delegate.save(item);
                recalculateTotal(item.getAppointmentId());
                return saved;
            }

            @Override
            public boolean deleteById(Long id) {
                Optional<AppointmentItem> item = delegate.findById(id);
                boolean deleted = delegate.deleteById(id);
                item.ifPresent(i -> recalculateTotal(i.getAppointmentId()));
                return deleted;
            }

            private void recalculateTotal(Long appointmentId) {
                appointmentRepository.findById(appointmentId).ifPresent(appointment -> {
                    double total = delegate.findByAppointmentId(appointmentId).stream()
                            .mapToDouble(AppointmentItem::getSubtotal)
                            .sum();
                    appointment.setTotalPrice(total);
                    appointmentRepository.save(appointment);
                });
            }
        };
    }
}
