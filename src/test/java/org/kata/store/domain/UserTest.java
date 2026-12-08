package org.kata.store.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;

import org.junit.jupiter.api.Test;

/*
 * Tests unitarios de User.
 *
 * Ideas de tests:
 *   - shouldCreateUserWithIdNameAndSurname
 *   - shouldRejectEmptyName    (ver test adicional que lo sustituye)
 *   - shouldRejectNullSurname  (ver test adicional que lo sustituye)
 * 
 * Tests adicionales implementados:
 *   - shouldRejectEmptyOrNullName (@ParameterizedTest y @NullAndEmptySource)
 *   - shouldRejectEmptyOrNullSurname (@ParameterizedTest y @NullAndEmptySource)
 *
 * Pista: assertThrows(...) te devuelve la excepción, así puedes comprobar también su mensaje.
 */
class UserTest {

    @Test
    public void shouldCreateUserWithIdNameAndSurname() {
        // Arrange
        long id = 1L;
        String name = "Marta";
        String surname = "Lopez";

        // Act
        User user = new User(id, name, surname);

        // Assert
        assertEquals(id, user.getId());
        assertEquals(name, user.getName());
        assertEquals(surname, user.getSurname());
    }

    @ParameterizedTest
    @NullAndEmptySource
    public void shouldRejectEmptyOrNullName(String name) {
        // Arrange
        long id = 1L;
        String surname = "Lopez";

        // Act & Assert
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class, () -> new User(id, name, surname));
        assertEquals("Name cannot be null or empty", exception.getMessage());
    }

    @ParameterizedTest
    @NullAndEmptySource
    public void shouldRejectEmptyOrNullSurname(String surname) {
        // Arrange
        long id = 1L;
        String name = "Marta";

        // Act & Assert
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class, () -> new User(id, name, surname));
        assertEquals("Surname cannot be null or empty", exception.getMessage());
    }
}
