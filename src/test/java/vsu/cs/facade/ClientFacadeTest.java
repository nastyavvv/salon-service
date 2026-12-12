package vsu.cs.facade;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import vsu.cs.AppContainer;
import vsu.cs.AppFactory;
import vsu.cs.domain.Client;
import vsu.cs.exception.EntityNotFoundException;
import vsu.cs.exception.ValidationException;

import static org.junit.jupiter.api.Assertions.*;

class ClientFacadeTest {

    private ClientFacade facade;

    @BeforeEach
    void setUp() {
        AppContainer container = AppFactory.createInMemory();
        facade = container.clientFacade;
    }

    @Test
    void createUpdateDeleteFlow() {
        Client client = facade.create("Иван", "+7999", "ivan@mail.ru");
        assertEquals("Иван", client.getFullName());

        Client updated = facade.update(client.getId(), "Пётр", "+7888", "petr@mail.ru");
        assertEquals("Пётр", updated.getFullName());

        facade.delete(client.getId());
        assertThrows(EntityNotFoundException.class, () -> facade.get(client.getId()));
    }

    @Test
    void create_blankName_throws() {
        assertThrows(ValidationException.class, () -> facade.create(" ", "+7999", ""));
    }

    @Test
    void get_missing_throws() {
        assertThrows(EntityNotFoundException.class, () -> facade.get(999L));
    }
}
