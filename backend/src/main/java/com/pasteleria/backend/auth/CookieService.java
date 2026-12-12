package com.pasteleria.backend.auth;

import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Service;

import java.time.Duration;

/* Escribe y borra las cookies de sesión.
 *
 * - acceso: JWT de corta duración, HttpOnly, disponible para toda la API.
 * - refresco: token opaco, HttpOnly, enviado solo a /api/auth.
 *
 * SameSite=Lax funciona en localhost porque el frontend (3000) y el
 * backend (8080) comparten el mismo sitio. En un despliegue con dominios
 * distintos habría que usar SameSite=None y Secure=true.
 */
@Service
public class CookieService {

    public static final String COOKIE_ACCESO = "acceso";
    public static final String COOKIE_REFRESCO = "refresco";

    private static final String PATH_ACCESO = "/";
    private static final String PATH_REFRESCO = "/api/auth";

    private final boolean secure;
    private final Duration duracionAcceso;
    private final Duration duracionRefresco;

    public CookieService(
            @Value("${app.cookies.secure:false}") boolean secure,
            @Value("${app.jwt.expiration-minutes:15}") long minutosAcceso,
            @Value("${app.refresh.expiration-days:7}") long diasRefresco) {
        this.secure = secure;
        this.duracionAcceso = Duration.ofMinutes(minutosAcceso);
        this.duracionRefresco = Duration.ofDays(diasRefresco);
    }

    public void escribir(HttpServletResponse response, SesionIniciada sesion) {
        response.addHeader(HttpHeaders.SET_COOKIE, crear(
                COOKIE_ACCESO, sesion.accessToken(), PATH_ACCESO,
                duracionAcceso, true).toString());

        response.addHeader(HttpHeaders.SET_COOKIE, crear(
                COOKIE_REFRESCO, sesion.refreshToken(), PATH_REFRESCO,
                duracionRefresco, true).toString());
    }

    public void limpiar(HttpServletResponse response) {
        response.addHeader(HttpHeaders.SET_COOKIE, crear(
                COOKIE_ACCESO, "", PATH_ACCESO, Duration.ZERO, true).toString());

        response.addHeader(HttpHeaders.SET_COOKIE, crear(
                COOKIE_REFRESCO, "", PATH_REFRESCO, Duration.ZERO, true).toString());
    }

    private ResponseCookie crear(
            String nombre,
            String valor,
            String path,
            Duration maxAge,
            boolean httpOnly) {
        return ResponseCookie.from(nombre, valor)
                .httpOnly(httpOnly)
                .secure(secure)
                .sameSite("Lax")
                .path(path)
                .maxAge(maxAge)
                .build();
    }
}
