import { useEffect, useState } from 'react';
import { reenviarVerificacionApi, verificarApi } from '../auth/api';
import { parametroHash } from '../auth/hash';

const MENSAJE_REENVIO =
    'Si el correo existe y no está verificado, enviamos un nuevo enlace.';

/* Página a la que llega el enlace del correo de verificación.
 * El token viaja en el hash: #/verificar?token=...
 */
export default function PaginaVerificar() {
    const token = parametroHash('token');
    const [estado, setEstado] = useState(token ? 'verificando' : 'sin-token');
    const [mensaje, setMensaje] = useState('');
    const [email, setEmail] = useState('');
    const [aviso, setAviso] = useState('');
    const [error, setError] = useState('');
    const [enviando, setEnviando] = useState(false);

    useEffect(() => {
        if (!token) {
            return undefined;
        }

        let vigente = true;

        verificarApi(token)
            .then((datos) => {
                if (!vigente) return;
                setEstado('ok');
                setMensaje(
                    datos?.mensaje ||
                        'Correo verificado. Ya puedes iniciar sesión.'
                );
            })
            .catch((fallo) => {
                if (!vigente) return;
                setEstado('error');
                setMensaje(fallo.message);
            });

        return () => {
            vigente = false;
        };
    }, [token]);

    async function reenviar(evento) {
        evento.preventDefault();
        setAviso('');
        setError('');
        setEnviando(true);

        try {
            const datos = await reenviarVerificacionApi(email);
            setAviso(datos?.mensaje || MENSAJE_REENVIO);
        } catch (fallo) {
            setError(fallo.message);
        } finally {
            setEnviando(false);
        }
    }

    return (
        <section className="formularioAuth">
            {estado === 'verificando' && (
                <>
                    <h1>Verificando tu correo</h1>
                    <p className="text-muted" role="status">
                        Espera un momento mientras confirmamos el enlace...
                    </p>
                </>
            )}

            {estado === 'ok' && (
                <>
                    <h1>Correo verificado</h1>
                    <div className="alert alert-success" role="status">
                        {mensaje}
                    </div>
                    <a className="btn btnChocolate" href="#/login">
                        Iniciar sesión
                    </a>
                </>
            )}

            {(estado === 'error' || estado === 'sin-token') && (
                <>
                    <h1>No pudimos verificar tu correo</h1>
                    <div className="alert alert-danger" role="alert">
                        {estado === 'sin-token'
                            ? 'El enlace no incluye un token de verificación.'
                            : mensaje}
                    </div>

                    <p className="text-muted">
                        Escribe tu correo y te enviaremos un enlace nuevo.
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

                    <form
                        className="card card-body shadow-sm"
                        onSubmit={reenviar}
                    >
                        <label
                            className="form-label"
                            htmlFor="verificar-email"
                        >
                            Correo
                        </label>
                        <input
                            id="verificar-email"
                            className="form-control"
                            type="email"
                            autoComplete="email"
                            value={email}
                            onChange={(evento) => setEmail(evento.target.value)}
                            required
                        />

                        <button
                            className="btn btnChocolate mt-3"
                            type="submit"
                            disabled={enviando}
                        >
                            {enviando
                                ? 'Enviando enlace...'
                                : 'Reenviar enlace'}
                        </button>
                    </form>

                    <p className="mt-3 mb-0">
                        <a href="#/login">Volver a iniciar sesión</a>
                    </p>
                </>
            )}
        </section>
    );
}
