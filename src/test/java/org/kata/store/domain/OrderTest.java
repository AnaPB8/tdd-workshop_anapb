package org.kata.store.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.stream.Stream;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

import org.junit.jupiter.api.Test;

/*
 * Tests unitarios de Order y de su flujo de estados.
 *
 * Empieza aquí: es la parte sin dependencias, la más fácil para arrancar el ciclo Red -> Green -> Refactor.
 *
 * Ideas de tests (uno por comportamiento, de uno en uno):
 *   - shouldStartInDraftStatus
 *   - shouldMoveFromDraftToProcessed (agrupado en shouldAdvanceOrderToNextStatus)
 *   - shouldNotSkipFromDraftToDispatched
 *   - shouldNotChangeStatusWhenDelivered
 *   - shouldRejectPriceLowerOrEqualThanZero  (prueba con @ParameterizedTest y @ValueSource)
 *
 * Tests adicionales implementados:
 *   - shouldCreateOrderWithIdUserIdAndPrice
 *   - shouldAdvanceOrderToNextStatus (hecho usando las 3 transiciones válidas)
 *   - shouldNotSkipFromProcessedToDelivered
 *   - shouldNotMoveFromDispatchedToProcessed
 * 
 * Recuerda:
 *   - Patrón AAA: // Arrange, // Act, // Assert.
 *   - Haz un commit en rojo, otro en verde y otro tras refactorizar.
 */
class OrderTest {

    private Order order;

    @BeforeEach
    public void setUp() {
        // Arrange
        order = new Order(1L, 1L, 100.0);
    }

    @Test
    public void shouldCreateOrderWithIdUserIdAndPrice() {
        // Arrange
        long id = 10L;
        long userId = 1L;
        double price = 100.54;

        // Act
        order = new Order(id, userId, price);

        // Assert
        assertEquals(id, order.getId());
        assertEquals(userId, order.getUserId());
        assertEquals(price, order.getPrice());
    }

    @Test
    public void shouldStartInDraftStatus() {
        // Act
        OrderStatus status = order.getStatus();

        // Assert
        assertEquals(OrderStatus.DRAFT, status);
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
        prepareOrderWithStatus(currentStatus);

        // Act
        changeOrderStatus(nextStatus);

        // Assert
        assertEquals(nextStatus, order.getStatus());
    }

    @Test
    public void shouldNotSkipFromDraftToDispatched() {
        // Act & Assert
        IllegalStateException exception = assertThrows(
            IllegalStateException.class, () -> order.dispatch());
        
        assertEquals("Only processed orders can be dispatched",
            exception.getMessage());
    }

    @Test
    public void shouldNotSkipFromProcessedToDelivered() {
        // Arrange
        order.process();

        // Act & Assert
        IllegalStateException exception = assertThrows(
            IllegalStateException.class, () -> order.deliver());
        
        assertEquals("Only dispatched orders can be delivered",
            exception.getMessage());
    }

    @Test
    public void shouldNotMoveFromDispatchedToProcessed() {
        // Arrange
        order.process();
        order.dispatch();

        // Act & Assert
        IllegalStateException exception = assertThrows(
            IllegalStateException.class, () -> order.process());

        assertEquals("Only draft orders can be processed",
            exception.getMessage());
    }

    @Test
    public void shouldNotChangeStatusWhenDelivered() {
        // Arrange
        order.process();
        order.dispatch();
        order.deliver();

        // Act & Assert
        IllegalStateException processException = assertThrows(
            IllegalStateException.class, () -> order.process());

        assertEquals("Only draft orders can be processed",
            processException.getMessage());

        IllegalStateException dispatchException = assertThrows(
            IllegalStateException.class, () -> order.dispatch());

        assertEquals("Only processed orders can be dispatched",
            dispatchException.getMessage());

        IllegalStateException deliverException = assertThrows(
            IllegalStateException.class, () -> order.deliver());

        assertEquals("Only dispatched orders can be delivered",
            deliverException.getMessage());
    }

    @ParameterizedTest
    @ValueSource(doubles = {0.0, -100.0, -0.01})
    public void shouldRejectPriceLowerOrEqualThanZero(double price) {
        // Arrange
        long id = 1L;
        long userId = 1L;

        // Act & Assert
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class, () -> new Order(id, userId, price));

        assertEquals("Price must be greater than zero",
            exception.getMessage());
    }

    private void prepareOrderWithStatus(OrderStatus status) {
        if (status == OrderStatus.PROCESSED) {
            order.process();
        } else if (status == OrderStatus.DISPATCHED) {
            order.process();
            order.dispatch();
        }
    }

    private void changeOrderStatus(OrderStatus nextStatus) {
        switch (nextStatus) {
            case PROCESSED:
                order.process();
                break;
            case DISPATCHED:
                order.dispatch();
                break;
            case DELIVERED:
                order.deliver();
                break;
            default:
                throw new IllegalArgumentException("Invalid target status");
        }
    }
}
