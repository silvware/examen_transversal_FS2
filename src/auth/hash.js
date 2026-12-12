/* Lee un parámetro de la parte de consulta del hash.
 * Ejemplo: #/verificar?token=abc devuelve "abc" para "token".
 */
export function parametroHash(nombre) {
    const consulta = window.location.hash.split('?')[1] || '';
    return new URLSearchParams(consulta).get(nombre);
}

/* Quita un parámetro de la consulta del hash sin recargar ni navegar.
 * Se usa para que un aviso de un solo uso no se repita al recargar.
 */
export function quitarParametroHash(nombre) {
    const [ruta, consulta = ''] = window.location.hash.split('?');
    const parametros = new URLSearchParams(consulta);
    parametros.delete(nombre);

    const resto = parametros.toString();
    const nuevoHash = resto ? `${ruta}?${resto}` : ruta;

    window.history.replaceState(null, '', nuevoHash);
}
