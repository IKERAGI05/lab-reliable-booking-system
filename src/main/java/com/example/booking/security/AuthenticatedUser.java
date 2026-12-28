package com.example.booking.security;

import java.security.Principal;

/**
 * Identidad del usuario autenticado, derivada del claim {@code sub} del JWT.
 * Implementa {@link Principal} para que los controladores puedan inyectarlo
 * como parámetro {@code java.security.Principal}.
 */
public record AuthenticatedUser(String id) implements Principal {

    @Override
    public String getName() {
        return id;
    }
}
