package com.pasteleria.backend.auth;

import com.pasteleria.backend.auth.dto.LoginRequest;
import com.pasteleria.backend.auth.dto.RegisterRequest;
import com.pasteleria.backend.auth.dto.UsuarioResponse;
import com.pasteleria.backend.error.ApiException;
import com.pasteleria.backend.usuario.Rol;
import com.pasteleria.backend.usuario.Usuario;
import com.pasteleria.backend.usuario.UsuarioRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/* Reglas de negocio del registro, el inicio de sesión, la verificación de
 * correo, la renovación de sesión y el login con Google.
 */
@Service
public class AuthService {

    private final UsuarioRepository usuarios;
    private final PasswordEncoder encoder;
    private final JwtService jwtService;
    private final RefreshTokenService refreshTokens;
    private final VerificacionService verificacion;
    private final CorreoService correo;

    public AuthService(
            UsuarioRepository usuarios,
            PasswordEncoder encoder,
            JwtService jwtService,
            RefreshTokenService refreshTokens,
            VerificacionService verificacion,
            CorreoService correo) {
        this.usuarios = usuarios;
        this.encoder = encoder;
        this.jwtService = jwtService;
        this.refreshTokens = refreshTokens;
        this.verificacion = verificacion;
        this.correo = correo;
    }

    @Transactional
    public Usuario registrar(RegisterRequest solicitud) {
        String email = solicitud.email().trim().toLowerCase();

        if (usuarios.existsByEmailIgnoreCase(email)) {
            throw new ApiException(
                    HttpStatus.CONFLICT,
                    "Ya existe una cuenta con ese correo.",
                    "CORREO_DUPLICADO");
        }

        Usuario usuario = new Usuario(
                solicitud.nombre().trim(),
                email,
                encoder.encode(solicitud.password()),
                Rol.USER);
        usuario.setEmailVerificado(false);

        usuarios.save(usuario);

        String token = verificacion.crear(usuario);
        correo.enviarVerificacion(usuario, token);

        return usuario;
    }

    /* No es readOnly: además de leer, crea el refresh token. */
    @Transactional
    public SesionIniciada login(LoginRequest solicitud) {
        String email = solicitud.email().trim().toLowerCase();

        Usuario usuario = usuarios.findByEmailIgnoreCase(email)
                .filter(Usuario::isActivo)
                .orElseThrow(this::credencialesInvalidas);

        /* Se comprueba la contraseña antes de revelar si la cuenta está
         * verificada, para no filtrar qué correos existen.
         */
        if (!passwordCorrecta(solicitud.password(), usuario)) {
            throw credencialesInvalidas();
        }

        if (!usuario.isEmailVerificado()) {
            throw new ApiException(
                    HttpStatus.FORBIDDEN,
                    "Debes verificar tu correo antes de iniciar sesión.",
                    "EMAIL_NO_VERIFICADO");
        }

        return crearSesion(usuario);
    }

    /* Login con Google: si el correo ya existe se enlaza la cuenta; si no,
     * se crea un usuario sin contraseña. Google ya verificó el correo.
     */
    @Transactional
    public SesionIniciada loginConGoogle(String emailOriginal, String nombre) {
        String email = emailOriginal.trim().toLowerCase();

        Usuario usuario = usuarios.findByEmailIgnoreCase(email)
                .orElseGet(() -> usuarios.save(new Usuario(
                        nombre == null || nombre.isBlank()
                                ? email.substring(0, email.indexOf('@'))
                                : nombre.trim(),
                        email,
                        /* Contraseña aleatoria que nadie conoce: la cuenta
                         * solo se usa con Google, pero la columna sigue
                         * siendo obligatoria en bases de datos antiguas.
                         */
                        encoder.encode(TokenUtil.generar()),
                        Rol.USER)));

        if (!usuario.isActivo()) {
            throw new ApiException(
                    HttpStatus.UNAUTHORIZED,
                    "La cuenta ya no está disponible.",
                    "CUENTA_INACTIVA");
        }

        if (!usuario.isEmailVerificado()) {
            usuario.setEmailVerificado(true);
        }

        return crearSesion(usuario);
    }

    @Transactional(readOnly = true)
    public UsuarioResponse perfil(String email) {
        Usuario usuario = usuarios.findByEmailIgnoreCase(email)
                .filter(Usuario::isActivo)
                .orElseThrow(() -> new ApiException(
                        HttpStatus.UNAUTHORIZED,
                        "La cuenta ya no está disponible.",
                        "CUENTA_INACTIVA"));

        return UsuarioResponse.from(usuario);
    }

    public SesionIniciada refrescar(String refreshToken) {
        if (refreshToken == null || refreshToken.isBlank()) {
            throw new ApiException(
                    HttpStatus.UNAUTHORIZED,
                    "No hay una sesión que renovar.",
                    "SESION_EXPIRADA");
        }

        RefreshTokenService.Rotacion rotacion = refreshTokens.rotar(refreshToken);

        return new SesionIniciada(
                rotacion.usuario(),
                jwtService.generarToken(rotacion.usuario()),
                rotacion.nuevoToken());
    }

    public void cerrarSesion(String refreshToken) {
        refreshTokens.revocar(refreshToken);
    }

    @Transactional
    public void verificarCorreo(String token) {
        verificacion.verificar(token);
    }

    /* Se responde siempre igual para no revelar si un correo existe. */
    @Transactional
    public void reenviarVerificacion(String emailOriginal) {
        String email = emailOriginal.trim().toLowerCase();

        usuarios.findByEmailIgnoreCase(email)
                .filter(Usuario::isActivo)
                .filter(usuario -> !usuario.isEmailVerificado())
                .filter(verificacion::puedeReenviar)
                .ifPresent(usuario -> {
                    String token = verificacion.crear(usuario);
                    correo.enviarVerificacion(usuario, token);
                });
    }

    private SesionIniciada crearSesion(Usuario usuario) {
        return new SesionIniciada(
                usuario,
                jwtService.generarToken(usuario),
                refreshTokens.crear(usuario));
    }

    private boolean passwordCorrecta(String password, Usuario usuario) {
        return usuario.getPasswordHash() != null
                && encoder.matches(password, usuario.getPasswordHash());
    }

    private ApiException credencialesInvalidas() {
        return new ApiException(
                HttpStatus.UNAUTHORIZED,
                "Correo o contraseña incorrectos.",
                "CREDENCIALES_INVALIDAS");
    }
}
