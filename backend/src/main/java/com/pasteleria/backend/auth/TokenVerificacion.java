package com.pasteleria.backend.auth;

import com.pasteleria.backend.usuario.Usuario;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.Instant;

/* Enlace de un solo uso enviado por correo para verificar la cuenta. */
@Entity
@Table(name = "tokens_verificacion")
public class TokenVerificacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "token_hash", nullable = false, unique = true, length = 64)
    private String tokenHash;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @Column(nullable = false)
    private Instant expira;

    @Column(nullable = false)
    private boolean usado = false;

    @Column(nullable = false, updatable = false)
    private Instant creado = Instant.now();

    public TokenVerificacion() {
    }

    public TokenVerificacion(String tokenHash, Usuario usuario, Instant expira) {
        this.tokenHash = tokenHash;
        this.usuario = usuario;
        this.expira = expira;
    }

    public Long getId() {
        return id;
    }

    public String getTokenHash() {
        return tokenHash;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public Instant getExpira() {
        return expira;
    }

    public boolean isUsado() {
        return usado;
    }

    public void setUsado(boolean usado) {
        this.usado = usado;
    }

    public Instant getCreado() {
        return creado;
    }
}
