package com.pasteleria.backend.auth.dto;

import com.pasteleria.backend.usuario.Usuario;

import java.time.Instant;

public record UsuarioResponse(
        Long id,
        String nombre,
        String email,
        String rol,
        boolean emailVerificado,
        Instant fechaCreacion
) {

    public static UsuarioResponse from(Usuario usuario) {
        return new UsuarioResponse(
                usuario.getId(),
                usuario.getNombre(),
                usuario.getEmail(),
                usuario.getRol().name(),
                usuario.isEmailVerificado(),
                usuario.getFechaCreacion()
        );
    }
}
