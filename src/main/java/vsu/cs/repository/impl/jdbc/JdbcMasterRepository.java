package vsu.cs.repository.impl.jdbc;

import vsu.cs.db.transaction.JdbcUtils;
import vsu.cs.domain.Master;
import vsu.cs.exception.RepositoryException;
import vsu.cs.repository.MasterRepository;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class JdbcMasterRepository implements MasterRepository {
    private final DataSource dataSource;

    private static final String FIND_BY_ID = "SELECT id, full_name, specialization, experience_years FROM masters WHERE id = ?";
    private static final String FIND_ALL = "SELECT id, full_name, specialization, experience_years FROM masters ORDER BY id";
    private static final String DELETE_BY_ID = "DELETE FROM masters WHERE id = ?";
    private static final String EXISTS_BY_ID = "SELECT 1 FROM masters WHERE id = ?";
    private static final String INSERT = "INSERT INTO masters (full_name, specialization, experience_years) VALUES (?, ?, ?)";
    private static final String UPDATE = "UPDATE masters SET full_name = ?, specialization = ?, experience_years = ? WHERE id = ?";

    public JdbcMasterRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public Master save(Master master) {
        if (master.getId() == null) {
            return this.insert(master);
        }
        return this.update(master);
    }

    @Override
    public Optional<Master> findById(Long id) {
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(FIND_BY_ID)) {
            statement.setLong(1, id);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return Optional.of(this.mapToMaster(resultSet));
                }
            }
        } catch (SQLException e) {
            throw new RepositoryException("Ошибка при поиске мастера по id: " + id, e);
        }
        return Optional.empty();
    }

    @Override
    public List<Master> findAll() {
        List<Master> result = new ArrayList<>();
        try (Connection connection = dataSource.getConnection();
             Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(FIND_ALL)) {
            while (resultSet.next()) {
                result.add(this.mapToMaster(resultSet));
            }
        } catch (SQLException e) {
            throw new RepositoryException("Ошибка при получении списка мастеров", e);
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
            throw new RepositoryException("Ошибка при проверке существования мастера: " + id, e);
        }
    }

    private Master insert(Master master) {
        return JdbcUtils.runInTransaction(dataSource, connection -> {
            try (PreparedStatement stmt = connection.prepareStatement(INSERT, Statement.RETURN_GENERATED_KEYS)) {
                stmt.setString(1, master.getFullName());
                stmt.setString(2, master.getSpecialization());
                stmt.setInt(3, master.getExperienceYears());
                stmt.executeUpdate();
                try (ResultSet resultSet = stmt.getGeneratedKeys()) {
                    if (resultSet.next()) {
                        master.setId(resultSet.getLong(1));
                    }
                }
                return master;
            }
        });
    }

    private Master update(Master master) {
        return JdbcUtils.runInTransaction(dataSource, connection -> {
            try (PreparedStatement stmt = connection.prepareStatement(UPDATE)) {
                stmt.setString(1, master.getFullName());
                stmt.setString(2, master.getSpecialization());
                stmt.setInt(3, master.getExperienceYears());
                stmt.setLong(4, master.getId());
                stmt.executeUpdate();
                return master;
            }
        });
    }

    private Master mapToMaster(ResultSet resultSet) throws SQLException {
        return new Master(
                resultSet.getLong("id"),
                resultSet.getString("full_name"),
                resultSet.getString("specialization"),
                resultSet.getInt("experience_years")
        );
    }
}
