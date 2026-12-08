package org.kata.store.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.kata.store.domain.Order;
import org.kata.store.domain.OrderStatus;
import org.kata.store.repository.OrderRepository;
import org.kata.store.repository.UserRepository;

/*
 * TODO: Tests unitarios de OrderService con Mockito.
 *
 * UserRepository y OrderRepository son dependencias: se sustituyen por dobles de prueba.
 *
 * Ideas de tests:
 *   - shouldCreateOrderInDraftForExistingUser      -> stub del usuario existente + verify del save
 *   - shouldRejectOrderForUnknownUser              -> stub: existe = false + assertThrows
 *   - shouldNotSaveOrderWhenUserDoesNotExist       -> verify(orderRepository, never()).save(any())
 *   - shouldRejectOrderWithInvalidPrice
 *   - shouldAdvanceOrderToNextStatus
 *   - shouldRejectInvalidStatusTransition
 *
 * Recuerda la diferencia:
 *   - Stub: la dependencia devuelve un valor fijo y compruebas el resultado (estado).
 *   - Mock: compruebas con verify que el servicio llamó a la dependencia (comportamiento).
 */
class OrderServiceTest {

    @Test
    public void shouldCreateOrderInDraftForExistingUser() {
        // Arrange
        UserRepository userRepository = mock(UserRepository.class);
        OrderRepository orderRepository = mock(OrderRepository.class);
        OrderService orderService = new OrderService(userRepository, orderRepository);

        when(userRepository.existsById(1L)).thenReturn(true);

        // Act
        Order order = orderService.createOrder(10L, 1L, 100.0);

        // Assert
        assertEquals(OrderStatus.DRAFT, order.getStatus());
        verify(orderRepository).save(order);
    }

    @Test
    public void shouldRejectOrderForUnknownUser() {
        // Arrange
        UserRepository userRepository = mock(UserRepository.class);
        OrderRepository orderRepository = mock(OrderRepository.class);
        OrderService orderService = new OrderService(userRepository, orderRepository);

        when(userRepository.existsById(1L)).thenReturn(false);

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            orderService.createOrder(10L, 1L, 100.0);
        });
    }

    @Test
    public void shouldNotSaveOrderWhenUserDoesNotExist() {
        // Arrange
        UserRepository userRepository = mock(UserRepository.class);
        OrderRepository orderRepository = mock(OrderRepository.class);
        OrderService orderService = new OrderService(userRepository, orderRepository);

        when(userRepository.existsById(1L)).thenReturn(false);

        // Act & Assert
        assertThrows(IllegalArgumentException.class,
            () -> orderService.createOrder(10L, 1L, 100.0));
        verify(orderRepository, never()).save(any());
    }

    @ParameterizedTest
    @ValueSource(doubles = {0.0, -100.0, -0.01})
    public void shouldRejectOrderWithInvalidPrice(double price) {
        // Arrange
        UserRepository userRepository = mock(UserRepository.class);
        OrderRepository orderRepository = mock(OrderRepository.class);
        OrderService orderService = new OrderService(userRepository, orderRepository);

        when(userRepository.existsById(1L)).thenReturn(true);

        // Act & Assert
        assertThrows(IllegalArgumentException.class,
            () -> orderService.createOrder(10L, 1L, price));
    }

    static Stream<OrderStatus> validNextStatuses() {
        return Stream.of(
            OrderStatus.PROCESSED,
            OrderStatus.DISPATCHED,
            OrderStatus.DELIVERED);
    }

    @ParameterizedTest
    @MethodSource("validNextStatuses")
    public void shouldAdvanceOrderToNextStatus(OrderStatus nextStatus) {
        // Arrange
        UserRepository userRepository = mock(UserRepository.class);
        OrderRepository orderRepository = mock(OrderRepository.class);
        OrderService orderService = new OrderService(userRepository, orderRepository);

        Order order = new Order(10L, 1L, 100.0);

        if (nextStatus == OrderStatus.DISPATCHED) {
            order.process();
        } else if (nextStatus == OrderStatus.DELIVERED) {
            order.process();
            order.dispatch();
        }

        // Act
        orderService.changeOrderStatus(order, nextStatus);

        // Assert
        assertEquals(nextStatus, order.getStatus());
    }

    static Stream<OrderStatus[]> invalidStatusTransitions() {
        return Stream.of(
            new OrderStatus[]{OrderStatus.DRAFT, OrderStatus.DRAFT},
            new OrderStatus[]{OrderStatus.DRAFT, OrderStatus.DISPATCHED},
            new OrderStatus[]{OrderStatus.DRAFT, OrderStatus.DELIVERED},

            new OrderStatus[]{OrderStatus.PROCESSED, OrderStatus.DRAFT},
            new OrderStatus[]{OrderStatus.PROCESSED, OrderStatus.PROCESSED},
            new OrderStatus[]{OrderStatus.PROCESSED, OrderStatus.DELIVERED},

            new OrderStatus[]{OrderStatus.DISPATCHED, OrderStatus.DRAFT},
            new OrderStatus[]{OrderStatus.DISPATCHED, OrderStatus.PROCESSED},
            new OrderStatus[]{OrderStatus.DISPATCHED, OrderStatus.DISPATCHED},

            new OrderStatus[]{OrderStatus.DELIVERED, OrderStatus.DRAFT},
            new OrderStatus[]{OrderStatus.DELIVERED, OrderStatus.PROCESSED},
            new OrderStatus[]{OrderStatus.DELIVERED, OrderStatus.DISPATCHED},
            new OrderStatus[]{OrderStatus.DELIVERED, OrderStatus.DELIVERED}
        );
    }

    @ParameterizedTest
    @MethodSource("invalidStatusTransitions")
    public void shouldRejectInvalidStatusTransition(
        OrderStatus currentStatus, OrderStatus nextStatus) {
        // Arrange
        UserRepository userRepository = mock(UserRepository.class);
        OrderRepository orderRepository = mock(OrderRepository.class);
        OrderService orderService = new OrderService(userRepository, orderRepository);

        Order order = new Order(10L, 1L, 100.0);

        if (currentStatus == OrderStatus.PROCESSED) {
            order.process();
        } else if (currentStatus == OrderStatus.DISPATCHED) {
            order.process();
            order.dispatch();
        } else if (currentStatus == OrderStatus.DELIVERED) {
            order.process();
            order.dispatch();
            order.deliver();
        }

        // Act & Assert
        assertThrows(IllegalStateException.class,
            () -> orderService.changeOrderStatus(order, nextStatus));
    }
}
