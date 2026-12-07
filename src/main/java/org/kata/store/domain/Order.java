package org.kata.store.domain;

/*
 * TODO: Pedido de la tienda.
 *
 * Datos: id de pedido, id de usuario, estado (OrderStatus) y precio.
 *
 * Requisitos (escribe primero el test de cada uno):
 *   - Un pedido nuevo empieza en estado DRAFT.
 *   - El precio tiene que ser mayor que 0.
 *   - Cambia de estado siguiendo el flujo descrito en OrderStatus.
 *
 * Pista: para el precio, piensa en los casos límite (0, negativo, decimales).
 * Un @ParameterizedTest te ahorra repetir tests casi iguales.
 */
public class Order {

    private OrderStatus status;

    public Order(long l, long m, double price) {
        if (price <= 0) {
            throw new IllegalArgumentException("Price must be greater than zero");
        }
        this.status = OrderStatus.DRAFT;
    }

    public OrderStatus getStatus() {
        return this.status;
    }

    public void process() {
        changeStatus(OrderStatus.DRAFT, OrderStatus.PROCESSED,
            "Only draft orders can be processed");
    }

    public void dispatch() {
        changeStatus(OrderStatus.PROCESSED, OrderStatus.DISPATCHED,
            "Only processed orders can be dispatched");
    }

    public void deliver() {
        changeStatus(OrderStatus.DISPATCHED, OrderStatus.DELIVERED,
            "Only dispatched orders can be delivered");
    }

    private void changeStatus(OrderStatus expectedStatus,
        OrderStatus newStatus, String errorMessage) {
        
        if (this.status != expectedStatus) {
            throw new IllegalStateException(errorMessage);
        }

        this.status = newStatus;
    }
}
