package com.pasteleria.backend.auth;

import com.pasteleria.backend.usuario.Usuario;

/* Resultado interno de un login o una renovación: los dos tokens se
 * escriben como cookies HttpOnly y no se devuelven en el cuerpo JSON.
 */
public record SesionIniciada(
        Usuario usuario,
        String accessToken,
        String refreshToken
) {
}
