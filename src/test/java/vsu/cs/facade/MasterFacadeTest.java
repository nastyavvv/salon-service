package vsu.cs.facade;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import vsu.cs.AppContainer;
import vsu.cs.AppFactory;
import vsu.cs.domain.Master;
import vsu.cs.exception.EntityNotFoundException;
import vsu.cs.exception.ValidationException;

import static org.junit.jupiter.api.Assertions.*;

class MasterFacadeTest {

    private MasterFacade facade;

    @BeforeEach
    void setUp() {
        AppContainer container = AppFactory.createInMemory();
        facade = container.masterFacade;
    }

    @Test
    void createUpdateDeleteFlow() {
        Master master = facade.create("Анна", "парикмахер", 5);
        assertEquals("парикмахер", master.getSpecialization());

        Master updated = facade.update(master.getId(), "Анна Соколова", "колорист", 7);
        assertEquals("колорист", updated.getSpecialization());

        facade.delete(master.getId());
        assertThrows(EntityNotFoundException.class, () -> facade.get(master.getId()));
    }

    @Test
    void create_invalidExperience_throws() {
        assertThrows(ValidationException.class, () -> facade.create("Анна", "парикмахер", 100));
    }

    @Test
    void get_missing_throws() {
        assertThrows(EntityNotFoundException.class, () -> facade.get(999L));
    }
}
