package org.kata.store.domain;

/*
 * Usuario de la tienda.
 *
 * Datos: id, nombre y apellidos.
 *
 * Requisitos (escribe primero el test de cada uno):
 *   - El nombre y los apellidos son obligatorios: ni nulos ni vacíos.
 *   - Si no se cumple, se lanza una excepción con un mensaje claro.
 */
public class User {

    private Long id;
    private String name;
    private String surname;

    public User(long id, String name, String surname) {
        validateRequiredStringField(name, "Name");
        validateRequiredStringField(surname, "Surname");
        this.id = id;
        this.name = name;
        this.surname = surname;
    }

    private void validateRequiredStringField(String value, String fieldName) {
        if (value == null || value.isEmpty()) {
            throw new IllegalArgumentException(
                fieldName + " cannot be null or empty");
        }
    }

    public Long getId() {
        return this.id;
    }

    public String getName() {
        return this.name;
    }

    public String getSurname() {
        return this.surname;
    }
}
