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

/* Token opaco de larga duración. En la base de datos solo se guarda su
 * hash, nunca el valor que viaja en la cookie.
 */
@Entity
@Table(name = "refresh_tokens")
public class RefreshToken {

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
    private boolean revocado = false;

    @Column(nullable = false, updatable = false)
    private Instant creado = Instant.now();

    public RefreshToken() {
    }

    public RefreshToken(String tokenHash, Usuario usuario, Instant expira) {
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

    public boolean isRevocado() {
        return revocado;
    }

    public void setRevocado(boolean revocado) {
        this.revocado = revocado;
    }

    public Instant getCreado() {
        return creado;
    }
}
