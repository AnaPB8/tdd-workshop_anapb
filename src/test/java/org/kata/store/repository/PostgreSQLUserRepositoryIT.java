package org.kata.store.repository;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.kata.store.domain.User;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

/*
 * Extra opcional: prueba de integración con Testcontainers y PostgreSQL.
 *
 * Tests:
 *   - shouldSaveUserInPostgreSQL
 *   - shouldReturnFalseWhenUserDoesNotExist
 *
 */
@Testcontainers
class PostgreSQLUserRepositoryIT {

    @Container
    static PostgreSQLContainer<?> postgres =
        new PostgreSQLContainer<>("postgres:16");

    @Test
    public void shouldSaveUserInPostgreSQL() {
        // Arrange
        PostgreSQLUserRepository repository =
            new PostgreSQLUserRepository(
                postgres.getJdbcUrl(),
                postgres.getUsername(),
                postgres.getPassword());

        User user = new User(1L, "Marta", "Lopez");

        // Act
        repository.save(user);

        // Assert
        assertTrue(repository.existsById(user.getId()));
    }

    @Test
    public void shouldReturnFalseWhenUserDoesNotExist() {
        // Arrange
        PostgreSQLUserRepository repository =
            new PostgreSQLUserRepository(
                postgres.getJdbcUrl(),
                postgres.getUsername(),
                postgres.getPassword());

        // Act
        boolean exists = repository.existsById(99L);

        // Assert
        assertFalse(exists);
    }
}
