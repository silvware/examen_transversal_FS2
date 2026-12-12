package com.pasteleria.backend.auth;

import com.pasteleria.backend.auth.dto.AuthResponse;
import com.pasteleria.backend.auth.dto.LoginRequest;
import com.pasteleria.backend.auth.dto.MensajeResponse;
import com.pasteleria.backend.auth.dto.ReenviarRequest;
import com.pasteleria.backend.auth.dto.RegisterRequest;
import com.pasteleria.backend.auth.dto.RegistroResponse;
import com.pasteleria.backend.auth.dto.UsuarioResponse;
import com.pasteleria.backend.auth.dto.VerificarRequest;
import com.pasteleria.backend.usuario.Usuario;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/* Endpoints de autenticación.
 *
 * Los tokens no se devuelven en el JSON: se escriben como cookies
 * HttpOnly. El frontend no puede leerlos y por eso no puede exponerlos
 * a un script inyectado.
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;
    private final CookieService cookies;
    private final ObjectProvider<ClientRegistrationRepository> registrations;

    public AuthController(
            AuthService authService,
            CookieService cookies,
            ObjectProvider<ClientRegistrationRepository> registrations) {
        this.authService = authService;
        this.cookies = cookies;
        this.registrations = registrations;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public RegistroResponse registrar(@Valid @RequestBody RegisterRequest solicitud) {
        Usuario usuario = authService.registrar(solicitud);

        return new RegistroResponse(
                "Cuenta creada. Revisa tu correo para verificarla.",
                usuario.getEmail());
    }

    @PostMapping("/login")
    public AuthResponse login(
            @Valid @RequestBody LoginRequest solicitud,
            HttpServletResponse response) {
        SesionIniciada sesion = authService.login(solicitud);
        cookies.escribir(response, sesion);

        return new AuthResponse(UsuarioResponse.from(sesion.usuario()));
    }

    @PostMapping("/refresh")
    public AuthResponse refrescar(
            @CookieValue(name = CookieService.COOKIE_REFRESCO, required = false)
            String refreshToken,
            HttpServletResponse response) {
        SesionIniciada sesion = authService.refrescar(refreshToken);
        cookies.escribir(response, sesion);

        return new AuthResponse(UsuarioResponse.from(sesion.usuario()));
    }

    @PostMapping("/logout")
    public MensajeResponse cerrarSesion(
            @CookieValue(name = CookieService.COOKIE_REFRESCO, required = false)
            String refreshToken,
            HttpServletResponse response) {
        authService.cerrarSesion(refreshToken);
        cookies.limpiar(response);

        return new MensajeResponse("Sesión cerrada.");
    }

    @PostMapping("/verificar")
    public MensajeResponse verificar(
            @Valid @RequestBody VerificarRequest solicitud) {
        authService.verificarCorreo(solicitud.token());

        return new MensajeResponse(
                "Correo verificado. Ya puedes iniciar sesión.");
    }

    @PostMapping("/reenviar-verificacion")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public MensajeResponse reenviar(
            @Valid @RequestBody ReenviarRequest solicitud) {
        authService.reenviarVerificacion(solicitud.email());

        return new MensajeResponse(
                "Si el correo existe y no está verificado, enviamos un nuevo enlace.");
    }

    /* El JWT llega en la cookie "acceso" (o en la cabecera Authorization).
     * getName() devuelve el subject del token, que aquí es el correo.
     */
    @GetMapping("/me")
    public UsuarioResponse perfil(JwtAuthenticationToken autenticacion) {
        return authService.perfil(autenticacion.getName());
    }

    /* El frontend consulta este endpoint para saber si mostrar el botón
     * de Google. Solo existe el registro cuando google.properties está
     * configurado.
     */
    @GetMapping("/config")
    public Map<String, Object> configuracion() {
        return Map.of("googleHabilitado", registrations.getIfAvailable() != null);
    }
}
