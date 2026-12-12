package com.pasteleria.backend.auth;

import com.pasteleria.backend.usuario.Usuario;
import com.pasteleria.backend.usuario.UsuarioRepository;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/* Prueba el ciclo completo: registro, correo de verificación, login,
 * cookies HttpOnly, renovación con rotación y cierre de sesión.
 */
@SpringBootTest
@AutoConfigureMockMvc
class AuthFlowTests {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private UsuarioRepository usuarios;

    @Autowired
    private AuthService authService;

    /* Se reemplaza el envío real de correo para capturar el enlace. */
    @MockitoBean
    private CorreoService correo;

    @Test
    void registroVerificacionLoginYRotacionDeSesion() throws Exception {
        String email = "nueva@prueba.cl";
        usuarios.findByEmailIgnoreCase(email).ifPresent(usuarios::delete);

        mvc.perform(post("/api/auth/register")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nombre":"Nueva Persona","email":"%s","password":"Clave1234"}
                                """.formatted(email)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value(email));

        ArgumentCaptor<String> token = ArgumentCaptor.forClass(String.class);
        verify(correo).enviarVerificacion(any(Usuario.class), token.capture());

        /* Todavía no puede entrar: primero debe verificar el correo. */
        mvc.perform(post("/api/auth/login")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"%s","password":"Clave1234"}
                                """.formatted(email)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.codigo").value("EMAIL_NO_VERIFICADO"));

        mvc.perform(post("/api/auth/reenviar-verificacion")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"%s"}
                                """.formatted(email)))
                .andExpect(status().isAccepted());

        /* El reenvío crea un token nuevo; se usa el último capturado. */
        verify(correo, org.mockito.Mockito.times(2))
                .enviarVerificacion(any(Usuario.class), token.capture());

        mvc.perform(post("/api/auth/verificar")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"token":"%s"}
                                """.formatted(token.getValue())))
                .andExpect(status().isOk());

        MvcResult login = mvc.perform(post("/api/auth/login")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"%s","password":"Clave1234"}
                                """.formatted(email)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.usuario.email").value(email))
                .andExpect(jsonPath("$.usuario.emailVerificado").value(true))
                .andReturn();

        Cookie acceso = login.getResponse().getCookie(CookieService.COOKIE_ACCESO);
        Cookie refresco = login.getResponse().getCookie(CookieService.COOKIE_REFRESCO);

        assertThat(acceso).isNotNull();
        assertThat(acceso.isHttpOnly()).isTrue();
        assertThat(refresco).isNotNull();
        assertThat(refresco.isHttpOnly()).isTrue();

        /* El JWT en la cookie permite entrar a /me sin cabecera Authorization. */
        mvc.perform(get("/api/auth/me").cookie(acceso))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value(email));

        MvcResult renovacion = mvc.perform(post("/api/auth/refresh")
                        .with(csrf())
                        .cookie(refresco))
                .andExpect(status().isOk())
                .andReturn();

        Cookie nuevoRefresco = renovacion.getResponse()
                .getCookie(CookieService.COOKIE_REFRESCO);
        assertThat(nuevoRefresco).isNotNull();
        assertThat(nuevoRefresco.getValue()).isNotEqualTo(refresco.getValue());

        /* Reutilizar un token ya rotado se interpreta como robo y cierra
         * todas las sesiones de la cuenta.
         */
        mvc.perform(post("/api/auth/refresh")
                        .with(csrf())
                        .cookie(refresco))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.codigo").value("SESION_REUTILIZADA"));

        mvc.perform(post("/api/auth/refresh")
                        .with(csrf())
                        .cookie(nuevoRefresco))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void cerrarSesionRevocaElRefreshToken() throws Exception {
        String email = "cierre@prueba.cl";
        usuarios.findByEmailIgnoreCase(email).ifPresent(usuarios::delete);

        mvc.perform(post("/api/auth/register")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nombre":"Cierre Sesión","email":"%s","password":"Clave1234"}
                                """.formatted(email)))
                .andExpect(status().isCreated());

        ArgumentCaptor<String> token = ArgumentCaptor.forClass(String.class);
        verify(correo).enviarVerificacion(any(Usuario.class), token.capture());

        mvc.perform(post("/api/auth/verificar")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"token":"%s"}
                                """.formatted(token.getValue())))
                .andExpect(status().isOk());

        MvcResult login = mvc.perform(post("/api/auth/login")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"%s","password":"Clave1234"}
                                """.formatted(email)))
                .andExpect(status().isOk())
                .andReturn();

        Cookie refresco = login.getResponse().getCookie(CookieService.COOKIE_REFRESCO);

        mvc.perform(post("/api/auth/logout")
                        .with(csrf())
                        .cookie(refresco))
                .andExpect(status().isOk());

        mvc.perform(post("/api/auth/refresh")
                        .with(csrf())
                        .cookie(refresco))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void sinTokenCsrfNoSePuedeCerrarLaSesion() throws Exception {
        mvc.perform(post("/api/auth/logout"))
                .andExpect(status().isForbidden());
    }

    @Test
    void laCookieDeAccesoNoDesactivaLaProteccionCsrf() throws Exception {
        String email = "csrf@prueba.cl";
        usuarios.findByEmailIgnoreCase(email).ifPresent(usuarios::delete);

        mvc.perform(post("/api/auth/register")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nombre":"Csrf Prueba","email":"%s","password":"Clave1234"}
                                """.formatted(email)))
                .andExpect(status().isCreated());

        ArgumentCaptor<String> token = ArgumentCaptor.forClass(String.class);
        verify(correo).enviarVerificacion(any(Usuario.class), token.capture());

        mvc.perform(post("/api/auth/verificar")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"token":"%s"}
                                """.formatted(token.getValue())))
                .andExpect(status().isOk());

        MvcResult login = mvc.perform(post("/api/auth/login")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"%s","password":"Clave1234"}
                                """.formatted(email)))
                .andExpect(status().isOk())
                .andReturn();

        Cookie acceso = login.getResponse().getCookie(CookieService.COOKIE_ACCESO);
        assertThat(acceso).isNotNull();

        /* La cookie autentica la petición, pero no exime del CSRF. */
        mvc.perform(post("/api/auth/logout").cookie(acceso))
                .andExpect(status().isForbidden());
    }

    @Test
    void googleCreaUnaCuentaVerificadaYEnlazaPorCorreo() {
        String email = "google@prueba.cl";
        usuarios.findByEmailIgnoreCase(email).ifPresent(usuarios::delete);

        SesionIniciada primera = authService.loginConGoogle(email, "Persona Google");

        assertThat(primera.usuario().isEmailVerificado()).isTrue();
        assertThat(primera.accessToken()).isNotBlank();
        assertThat(primera.refreshToken()).isNotBlank();

        SesionIniciada segunda = authService.loginConGoogle(email, "Otro Nombre");

        assertThat(segunda.usuario().getId()).isEqualTo(primera.usuario().getId());
        assertThat(usuarios.findByEmailIgnoreCase(email)).isPresent();
    }

    @Test
    void sinCredencialesElBotonDeGoogleQuedaDeshabilitado() throws Exception {
        mvc.perform(get("/api/auth/config"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.googleHabilitado").value(false));
    }

    @Test
    void elAdministradorInicialPuedeEntrar() throws Exception {
        mvc.perform(post("/api/auth/login")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"admin@prueba.cl","password":"Admin1234"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.usuario.rol").value("ADMIN"))
                .andExpect(jsonPath("$.usuario.emailVerificado").value(true));
    }
}
