package vsu.cs.repository.impl.jdbc;

import vsu.cs.db.transaction.JdbcUtils;
import vsu.cs.domain.AppointmentItem;
import vsu.cs.exception.RepositoryException;
import vsu.cs.repository.AppointmentItemRepository;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class JdbcAppointmentItemRepository implements AppointmentItemRepository {
    private final DataSource dataSource;

    private static final String FIND_BY_ID =
            "SELECT id, appointment_id, description, price, quantity FROM appointment_items WHERE id = ?";
    private static final String FIND_ALL =
            "SELECT id, appointment_id, description, price, quantity FROM appointment_items ORDER BY id";
    private static final String FIND_BY_APPOINTMENT_ID =
            "SELECT id, appointment_id, description, price, quantity FROM appointment_items WHERE appointment_id = ? ORDER BY id";
    private static final String FIND_APPOINTMENT_ID_BY_ITEM_ID =
            "SELECT appointment_id FROM appointment_items WHERE id = ?";
    private static final String DELETE_BY_ID = "DELETE FROM appointment_items WHERE id = ?";
    private static final String DELETE_BY_APPOINTMENT_ID = "DELETE FROM appointment_items WHERE appointment_id = ?";
    private static final String EXISTS_BY_ID = "SELECT 1 FROM appointment_items WHERE id = ?";
    private static final String INSERT =
            "INSERT INTO appointment_items (appointment_id, description, price, quantity) VALUES (?, ?, ?, ?)";
    private static final String UPDATE =
            "UPDATE appointment_items SET appointment_id = ?, description = ?, price = ?, quantity = ? WHERE id = ?";
    private static final String UPDATE_TOTAL_PRICE = """
            UPDATE appointments
            SET total_price = (SELECT COALESCE(SUM(price * quantity), 0) FROM appointment_items WHERE appointment_id = ?)
            WHERE id = ?
            """;

    public JdbcAppointmentItemRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public AppointmentItem save(AppointmentItem item) {
        if (item.getId() == null) {
            return this.insert(item);
        }
        return this.update(item);
    }

    @Override
    public Optional<AppointmentItem> findById(Long id) {
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(FIND_BY_ID)) {
            statement.setLong(1, id);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return Optional.of(this.mapToItem(resultSet));
                }
            }
        } catch (SQLException e) {
            throw new RepositoryException("Ошибка при поиске позиции записи по id: " + id, e);
        }
        return Optional.empty();
    }

    @Override
    public List<AppointmentItem> findAll() {
        List<AppointmentItem> result = new ArrayList<>();
        try (Connection connection = dataSource.getConnection();
             Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(FIND_ALL)) {
            while (resultSet.next()) {
                result.add(this.mapToItem(resultSet));
            }
        } catch (SQLException e) {
            throw new RepositoryException("Ошибка при получении списка позиций записей", e);
        }
        return result;
    }

    @Override
    public List<AppointmentItem> findByAppointmentId(Long appointmentId) {
        List<AppointmentItem> result = new ArrayList<>();
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(FIND_BY_APPOINTMENT_ID)) {
            statement.setLong(1, appointmentId);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    result.add(this.mapToItem(resultSet));
                }
            }
        } catch (SQLException e) {
            throw new RepositoryException("Ошибка при получении позиций записи: " + appointmentId, e);
        }
        return result;
    }

    @Override
    public boolean deleteById(Long id) {
        return JdbcUtils.runInTransaction(dataSource, connection -> {
            Long appointmentId = null;
            try (PreparedStatement findStatement = connection.prepareStatement(FIND_APPOINTMENT_ID_BY_ITEM_ID)) {
                findStatement.setLong(1, id);
                try (ResultSet resultSet = findStatement.executeQuery()) {
                    if (resultSet.next()) {
                        appointmentId = resultSet.getLong("appointment_id");
                    }
                }
            }

            try (PreparedStatement deleteStatement = connection.prepareStatement(DELETE_BY_ID)) {
                deleteStatement.setLong(1, id);
                boolean deleted = deleteStatement.executeUpdate() > 0;
                if (deleted && appointmentId != null) {
                    this.recalculateTotal(connection, appointmentId);
                }
                return deleted;
            }
        });
    }

    @Override
    public boolean deleteByAppointmentId(Long appointmentId) {
        return JdbcUtils.runInTransaction(dataSource, connection -> {
            try (PreparedStatement statement = connection.prepareStatement(DELETE_BY_APPOINTMENT_ID)) {
                statement.setLong(1, appointmentId);
                boolean deleted = statement.executeUpdate() > 0;
                if (deleted) {
                    this.recalculateTotal(connection, appointmentId);
                }
                return deleted;
            }
        });
    }

    @Override
    public boolean existsById(Long id) {
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(EXISTS_BY_ID)) {
            statement.setLong(1, id);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next();
            }
        } catch (SQLException e) {
            throw new RepositoryException("Ошибка при проверке существования позиции записи: " + id, e);
        }
    }

    private AppointmentItem insert(AppointmentItem item) {
        return JdbcUtils.runInTransaction(dataSource, connection -> {
            try (PreparedStatement stmt = connection.prepareStatement(INSERT, Statement.RETURN_GENERATED_KEYS)) {
                stmt.setLong(1, item.getAppointmentId());
                stmt.setString(2, item.getDescription());
                stmt.setDouble(3, item.getPrice());
                stmt.setInt(4, item.getQuantity());
                stmt.executeUpdate();
                try (ResultSet resultSet = stmt.getGeneratedKeys()) {
                    if (resultSet.next()) {
                        item.setId(resultSet.getLong(1));
                    }
                }
                this.recalculateTotal(connection, item.getAppointmentId());
                return item;
            }
        });
    }

    private AppointmentItem update(AppointmentItem item) {
        return JdbcUtils.runInTransaction(dataSource, connection -> {
            try (PreparedStatement stmt = connection.prepareStatement(UPDATE)) {
                stmt.setLong(1, item.getAppointmentId());
                stmt.setString(2, item.getDescription());
                stmt.setDouble(3, item.getPrice());
                stmt.setInt(4, item.getQuantity());
                stmt.setLong(5, item.getId());
                stmt.executeUpdate();
            }
            this.recalculateTotal(connection, item.getAppointmentId());
            return item;
        });
    }

    private void recalculateTotal(Connection connection, Long appointmentId) throws SQLException {
        try (PreparedStatement stmt = connection.prepareStatement(UPDATE_TOTAL_PRICE)) {
            stmt.setLong(1, appointmentId);
            stmt.setLong(2, appointmentId);
            stmt.executeUpdate();
        }
    }

    private AppointmentItem mapToItem(ResultSet resultSet) throws SQLException {
        return new AppointmentItem(
                resultSet.getLong("id"),
                resultSet.getLong("appointment_id"),
                resultSet.getString("description"),
                resultSet.getDouble("price"),
                resultSet.getInt("quantity")
        );
    }
}
