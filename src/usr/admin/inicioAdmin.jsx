/* Página de Inicio para administrador. */

/* Datos de ejemplo. Más adelante se reemplazarán por consultas a la
 * base de datos (ventas_totales, dias_trabajados, puesto_trabajo).
 */
const RESUMEN = {
    ventasTotales: 1250000,
    diasTrabajados: 24,
    puestoTrabajo: 'Administrador',
};

/* Formatea un monto como pesos chilenos, por ejemplo: $1.250.000. */
function formatearVentas(monto) {
    return '$' + monto.toLocaleString('es-CL');
}

export default function InicioAdmin() {
    return (
        <div>
            <h1>Panel de Administración</h1>
            <p>Bienvenido/a. Desde aquí puedes administrar la pastelería.</p>

            <div className="card shadow-sm mt-4">
                <div className="card-body">
                    <h2 className="h5 card-title">Resumen de la pastelería</h2>

                    <dl className="row mb-0">
                        <dt className="col-sm-4">Ventas totales</dt>
                        <dd className="col-sm-8 mb-2">
                            {formatearVentas(RESUMEN.ventasTotales)}
                        </dd>

                        <dt className="col-sm-4">Días trabajados</dt>
                        <dd className="col-sm-8 mb-2">{RESUMEN.diasTrabajados} días</dd>

                        <dt className="col-sm-4 mb-0">Puesto de trabajo</dt>
                        <dd className="col-sm-8 mb-0">{RESUMEN.puestoTrabajo}</dd>
                    </dl>
                </div>
            </div>

            <p className="text-muted mt-3 mb-0">
                Datos de ejemplo; se conectarán a la base de datos más adelante.
            </p>
        </div>
    );
}
