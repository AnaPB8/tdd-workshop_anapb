package org.kata.store.service;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.kata.store.domain.User;
import org.kata.store.repository.UserRepository;

/*
 * TODO: Tests unitarios de UserService con Mockito.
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

    @Test
    public void shouldSaveNewUser() {
        // Arrange
        UserRepository userRepository = mock(UserRepository.class);
        UserService userService = new UserService(userRepository);
        User user = new User(1L, "Marta", "Lopez");

        // Act
        userService.registerUser(user);

        // Assert
        verify(userRepository).save(user);
    }

    @Test
    public void shouldRejectUserWithDuplicatedId() {
        // Arrange
        UserRepository userRepository = mock(UserRepository.class);
        UserService userService = new UserService(userRepository);
        User user = new User(1L, "Marta", "Lopez");

        when(userRepository.existsById(user.getId())).thenReturn(true);

        // Act & Assert
        assertThrows(IllegalArgumentException.class,
            () -> userService.registerUser(user));
    }

    @Test
    public void shouldNotSaveUserWithDuplicatedId() {
        // Arrange
        UserRepository userRepository = mock(UserRepository.class);
        UserService userService = new UserService(userRepository);
        User user = new User(1L, "Marta", "Lopez");

        when(userRepository.existsById(user.getId())).thenReturn(true);

        // Act & Assert
        assertThrows(IllegalArgumentException.class,
            () -> userService.registerUser(user));
        verify(userRepository, never()).save(any());
    }
}
