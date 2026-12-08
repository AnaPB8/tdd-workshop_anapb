package org.kata.store.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.stream.Stream;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.kata.store.domain.Order;
import org.kata.store.domain.OrderStatus;
import org.kata.store.repository.OrderRepository;
import org.kata.store.repository.UserRepository;

/*
 * Tests unitarios de OrderService con Mockito.
 *
 * UserRepository y OrderRepository son dependencias: se sustituyen por dobles de prueba.
 *
 * Ideas de tests:
 *   - shouldCreateOrderInDraftForExistingUser      -> stub del usuario existente + verify del save
 *   - shouldRejectOrderForUnknownUser              -> stub: existe = false + assertThrows
 *   - shouldNotSaveOrderWhenUserDoesNotExist       -> verify(orderRepository, never()).save(any())
 *   - shouldRejectOrderWithInvalidPrice            -> (hecho usando 3 precios inválidos con @ValueSource)
 *   - shouldAdvanceOrderToNextStatus               -> (hecho usando 3 transiciones válidas con @MethodSource)
 *   - shouldRejectInvalidStatusTransition          -> (hecho usando 13 transiciones inválidas con @MethodSource)
 *
 * Tests adicionales implementados:
 *   - shouldNotSaveOrderWithInvalidPrice (hecho usando 3 precios inválidos con @ValueSource)
 * 
 * Recuerda la diferencia:
 *   - Stub: la dependencia devuelve un valor fijo y compruebas el resultado (estado).
 *   - Mock: compruebas con verify que el servicio llamó a la dependencia (comportamiento).
 */
class OrderServiceTest {

    private UserRepository userRepository;
    private OrderRepository orderRepository;
    private OrderService orderService;

    @BeforeEach
    public void setup() {
        // Arrange
        userRepository = mock(UserRepository.class);
        orderRepository = mock(OrderRepository.class);
        orderService = new OrderService(userRepository, orderRepository);
    }

    @Test
    public void shouldCreateOrderInDraftForExistingUser() {
        // Arrange
        when(userRepository.existsById(1L)).thenReturn(true);

        // Act
        Order order = orderService.createOrder(10L, 1L, 100.0);

        // Assert
        assertEquals(10L, order.getId());
        assertEquals(1L, order.getUserId());
        assertEquals(100.0, order.getPrice());
        assertEquals(OrderStatus.DRAFT, order.getStatus());
        verify(orderRepository).save(order);
    }

    @Test
    public void shouldRejectOrderForUnknownUser() {
        // Arrange
        when(userRepository.existsById(1L)).thenReturn(false);

        // Act & Assert
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> orderService.createOrder(10L, 1L, 100.0));

        assertEquals("User does not exist", exception.getMessage());
    }

    @Test
    public void shouldNotSaveOrderWhenUserDoesNotExist() {
        // Arrange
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
        when(userRepository.existsById(1L)).thenReturn(true);

        // Act & Assert
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> orderService.createOrder(10L, 1L, price));

        assertEquals("Price must be greater than zero",
            exception.getMessage());
    }

    static Stream<OrderStatus[]> validStatusTransitions() {
        return Stream.of(
            new OrderStatus[]{OrderStatus.DRAFT, OrderStatus.PROCESSED},
            new OrderStatus[]{OrderStatus.PROCESSED, OrderStatus.DISPATCHED},
            new OrderStatus[]{OrderStatus.DISPATCHED, OrderStatus.DELIVERED}
        );
    }

    @ParameterizedTest
    @MethodSource("validStatusTransitions")
    public void shouldAdvanceOrderToNextStatus(
        OrderStatus currentStatus, OrderStatus nextStatus) {
        // Arrange
        Order order = createOrderWithStatus(currentStatus);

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
        Order order = createOrderWithStatus(currentStatus);
        String expectedMessage = getExpectedExceptionMessage(nextStatus);

        // Act & Assert
        IllegalStateException exception = assertThrows(
            IllegalStateException.class,
            () -> orderService.changeOrderStatus(order, nextStatus));

        assertEquals(expectedMessage, exception.getMessage());
        assertEquals(currentStatus, order.getStatus());
    }

    private String getExpectedExceptionMessage(OrderStatus nextStatus) {
        switch (nextStatus) {
            case PROCESSED:
                return "Only draft orders can be processed";
            case DISPATCHED:
                return "Only processed orders can be dispatched";
            case DELIVERED:
                return "Only dispatched orders can be delivered";
            default:
                return "Invalid status transition";
        }
    }

    private Order createOrderWithStatus(OrderStatus status) {
        Order order = new Order(10L, 1L, 100.0);
        if (status == OrderStatus.PROCESSED) {
            order.process();
        } else if (status == OrderStatus.DISPATCHED) {
            order.process();
            order.dispatch();
        } else if (status == OrderStatus.DELIVERED) {
            order.process();
            order.dispatch();
            order.deliver();
        }
        return order;
    }

    @ParameterizedTest
    @ValueSource(doubles = {0.0, -100.0, -0.01})
    public void shouldNotSaveOrderWithInvalidPrice(double price) {
        // Arrange
        when(userRepository.existsById(1L)).thenReturn(true);

        // Act & Assert
        assertThrows(IllegalArgumentException.class,
            () -> orderService.createOrder(10L, 1L, price));

        verify(orderRepository, never()).save(any());
    }
}
