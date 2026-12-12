import { useState } from 'react';
import { useAuth } from '../auth/AuthContext';
import { reenviarVerificacionApi, urlLoginGoogle } from '../auth/api';
import { parametroHash } from '../auth/hash';
import { useToast } from '../js/toast';

const MENSAJES_GOOGLE = {
    CUENTA_INACTIVA: 'La cuenta asociada a Google ya no está disponible.',
    'sin-correo': 'Google no entregó un correo. Intenta con otra cuenta.',
    error: 'No se pudo completar el ingreso con Google. Intenta nuevamente.',
};

/* Página de inicio de sesión para usuarios y administradores. */
export default function PaginaLogin() {
    const { usuario, iniciarSesion, googleHabilitado } = useAuth();
    const { mostrar } = useToast();
    const [email, setEmail] = useState('');
    const [password, setPassword] = useState('');
    const [error, setError] = useState('');
    const [errorCodigo, setErrorCodigo] = useState('');
    const [aviso, setAviso] = useState('');
    const [enviando, setEnviando] = useState(false);
    const [reenviando, setReenviando] = useState(false);

    const errorGoogle = MENSAJES_GOOGLE[parametroHash('google')];

    async function enviar(evento) {
        evento.preventDefault();
        setError('');
        setErrorCodigo('');
        setAviso('');
        setEnviando(true);

        try {
            const sesion = await iniciarSesion(email, password);
            mostrar(
                `Bienvenido/a, ${sesion.usuario.nombre}. Sesión iniciada correctamente.`
            );
            window.location.hash =
                sesion.usuario.rol === 'ADMIN' ? '#/admin' : '#/mi-cuenta';
        } catch (fallo) {
            setError(fallo.message);
            setErrorCodigo(fallo.codigo || '');
        } finally {
            setEnviando(false);
        }
    }

    async function reenviar() {
        setError('');
        setAviso('');
        setReenviando(true);

        try {
            const datos = await reenviarVerificacionApi(email);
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

    if (usuario) {
        const destino = usuario.rol === 'ADMIN' ? '#/admin' : '#/mi-cuenta';

        return (
            <section className="formularioAuth">
                <h1>Sesión iniciada</h1>
                <p className="text-muted">
                    Ya estás conectado como {usuario.nombre}.
                </p>
                <a className="btn btnChocolate" href={destino}>
                    Continuar
                </a>
            </section>
        );
    }

    return (
        <section className="formularioAuth">
            <h1>Iniciar sesión</h1>
            <p className="text-muted">
                Ingresa con tu cuenta para ver tu perfil o administrar la
                pastelería.
            </p>

            {errorGoogle && (
                <div className="alert alert-warning" role="alert">
                    {errorGoogle}
                </div>
            )}

            {error && (
                <div className="alert alert-danger" role="alert">
                    {error}
                </div>
            )}

            {aviso && (
                <div className="alert alert-success" role="status">
                    {aviso}
                </div>
            )}

            <form className="card card-body shadow-sm" onSubmit={enviar}>
                <label className="form-label" htmlFor="login-email">
                    Correo
                </label>
                <input
                    id="login-email"
                    className="form-control"
                    type="email"
                    autoComplete="email"
                    value={email}
                    onChange={(evento) => setEmail(evento.target.value)}
                    required
                />

                <label className="form-label mt-3" htmlFor="login-password">
                    Contraseña
                </label>
                <input
                    id="login-password"
                    className="form-control"
                    type="password"
                    autoComplete="current-password"
                    value={password}
                    onChange={(evento) => setPassword(evento.target.value)}
                    required
                />

                <button
                    className="btn btnChocolate mt-4"
                    type="submit"
                    disabled={enviando}
                >
                    {enviando ? 'Ingresando...' : 'Ingresar'}
                </button>

                {errorCodigo === 'EMAIL_NO_VERIFICADO' && (
                    <button
                        className="btn btn-outline-secondary mt-2"
                        type="button"
                        onClick={reenviar}
                        disabled={reenviando || !email}
                    >
                        {reenviando
                            ? 'Enviando enlace...'
                            : 'Reenviar correo de verificación'}
                    </button>
                )}
            </form>

            {googleHabilitado && (
                <>
                    <div className="text-center text-muted my-3">o</div>
                    <a
                        className="btn btn-outline-dark w-100"
                        href={urlLoginGoogle()}
                    >
                        Continuar con Google
                    </a>
                </>
            )}

            <p className="mt-3 mb-0">
                ¿No tienes cuenta? <a href="#/registro">Regístrate</a>.
            </p>
        </section>
    );
}
