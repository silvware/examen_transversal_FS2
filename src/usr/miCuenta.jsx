import { useAuth } from '../auth/AuthContext';

/* Formatea la fecha de creación de la cuenta. */
function formatearFecha(fecha) {
    const valor = new Date(fecha);

    if (Number.isNaN(valor.getTime())) {
        return 'Sin fecha';
    }

    return valor.toLocaleDateString('es-CL', {
        day: 'numeric',
        month: 'long',
        year: 'numeric',
    });
}

/* Página privada del usuario normal. App.jsx solo la muestra con sesión. */
export default function MiCuenta() {
    const { usuario, cerrarSesion } = useAuth();

    if (!usuario) {
        return null;
    }

    function salir() {
        cerrarSesion();
        window.location.hash = '#/inicio';
    }

    return (
        <section>
            <h1>Mi cuenta</h1>
            <p className="text-muted">
                Estos son los datos guardados en la base de datos.
            </p>

            <div className="card shadow-sm">
                <div className="card-body">
                    <dl className="row mb-0">
                        <dt className="col-sm-3">Nombre</dt>
                        <dd className="col-sm-9">{usuario.nombre}</dd>

                        <dt className="col-sm-3">Correo</dt>
                        <dd className="col-sm-9">
                            {usuario.email}{' '}
                            {usuario.emailVerificado && (
                                <span className="badge text-bg-success">
                                    Verificado
                                </span>
                            )}
                        </dd>

                        <dt className="col-sm-3">Tipo de cuenta</dt>
                        <dd className="col-sm-9">
                            {usuario.rol === 'ADMIN' ? 'Administrador' : 'Usuario'}
                        </dd>

                        <dt className="col-sm-3 mb-0">Miembro desde</dt>
                        <dd className="col-sm-9 mb-0">
                            {formatearFecha(usuario.fechaCreacion)}
                        </dd>
                    </dl>
                </div>
            </div>

            <button className="btn btn-outline-secondary mt-3" type="button" onClick={salir}>
                Cerrar sesión
            </button>
        </section>
    );
}
