package com.pasteleria.backend.config;

import com.pasteleria.backend.usuario.Rol;
import com.pasteleria.backend.usuario.Usuario;
import com.pasteleria.backend.usuario.UsuarioRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/* Crea una cuenta de administrador la primera vez que arranca el backend.
 * Las cuentas de usuario normal se crean desde el formulario de registro.
 */
@Component
public class AdministradorInicial implements CommandLineRunner {

    private final UsuarioRepository usuarios;
    private final PasswordEncoder encoder;

    private final String nombre;
    private final String email;
    private final String password;

    public AdministradorInicial(
            UsuarioRepository usuarios,
            PasswordEncoder encoder,
            @Value("${app.admin.nombre:Administrador}") String nombre,
            @Value("${app.admin.email}") String email,
            @Value("${app.admin.password}") String password) {
        this.usuarios = usuarios;
        this.encoder = encoder;
        this.nombre = nombre;
        this.email = email;
        this.password = password;
    }

    @Override
    public void run(String... args) {
        String correo = email.trim().toLowerCase();

        /* Si la cuenta ya existe (por ejemplo, de una versión anterior),
         * se asegura de que quede verificada para poder iniciar sesión.
         */
        var existente = usuarios.findByEmailIgnoreCase(correo);
        if (existente.isPresent()) {
            Usuario admin = existente.get();
            if (!admin.isEmailVerificado()) {
                admin.setEmailVerificado(true);
                usuarios.save(admin);
                System.out.println("[seed] Correo del administrador marcado como verificado: " + correo);
            }
            return;
        }

        Usuario admin = new Usuario(
                nombre,
                correo,
                encoder.encode(password),
                Rol.ADMIN);
        admin.setEmailVerificado(true);

        usuarios.save(admin);

        System.out.println("[seed] Cuenta de administrador creada: " + correo);
    }
}
