package org.kata.store.repository;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import org.kata.store.domain.User;

public class PostgreSQLUserRepository implements UserRepository {

    private String url;
    private String username;
    private String password;

    public PostgreSQLUserRepository(String url, String username, String password) {
        this.url = url;
        this.username = username;
        this.password = password;

        createTable();
    }

    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, username, password);
    }

    private void createTable() {
        String sql = "CREATE TABLE IF NOT EXISTS users ("
            + "id BIGINT PRIMARY KEY, "
            + "name VARCHAR(255) NOT NULL, "
            + "surname VARCHAR(255) NOT NULL)";

        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.executeUpdate();

        } catch (SQLException e) {
            throw new IllegalStateException("Could not create users table", e);
        }
    }

    @Override
    public void save(User user) {
        String sql = "INSERT INTO users (id, name, surname) VALUES (?, ?, ?)";

        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setLong(1, user.getId());
            statement.setString(2, user.getName());
            statement.setString(3, user.getSurname());

            statement.executeUpdate();

        } catch (SQLException e) {
            throw new IllegalStateException("Could not save user", e);
        }
    }

    @Override
    public boolean existsById(Long id) {
        String sql = "SELECT id FROM users WHERE id = ?";

        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setLong(1, id);

            try (ResultSet result = statement.executeQuery()) {
                return result.next();
            }

        } catch (SQLException e) {
            throw new IllegalStateException("Could not check if user exists", e);
        }
    }
}