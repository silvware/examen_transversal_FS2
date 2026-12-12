package com.pasteleria.backend.auth;

import com.pasteleria.backend.error.ApiException;
import com.pasteleria.backend.usuario.Usuario;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;

/* Crea, rota y revoca los refresh tokens.
 *
 * La rotación es importante: cada vez que se usa un refresh token se
 * invalida y se entrega uno nuevo. Si alguien intenta reutilizar un token
 * ya rotado, se cierran todas las sesiones de esa cuenta.
 */
@Service
public class RefreshTokenService {

    private final RefreshTokenRepository tokens;
    private final long diasExpiracion;

    public RefreshTokenService(
            RefreshTokenRepository tokens,
            @Value("${app.refresh.expiration-days:7}") long diasExpiracion) {
        this.tokens = tokens;
        this.diasExpiracion = diasExpiracion;
    }

    @Transactional
    public String crear(Usuario usuario) {
        String valor = TokenUtil.generar();
        Instant expira = Instant.now().plus(Duration.ofDays(diasExpiracion));

        tokens.save(new RefreshToken(TokenUtil.hash(valor), usuario, expira));

        return valor;
    }

    /* noRollbackFor: cuando detectamos un token revocado o expirado también
     * queremos guardar la revocación antes de lanzar el error.
     */
    @Transactional(noRollbackFor = ApiException.class)
    public Rotacion rotar(String valor) {
        RefreshToken actual = tokens.findByTokenHash(TokenUtil.hash(valor))
                .orElseThrow(() -> new ApiException(
                        HttpStatus.UNAUTHORIZED,
                        "Tu sesión expiró. Inicia sesión nuevamente.",
                        "SESION_EXPIRADA"));

        if (actual.isRevocado()) {
            /* Un token ya usado apareció de nuevo: se asume robo y se
             * cierran todas las sesiones activas de la cuenta.
             */
            tokens.revocarTodos(actual.getUsuario());
            throw new ApiException(
                    HttpStatus.UNAUTHORIZED,
                    "La sesión ya no es válida. Inicia sesión nuevamente.",
                    "SESION_REUTILIZADA");
        }

        if (!actual.getExpira().isAfter(Instant.now())) {
            actual.setRevocado(true);
            throw new ApiException(
                    HttpStatus.UNAUTHORIZED,
                    "Tu sesión expiró. Inicia sesión nuevamente.",
                    "SESION_EXPIRADA");
        }

        if (!actual.getUsuario().isActivo()) {
            actual.setRevocado(true);
            throw new ApiException(
                    HttpStatus.UNAUTHORIZED,
                    "La cuenta ya no está disponible.",
                    "CUENTA_INACTIVA");
        }

        actual.setRevocado(true);
        String nuevo = crear(actual.getUsuario());

        return new Rotacion(actual.getUsuario(), nuevo);
    }

    @Transactional
    public void revocar(String valor) {
        if (valor == null || valor.isBlank()) {
            return;
        }

        tokens.findByTokenHash(TokenUtil.hash(valor))
                .ifPresent(token -> token.setRevocado(true));
    }

    public record Rotacion(Usuario usuario, String nuevoToken) {
    }
}
