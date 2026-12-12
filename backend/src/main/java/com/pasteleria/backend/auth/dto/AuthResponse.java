package com.pasteleria.backend.auth.dto;

/* Los tokens viajan en cookies HttpOnly, por eso la respuesta solo
 * devuelve los datos públicos del usuario.
 */
public record AuthResponse(UsuarioResponse usuario) {
}
