package com.pasteleria.backend.auth.google;

import com.pasteleria.backend.auth.AuthService;
import com.pasteleria.backend.auth.CookieService;
import com.pasteleria.backend.auth.SesionIniciada;
import com.pasteleria.backend.error.ApiException;
import com.pasteleria.backend.usuario.Rol;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

/* Cuando Google confirma la identidad, se crea o enlaza la cuenta local
 * y se escribe la misma sesión con cookies que usa el login normal.
 * Después se vuelve al frontend.
 */
@Component
public class GoogleSuccessHandler implements AuthenticationSuccessHandler {

    private final AuthService authService;
    private final CookieService cookies;
    private final String urlFrontend;

    public GoogleSuccessHandler(
            AuthService authService,
            CookieService cookies,
            @Value("${app.frontend.url:http://localhost:3000}") String urlFrontend) {
        this.authService = authService;
        this.cookies = cookies;
        this.urlFrontend = urlFrontend.replaceAll("/$", "");
    }

    @Override
    public void onAuthenticationSuccess(
            HttpServletRequest request,
            HttpServletResponse response,
            Authentication authentication) throws IOException {

        String email = null;
        String nombre = null;

        Object principal = authentication.getPrincipal();

        if (principal instanceof OidcUser oidc) {
            email = oidc.getEmail();
            nombre = oidc.getFullName();
        } else if (principal instanceof OAuth2User usuario) {
            Object valor = usuario.getAttributes().get("email");
            email = valor == null ? null : valor.toString();
            Object nombreGoogle = usuario.getAttributes().get("name");
            nombre = nombreGoogle == null ? null : nombreGoogle.toString();
        }

        if (email == null || email.isBlank()) {
            response.sendRedirect(urlFrontend + "/#/login?google=sin-correo");
            return;
        }

        try {
            SesionIniciada sesion = authService.loginConGoogle(email, nombre);
            cookies.escribir(response, sesion);

            /* Se vuelve a la página que corresponde al rol y se agrega
             * ingreso=google para que el frontend muestre el aviso de
             * bienvenida una sola vez.
             */
            String destino = sesion.usuario().getRol() == Rol.ADMIN
                    ? "admin"
                    : "mi-cuenta";
            response.sendRedirect(
                    urlFrontend + "/#/" + destino + "?ingreso=google");
        } catch (ApiException ex) {
            response.sendRedirect(
                    urlFrontend + "/#/login?google=" + ex.getCodigo());
        }
    }
}
