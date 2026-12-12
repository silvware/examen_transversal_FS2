package com.pasteleria.backend.auth;

import com.pasteleria.backend.usuario.Usuario;
import jakarta.mail.internet.MimeMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.springframework.web.util.HtmlUtils;

/* Envía el correo de verificación.
 *
 * Si app.mail.enabled=false (por ejemplo en pruebas o antes de configurar
 * Gmail) no se envía nada: el enlace se escribe en el registro del backend.
 */
@Service
public class CorreoService {

    private static final Logger log = LoggerFactory.getLogger(CorreoService.class);

    private final JavaMailSender mailSender;
    private final boolean habilitado;
    private final String remitente;
    private final String urlFrontend;

    public CorreoService(
            JavaMailSender mailSender,
            @Value("${app.mail.enabled:false}") boolean habilitado,
            @Value("${app.mail.from:${spring.mail.username:no-reply@pasteleria.cl}}")
            String remitente,
            @Value("${app.frontend.url:http://localhost:3000}") String urlFrontend) {
        this.mailSender = mailSender;
        this.habilitado = habilitado;
        this.remitente = remitente;
        this.urlFrontend = urlFrontend;
    }

    public void enviarVerificacion(Usuario usuario, String token) {
        String enlace = urlFrontend + "/#/verificar?token=" + token;

        if (!habilitado) {
            log.info("[correo deshabilitado] Verificación para {}: {}",
                    usuario.getEmail(), enlace);
            return;
        }

        try {
            MimeMessage mensaje = mailSender.createMimeMessage();
            /* multipart=true porque se envían dos versiones del mismo
             * mensaje: texto plano y HTML (multipart/alternative).
             */
            MimeMessageHelper helper =
                    new MimeMessageHelper(mensaje, true, "UTF-8");

            helper.setFrom(remitente);
            helper.setTo(usuario.getEmail());
            helper.setSubject("Verifica tu correo - Pastelería Mil Sabores");
            helper.setText(textoPlano(usuario, enlace), textoHtml(usuario, enlace));

            mailSender.send(mensaje);
            log.info("Correo de verificación enviado a {}", usuario.getEmail());
        } catch (Exception ex) {
            /* El registro no debe fallar si el correo no sale: la persona
             * puede pedir un enlace nuevo desde la aplicación.
             */
            log.error("No se pudo enviar el correo de verificación a {}: {}",
                    usuario.getEmail(), ex.getMessage());
        }
    }

    private String textoPlano(Usuario usuario, String enlace) {
        return "Hola " + usuario.getNombre() + ":\n\n"
                + "Gracias por crear tu cuenta en Pastelería Mil Sabores.\n"
                + "Confirma tu correo abriendo este enlace:\n\n"
                + enlace + "\n\n"
                + "El enlace vence en 24 horas.\n"
                + "Si no creaste esta cuenta, ignora este mensaje.";
    }

    private String textoHtml(Usuario usuario, String enlace) {
        String nombre = HtmlUtils.htmlEscape(usuario.getNombre());
        String url = HtmlUtils.htmlEscape(enlace);

        return "<div style=\"font-family: Arial, sans-serif; color: #4a2b12; "
                + "max-width: 520px; margin: 0 auto; padding: 24px;\">"
                + "<h2 style=\"color: #6b3e26;\">Verifica tu correo</h2>"
                + "<p>Hola " + nombre + ":</p>"
                + "<p>Gracias por crear tu cuenta en <strong>Pastelería Mil Sabores</strong>.</p>"
                + "<p>Confirma tu correo con el siguiente botón:</p>"
                + "<p style=\"text-align: center; margin: 28px 0;\">"
                + "<a href=\"" + url + "\" style=\"background: #6b3e26; color: #fff8e7; "
                + "padding: 12px 24px; border-radius: 8px; text-decoration: none; "
                + "font-weight: bold;\">Verificar mi correo</a></p>"
                + "<p style=\"font-size: 13px; color: #6b5a4a;\">"
                + "Si el botón no funciona, copia este enlace en tu navegador:<br>"
                + "<span style=\"word-break: break-all;\">" + url + "</span></p>"
                + "<p style=\"font-size: 13px; color: #6b5a4a;\">"
                + "El enlace vence en 24 horas. Si no creaste esta cuenta, ignora este mensaje.</p>"
                + "</div>";
    }
}
