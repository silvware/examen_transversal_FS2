package com.pasteleria.backend.auth;

import com.pasteleria.backend.usuario.Usuario;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;

/* Genera los tokens JWT firmados con HMAC-SHA256. */
@Service
public class JwtService {

    private final JwtEncoder encoder;
    private final long minutosExpiracion;

    public JwtService(
            JwtEncoder encoder,
            @Value("${app.jwt.expiration-minutes:15}") long minutosExpiracion) {
        this.encoder = encoder;
        this.minutosExpiracion = minutosExpiracion;
    }

    public String generarToken(Usuario usuario) {
        Instant ahora = Instant.now();

        JwtClaimsSet datos = JwtClaimsSet.builder()
                .issuer("pasteleria-backend")
                .issuedAt(ahora)
                .expiresAt(ahora.plus(Duration.ofMinutes(minutosExpiracion)))
                .subject(usuario.getEmail())
                .claim("rol", usuario.getRol().name())
                .claim("nombre", usuario.getNombre())
                .build();

        JwsHeader cabecera = JwsHeader.with(MacAlgorithm.HS256).type("JWT").build();

        return encoder.encode(JwtEncoderParameters.from(cabecera, datos)).getTokenValue();
    }
}
