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

    public Order(long l, long m, double d) {
        this.status = OrderStatus.DRAFT;
    }

    public OrderStatus getStatus() {
        return this.status;
    }

    public void process() {
        if (status != OrderStatus.DRAFT) {
            throw new IllegalStateException("Only draft orders can be processed");
        }
        this.status = OrderStatus.PROCESSED;
    }

    public void dispatch() {
        if (status != OrderStatus.PROCESSED) {
            throw new IllegalStateException("Only processed orders can be dispatched");
        }

        this.status = OrderStatus.DISPATCHED;
    }

    public void deliver() {
        if (status != OrderStatus.DISPATCHED) {
            throw new IllegalStateException("Only dispatched orders can be delivered");
        }
        this.status = OrderStatus.DELIVERED;
    }
}
