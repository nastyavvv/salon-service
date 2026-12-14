package vsu.cs.repository.impl.inmemory;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import vsu.cs.domain.AppointmentItem;
import vsu.cs.repository.impl.inmemory.InMemoryAppointmentItemRepository;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class InMemoryAppointmentItemRepositoryTest {

    private InMemoryAppointmentItemRepository repository;

    @BeforeEach
    void setUp() {
        repository = new InMemoryAppointmentItemRepository();
    }

    @Test
    void findByAppointmentId_returnsItemsOfAppointment() {
        repository.save(new AppointmentItem(1L, "Стрижка", 1000, 1));
        repository.save(new AppointmentItem(1L, "Укладка", 500, 1));
        repository.save(new AppointmentItem(2L, "Маникюр", 2000, 1));

        List<AppointmentItem> items = repository.findByAppointmentId(1L);

        assertEquals(2, items.size());
    }

    @Test
    void deleteByAppointmentId_removesOnlyItsItems() {
        repository.save(new AppointmentItem(1L, "Стрижка", 1000, 1));
        repository.save(new AppointmentItem(1L, "Укладка", 500, 1));
        repository.save(new AppointmentItem(2L, "Маникюр", 2000, 1));

        repository.deleteByAppointmentId(1L);

        assertTrue(repository.findByAppointmentId(1L).isEmpty());
        assertEquals(1, repository.findByAppointmentId(2L).size());
    }
}
