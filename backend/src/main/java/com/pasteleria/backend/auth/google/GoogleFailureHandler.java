package com.pasteleria.backend.auth.google;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

/* Si Google rechaza el acceso o el usuario cancela, se vuelve al login
 * con un código genérico (sin exponer detalles internos).
 */
@Component
public class GoogleFailureHandler implements AuthenticationFailureHandler {

    private final String urlFrontend;

    public GoogleFailureHandler(
            @Value("${app.frontend.url:http://localhost:3000}") String urlFrontend) {
        this.urlFrontend = urlFrontend.replaceAll("/$", "");
    }

    @Override
    public void onAuthenticationFailure(
            HttpServletRequest request,
            HttpServletResponse response,
            AuthenticationException exception) throws IOException {
        response.sendRedirect(urlFrontend + "/#/login?google=error");
    }
}
