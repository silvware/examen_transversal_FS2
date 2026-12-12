package com.pasteleria.backend.auth;

import com.pasteleria.backend.error.ApiException;
import com.pasteleria.backend.usuario.Usuario;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;

/* Crea y valida los enlaces de verificación de correo. */
@Service
public class VerificacionService {

    private final TokenVerificacionRepository tokens;
    private final long horasExpiracion;
    private final long segundosEspera;

    public VerificacionService(
            TokenVerificacionRepository tokens,
            @Value("${app.verification.expiration-hours:24}") long horasExpiracion,
            @Value("${app.verification.cooldown-seconds:60}") long segundosEspera) {
        this.tokens = tokens;
        this.horasExpiracion = horasExpiracion;
        this.segundosEspera = segundosEspera;
    }

    /* Reemplaza cualquier enlace anterior de la misma cuenta. */
    @Transactional
    public String crear(Usuario usuario) {
        tokens.deleteByUsuario(usuario);

        String valor = TokenUtil.generar();
        Instant expira = Instant.now().plus(Duration.ofHours(horasExpiracion));

        tokens.save(new TokenVerificacion(
                TokenUtil.hash(valor), usuario, expira));

        return valor;
    }

    @Transactional
    public Usuario verificar(String valor) {
        TokenVerificacion token = tokens.findByTokenHash(TokenUtil.hash(valor))
                .orElseThrow(() -> new ApiException(
                        HttpStatus.BAD_REQUEST,
                        "El enlace de verificación no es válido.",
                        "TOKEN_INVALIDO"));

        /* Si el enlace se abre dos veces (por ejemplo, al recargar la
         * página), la segunda visita no es un error: la cuenta ya está
         * verificada y se responde igual.
         */
        if (token.isUsado()) {
            if (token.getUsuario().isEmailVerificado()) {
                return token.getUsuario();
            }

            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "Este enlace ya fue utilizado. Puedes iniciar sesión.",
                    "TOKEN_USADO");
        }

        if (!token.getExpira().isAfter(Instant.now())) {
            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "El enlace expiró. Pide uno nuevo desde la página de verificación.",
                    "TOKEN_EXPIRADO");
        }

        token.setUsado(true);
        Usuario usuario = token.getUsuario();
        usuario.setEmailVerificado(true);

        return usuario;
    }

    @Transactional(readOnly = true)
    public boolean puedeReenviar(Usuario usuario) {
        return tokens.findTopByUsuarioOrderByCreadoDesc(usuario)
                .map(token -> token.getCreado()
                        .plusSeconds(segundosEspera)
                        .isBefore(Instant.now()))
                .orElse(true);
    }
}
