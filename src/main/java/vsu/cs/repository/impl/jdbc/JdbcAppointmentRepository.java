package vsu.cs.repository.impl.jdbc;

import vsu.cs.db.transaction.JdbcUtils;
import vsu.cs.domain.Appointment;
import vsu.cs.domain.AppointmentStatus;
import vsu.cs.exception.RepositoryException;
import vsu.cs.repository.AppointmentRepository;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class JdbcAppointmentRepository implements AppointmentRepository {
    private final DataSource dataSource;

    private static final String FIND_BY_ID =
            "SELECT id, client_id, master_id, status, created_at, total_price FROM appointments WHERE id = ?";
    private static final String FIND_ALL =
            "SELECT id, client_id, master_id, status, created_at, total_price FROM appointments ORDER BY id";
    private static final String FIND_BY_CLIENT_ID =
            "SELECT id, client_id, master_id, status, created_at, total_price FROM appointments WHERE client_id = ? ORDER BY id";
    private static final String FIND_BY_MASTER_ID =
            "SELECT id, client_id, master_id, status, created_at, total_price FROM appointments WHERE master_id = ? ORDER BY id";
    private static final String FIND_BY_STATUS =
            "SELECT id, client_id, master_id, status, created_at, total_price FROM appointments WHERE status = ? ORDER BY id";
    private static final String DELETE_BY_ID = "DELETE FROM appointments WHERE id = ?";
    private static final String EXISTS_BY_ID = "SELECT 1 FROM appointments WHERE id = ?";
    private static final String INSERT =
            "INSERT INTO appointments (client_id, master_id, status, created_at, total_price) VALUES (?, ?, ?, ?, ?)";
    private static final String UPDATE =
            "UPDATE appointments SET client_id = ?, master_id = ?, status = ?, total_price = ? WHERE id = ?";

    public JdbcAppointmentRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public Appointment save(Appointment appointment) {
        if (appointment.getId() == null) {
            return this.insert(appointment);
        }
        return this.update(appointment);
    }

    @Override
    public List<Appointment> findByClientId(Long clientId) {
        return this.queryList(FIND_BY_CLIENT_ID, clientId);
    }

    @Override
    public List<Appointment> findByMasterId(Long masterId) {
        return this.queryList(FIND_BY_MASTER_ID, masterId);
    }

    @Override
    public List<Appointment> findByStatus(AppointmentStatus status) {
        return this.queryList(FIND_BY_STATUS, status.name());
    }

    @Override
    public Optional<Appointment> findById(Long id) {
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(FIND_BY_ID)) {
            statement.setLong(1, id);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return Optional.of(this.mapToAppointment(resultSet));
                }
            }
        } catch (SQLException e) {
            throw new RepositoryException("Ошибка при поиске записи по id: " + id, e);
        }
        return Optional.empty();
    }

    @Override
    public List<Appointment> findAll() {
        List<Appointment> result = new ArrayList<>();
        try (Connection connection = dataSource.getConnection();
             Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(FIND_ALL)) {
            while (resultSet.next()) {
                result.add(this.mapToAppointment(resultSet));
            }
        } catch (SQLException e) {
            throw new RepositoryException("Ошибка при получении списка записей", e);
        }
        return result;
    }

    @Override
    public boolean deleteById(Long id) {
        return JdbcUtils.runInTransaction(dataSource, connection -> {
            try (PreparedStatement stmt = connection.prepareStatement(DELETE_BY_ID)) {
                stmt.setLong(1, id);
                return stmt.executeUpdate() > 0;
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
            throw new RepositoryException("Ошибка при проверке существования записи: " + id, e);
        }
    }

    private Appointment insert(Appointment appointment) {
        return JdbcUtils.runInTransaction(dataSource, connection -> {
            try (PreparedStatement stmt = connection.prepareStatement(INSERT, Statement.RETURN_GENERATED_KEYS)) {
                stmt.setLong(1, appointment.getClientId());
                stmt.setLong(2, appointment.getMasterId());
                stmt.setString(3, appointment.getStatus().name());
                stmt.setTimestamp(4, Timestamp.valueOf(appointment.getCreatedAt()));
                stmt.setDouble(5, appointment.getTotalPrice());
                stmt.executeUpdate();
                try (ResultSet resultSet = stmt.getGeneratedKeys()) {
                    if (resultSet.next()) {
                        appointment.setId(resultSet.getLong(1));
                    }
                }
                return appointment;
            }
        });
    }

    private Appointment update(Appointment appointment) {
        return JdbcUtils.runInTransaction(dataSource, connection -> {
            try (PreparedStatement stmt = connection.prepareStatement(UPDATE)) {
                stmt.setLong(1, appointment.getClientId());
                stmt.setLong(2, appointment.getMasterId());
                stmt.setString(3, appointment.getStatus().name());
                stmt.setDouble(4, appointment.getTotalPrice());
                stmt.setLong(5, appointment.getId());
                stmt.executeUpdate();
                return appointment;
            }
        });
    }

    private List<Appointment> queryList(String sql, Object param) {
        List<Appointment> result = new ArrayList<>();
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setObject(1, param);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    result.add(this.mapToAppointment(resultSet));
                }
            }
        } catch (SQLException e) {
            throw new RepositoryException("Ошибка при выполнении запроса записей", e);
        }
        return result;
    }

    private Appointment mapToAppointment(ResultSet resultSet) throws SQLException {
        return new Appointment(
                resultSet.getLong("id"),
                resultSet.getLong("client_id"),
                resultSet.getLong("master_id"),
                AppointmentStatus.valueOf(resultSet.getString("status")),
                resultSet.getTimestamp("created_at").toLocalDateTime(),
                resultSet.getDouble("total_price")
        );
    }
}
