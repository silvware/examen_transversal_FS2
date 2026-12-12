/* Página de inicio del usuario: blog de solo lectura. */

/* Las entradas están escritas directamente en el código por ahora.
 * Más adelante se obtendrán desde la base de datos. Esta página solo
 * muestra información: no tiene formularios ni controles de edición.
 */
const ENTRADAS_BLOG = [
    {
        id: 1,
        titulo: 'Nuevos sabores para esta temporada',
        fecha: '8 de diciembre de 2026',
        contenido:
            'Este mes sumamos nuevas tortas y postres de temporada a nuestra vitrina. ' +
            'Puedes encontrar torta de frutos rojos, galletas de canela y nuestro ' +
            'clásico pan de Pascua, horneado todas las mañanas.',
    },
    {
        id: 2,
        titulo: 'Así preparamos una torta personalizada',
        fecha: '1 de diciembre de 2026',
        contenido:
            'Cada torta personalizada comienza con una conversación sobre el sabor, ' +
            'el tamaño y la decoración que buscas. Luego horneamos, rellenamos y ' +
            'decoramos a mano para que el resultado sea único.',
    },
    {
        id: 3,
        titulo: 'Un agradecimiento a nuestros clientes',
        fecha: '24 de noviembre de 2026',
        contenido:
            'Gracias por acompañarnos durante este año. Cada pedido y cada visita ' +
            'nos ayudan a seguir mejorando nuestras recetas y a mantener vivo el ' +
            'cariño por la pastelería artesanal.',
    },
];

export default function PaginaInicio() {
    return (
        <section>
            <header className="heroPasteleria text-center mb-4">
                <h1 className="display-5 fw-bold">Bienvenido/a a la pastelería mil sabores!</h1>
                <p className="lead mt-3 mb-0">
                    Historias, sabores y noticias de nuestra cocina.
                </p>
            </header>

            {ENTRADAS_BLOG.map((entrada) => (
                <article key={entrada.id} className="entradaBlog">
                    <h2>{entrada.titulo}</h2>
                    <p className="fechaBlog">{entrada.fecha}</p>
                    <p className="mb-0">{entrada.contenido}</p>
                </article>
            ))}
        </section>
    );
}
