package org.kata.store.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import org.junit.jupiter.api.Test;

/*
 * TODO: Tests unitarios de Order y de su flujo de estados.
 *
 * Empieza aquí: es la parte sin dependencias, la más fácil para arrancar el ciclo Red -> Green -> Refactor.
 *
 * Ideas de tests (uno por comportamiento, de uno en uno):
 *   - shouldStartInDraftStatus
 *   - shouldMoveFromDraftToProcessed
 *   - shouldNotSkipFromDraftToDispatched
 *   - shouldNotChangeStatusWhenDelivered
 *   - shouldRejectPriceLowerOrEqualThanZero  (prueba con @ParameterizedTest y @ValueSource)
 *
 * Recuerda:
 *   - Patrón AAA: // Arrange, // Act, // Assert.
 *   - Haz un commit en rojo, otro en verde y otro tras refactorizar.
 */
class OrderTest {

    @Test
    public void shouldCreateOrderWithIdUserIdAndPrice() {
        // Arrange
        long id = 10L;
        long userId = 1L;
        double price = 100.54;

        // Act
        Order order = new Order(id, userId, price);

        // Assert
        assertEquals(id, order.getId());
        assertEquals(userId, order.getUserId());
        assertEquals(price, order.getPrice());
    }

    @Test
    public void shouldStartInDraftStatus() {
        // Arrange
        Order order = new Order(1L, 1L, 100.0);

        // Act
        OrderStatus status = order.getStatus();

        // Assert
        assertEquals(OrderStatus.DRAFT, status);
    }

    @Test
    public void shouldMoveFromDraftToProcessed() {
        // Arrange
        Order order = new Order(1L, 1L, 100.0);

        // Act
        order.process();
        OrderStatus status = order.getStatus();

        // Assert
        assertEquals(OrderStatus.PROCESSED, status);
    }

    @Test
    public void shouldNotSkipFromDraftToDispatched() {
        // Arrange
        Order order = new Order(1L, 1L, 100.0);

        // Act & Assert
        assertThrows(IllegalStateException.class, () -> order.dispatch());
    }

    @Test
    public void shouldMoveFromProcessedToDispatched() {
        // Arrange
        Order order = new Order(1L, 1L, 100.0);
        order.process();

        // Act
        order.dispatch();
        OrderStatus status = order.getStatus();

        // Assert
        assertEquals(OrderStatus.DISPATCHED, status);
    }

    @Test
    public void shouldMoveFromDispatchedToDelivered() {
        // Arrange
        Order order = new Order(1L, 1L, 100.0);
        order.process();
        order.dispatch();

        // Act
        order.deliver();
        OrderStatus status = order.getStatus();

        // Assert
        assertEquals(OrderStatus.DELIVERED, status);
    }

    @Test
    public void shouldNotSkipFromProcessedToDelivered() {
        // Arrange
        Order order = new Order(1L, 1L, 100.0);
        order.process();

        // Act & Assert
        assertThrows(IllegalStateException.class, () -> order.deliver());
    }

    @Test
    public void shouldNotMoveFromDispatchedToProcessed() {
        // Arrange
        Order order = new Order(1L, 1L, 100.0);
        order.process();
        order.dispatch();

        // Act & Assert
        assertThrows(IllegalStateException.class, () -> order.process());
    }

    @Test
    public void shouldNotChangeStatusWhenDelivered() {
        // Arrange
        Order order = new Order(1L, 1L, 100.0);
        order.process();
        order.dispatch();
        order.deliver();

        // Act & Assert
        assertThrows(IllegalStateException.class, () -> order.process());
        assertThrows(IllegalStateException.class, () -> order.dispatch());
        assertThrows(IllegalStateException.class, () -> order.deliver());
    }

    @ParameterizedTest
    @ValueSource(doubles = {0.0, -100.0, -0.01})
    public void shouldRejectPriceLowerOrEqualThanZero(double price) {
        // Arrange
        long id = 1L;
        long userId = 1L;

        // Act & Assert
        assertThrows(IllegalArgumentException.class,
            () -> new Order(id, userId, price));
    }
}
