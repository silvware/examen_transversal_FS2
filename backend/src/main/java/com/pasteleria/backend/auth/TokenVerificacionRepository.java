package com.pasteleria.backend.auth;

import com.pasteleria.backend.usuario.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface TokenVerificacionRepository
        extends JpaRepository<TokenVerificacion, Long> {

    Optional<TokenVerificacion> findByTokenHash(String tokenHash);

    Optional<TokenVerificacion> findTopByUsuarioOrderByCreadoDesc(Usuario usuario);

    void deleteByUsuario(Usuario usuario);
}
