package org.kata.store.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.kata.store.domain.User;
import org.kata.store.repository.UserRepository;

/*
 * Tests unitarios de UserService con Mockito.
 *
 * El UserRepository es una dependencia: aquí se sustituye por un mock, nunca por la implementación real.
 *
 * Ideas de tests:
 *   - shouldSaveNewUser                      -> verify(userRepository).save(...)
 *   - shouldRejectUserWithDuplicatedId       -> stub: when(...).thenReturn(true) + assertThrows
 *   - shouldNotSaveUserWithDuplicatedId      -> verify(userRepository, never()).save(any())
 *
 * Pista: puedes crear los mocks con mock(UserRepository.class) o con
 * @ExtendWith(MockitoExtension.class) y @Mock.
 */
class UserServiceTest {

    private UserRepository userRepository;
    private UserService userService;
    private User user;

    @BeforeEach
    public void setUp() {
        // Arrange
        userRepository = mock(UserRepository.class);
        userService = new UserService(userRepository);
        user = new User(1L, "Marta", "Lopez");
    }

    @Test
    public void shouldSaveNewUser() {
        // Act
        userService.registerUser(user);

        // Assert
        verify(userRepository).save(user);
    }

    @Test
    public void shouldRejectUserWithDuplicatedId() {
        // Arrange
        when(userRepository.existsById(user.getId())).thenReturn(true);

        // Act & Assert
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class, () -> userService.registerUser(user));

        assertEquals("User with id " + user.getId() + " already exists",
            exception.getMessage());
    }

    @Test
    public void shouldNotSaveUserWithDuplicatedId() {
        // Arrange
        when(userRepository.existsById(user.getId())).thenReturn(true);

        // Act & Assert
        assertThrows(IllegalArgumentException.class,
            () -> userService.registerUser(user));
        verify(userRepository, never()).save(any());
    }
}
