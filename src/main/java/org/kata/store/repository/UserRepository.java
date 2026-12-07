package org.kata.store.repository;

import org.kata.store.domain.User;

/*
 * TODO: Almacén de usuarios.
 *
 * Es una dependencia de los servicios: en los tests unitarios de los servicios NO uses una implementación
 * real, sustitúyela por un doble de prueba (mock o stub de Mockito, o un fake escrito a mano).
 *
 * Pista: define solo los métodos que tus tests necesiten (por ejemplo, guardar, buscar por id y
 * comprobar si existe). Para la prueba de integración puedes crear una implementación en memoria
 * o, como extra, una con PostgreSQL probada con Testcontainers.
 */
public interface UserRepository {

    void save(User user);

    boolean existsById(Long id);
}
