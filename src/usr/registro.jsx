import { useState } from 'react';
import { useAuth } from '../auth/AuthContext';
import { reenviarVerificacionApi } from '../auth/api';
import { useToast } from '../js/toast';

/* Formulario público para crear cuentas de usuario normal.
 * Después de crear la cuenta se debe verificar el correo antes de entrar.
 * Las cuentas de administrador no se crean desde aquí.
 */
export default function PaginaRegistro() {
    const { registrar } = useAuth();
    const { mostrar } = useToast();
    const [nombre, setNombre] = useState('');
    const [email, setEmail] = useState('');
    const [password, setPassword] = useState('');
    const [confirmacion, setConfirmacion] = useState('');
    const [error, setError] = useState('');
    const [aviso, setAviso] = useState('');
    const [registrado, setRegistrado] = useState(null);
    const [enviando, setEnviando] = useState(false);
    const [reenviando, setReenviando] = useState(false);

    async function enviar(evento) {
        evento.preventDefault();
        setError('');

        if (password !== confirmacion) {
            setError('Las contraseñas no coinciden.');
            return;
        }

        setEnviando(true);

        try {
            const datos = await registrar(nombre, email, password);
            setRegistrado(datos);
            mostrar('Cuenta creada correctamente. Revisa tu correo.');
        } catch (fallo) {
            setError(fallo.message);
        } finally {
            setEnviando(false);
        }
    }

    async function reenviar() {
        if (!registrado) {
            return;
        }

        setAviso('');
        setReenviando(true);

        try {
            const datos = await reenviarVerificacionApi(registrado.email);
            setAviso(
                datos?.mensaje ||
                    'Si el correo existe y no está verificado, enviamos un nuevo enlace.'
            );
        } catch (fallo) {
            setError(fallo.message);
        } finally {
            setReenviando(false);
        }
    }

    if (registrado) {
        return (
            <section className="formularioAuth">
                <h1>Revisa tu correo</h1>
                <p className="text-muted">
                    Creamos tu cuenta, pero todavía falta confirmar el correo.
                </p>

                <div className="alert alert-success" role="status">
                    {registrado.mensaje}
                </div>

                <p>
                    Enviamos el enlace de verificación a{' '}
                    <strong>{registrado.email}</strong>. Ábrelo para poder
                    iniciar sesión.
                </p>

                {aviso && (
                    <div className="alert alert-info" role="status">
                        {aviso}
                    </div>
                )}

                {error && (
                    <div className="alert alert-danger" role="alert">
                        {error}
                    </div>
                )}

                <button
                    className="btn btn-outline-secondary"
                    type="button"
                    onClick={reenviar}
                    disabled={reenviando}
                >
                    {reenviando ? 'Enviando enlace...' : 'Reenviar enlace'}
                </button>

                <a className="btn btnChocolate ms-2" href="#/login">
                    Ya verifiqué mi correo
                </a>

                <p className="mt-3 mb-0 text-muted small">
                    Revisa también la carpeta de correo no deseado. El enlace
                    vence en 24 horas.
                </p>
            </section>
        );
    }

    return (
        <section className="formularioAuth">
            <h1>Crear cuenta</h1>
            <p className="text-muted">
                Regístrate para tener tu perfil de cliente en la pastelería.
                Te enviaremos un correo para confirmar la cuenta.
            </p>

            {error && (
                <div className="alert alert-danger" role="alert">
                    {error}
                </div>
            )}

            <form className="card card-body shadow-sm" onSubmit={enviar}>
                <label className="form-label" htmlFor="registro-nombre">
                    Nombre
                </label>
                <input
                    id="registro-nombre"
                    className="form-control"
                    type="text"
                    autoComplete="name"
                    value={nombre}
                    onChange={(evento) => setNombre(evento.target.value)}
                    required
                />

                <label className="form-label mt-3" htmlFor="registro-email">
                    Correo
                </label>
                <input
                    id="registro-email"
                    className="form-control"
                    type="email"
                    autoComplete="email"
                    value={email}
                    onChange={(evento) => setEmail(evento.target.value)}
                    required
                />

                <label className="form-label mt-3" htmlFor="registro-password">
                    Contraseña
                </label>
                <input
                    id="registro-password"
                    className="form-control"
                    type="password"
                    autoComplete="new-password"
                    minLength={8}
                    value={password}
                    onChange={(evento) => setPassword(evento.target.value)}
                    required
                />
                <div className="form-text">Mínimo 8 caracteres.</div>

                <label
                    className="form-label mt-3"
                    htmlFor="registro-confirmacion"
                >
                    Repetir contraseña
                </label>
                <input
                    id="registro-confirmacion"
                    className="form-control"
                    type="password"
                    autoComplete="new-password"
                    minLength={8}
                    value={confirmacion}
                    onChange={(evento) => setConfirmacion(evento.target.value)}
                    required
                />

                <button
                    className="btn btnChocolate mt-4"
                    type="submit"
                    disabled={enviando}
                >
                    {enviando ? 'Creando cuenta...' : 'Crear cuenta'}
                </button>
            </form>

            <p className="mt-3 mb-0">
                ¿Ya tienes cuenta? <a href="#/login">Inicia sesión</a>.
            </p>
        </section>
    );
}
