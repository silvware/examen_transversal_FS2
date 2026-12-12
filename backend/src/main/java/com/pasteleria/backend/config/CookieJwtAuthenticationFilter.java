package com.pasteleria.backend.config;

import com.pasteleria.backend.auth.CookieService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/* Autentica el JWT que viaja en la cookie HttpOnly "acceso".
 *
 * La cookie no se lee con el resolvedor de bearer tokens a propósito:
 * Spring Security excluye del CSRF las peticiones que parecen llevar un
 * bearer token, y eso dejaría sin protección los POST del navegador.
 * Al autenticar la cookie en un filtro aparte, la cabecera Authorization
 * sigue disponible para herramientas externas y el CSRF se aplica a las
 * cookies.
 */
public class CookieJwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtDecoder decoder;
    private final JwtAuthenticationConverter converter;

    public CookieJwtAuthenticationFilter(
            JwtDecoder decoder,
            JwtAuthenticationConverter converter) {
        this.decoder = decoder;
        this.converter = converter;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException {

        if (SecurityContextHolder.getContext().getAuthentication() == null) {
            String token = leerToken(request);

            if (token != null) {
                try {
                    Jwt jwt = decoder.decode(token);
                    Authentication autenticacion = converter.convert(jwt);

                    if (autenticacion != null) {
                        SecurityContext contexto =
                                SecurityContextHolder.createEmptyContext();
                        contexto.setAuthentication(autenticacion);
                        SecurityContextHolder.setContext(contexto);
                    }
                } catch (JwtException | IllegalArgumentException ex) {
                    /* Token vencido o inválido: la petición sigue sin
                     * autenticación y el frontend puede renovar la sesión.
                     */
                }
            }
        }

        filterChain.doFilter(request, response);
    }

    private String leerToken(HttpServletRequest request) {
        Cookie[] cookies = request.getCookies();

        if (cookies == null) {
            return null;
        }

        for (Cookie cookie : cookies) {
            if (CookieService.COOKIE_ACCESO.equals(cookie.getName())
                    && cookie.getValue() != null
                    && !cookie.getValue().isBlank()) {
                return cookie.getValue();
            }
        }

        return null;
    }
}
