package com.pasteleria.backend.auth.google;

import com.pasteleria.backend.auth.AuthService;
import com.pasteleria.backend.auth.CookieService;
import com.pasteleria.backend.auth.SesionIniciada;
import com.pasteleria.backend.usuario.Rol;
import com.pasteleria.backend.usuario.Usuario;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/* Comprueba que el regreso de Google lleva al frontend a la página del rol
 * y con el parámetro que muestra el aviso de bienvenida una sola vez.
 */
class GoogleSuccessHandlerTests {

    private final AuthService authService = mock(AuthService.class);
    private final CookieService cookies = mock(CookieService.class);
    private final GoogleSuccessHandler handler = new GoogleSuccessHandler(
            authService, cookies, "http://localhost:3000");

    @Test
    void unUsuarioNormalVuelveAMiCuentaConElAvisoDeIngreso() throws Exception {
        probarRedireccion(Rol.USER, "mi-cuenta");
    }

    @Test
    void unAdministradorVuelveAlPanelConElAvisoDeIngreso() throws Exception {
        probarRedireccion(Rol.ADMIN, "admin");
    }

    private void probarRedireccion(Rol rol, String destino) throws Exception {
        Usuario usuario = new Usuario(
                "Persona de Prueba",
                "persona@prueba.cl",
                "hash-de-prueba",
                rol);
        usuario.setEmailVerificado(true);

        SesionIniciada sesion = new SesionIniciada(
                usuario, "access-de-prueba", "refresh-de-prueba");

        when(authService.loginConGoogle(
                "persona@prueba.cl", "Persona de Prueba")).thenReturn(sesion);

        OidcUser principal = mock(OidcUser.class);
        when(principal.getEmail()).thenReturn("persona@prueba.cl");
        when(principal.getFullName()).thenReturn("Persona de Prueba");

        Authentication autenticacion = mock(Authentication.class);
        when(autenticacion.getPrincipal()).thenReturn(principal);

        MockHttpServletRequest request = new MockHttpServletRequest();
        MockHttpServletResponse response = new MockHttpServletResponse();

        handler.onAuthenticationSuccess(request, response, autenticacion);

        assertThat(response.getRedirectedUrl()).isEqualTo(
                "http://localhost:3000/#/" + destino + "?ingreso=google");
        verify(cookies).escribir(response, sesion);
    }
}
