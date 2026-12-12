import Card from 'react-bootstrap/Card';
import Col from 'react-bootstrap/Col';
import Row from 'react-bootstrap/Row';

/* Productos de ejemplo mientras el catálogo real llega desde el back-end. */
const PRODUCTOS_EJEMPLO = [
    {
        nombre: 'Torta de chocolate',
        descripcion: 'Bizcocho húmedo con ganache de chocolate.',
    },
    {
        nombre: 'Cheesecake de frambuesa',
        descripcion: 'Base crocante con una suave cobertura de frambuesa.',
    },
    {
        nombre: 'Cupcakes variados',
        descripcion: 'Porciones individuales ideales para toda ocasión.',
    },
];

/* Página de productos para el usuario. */
export default function PaginaProductos() {
    return (
        <section>
            <h1 className="mb-3">Productos</h1>
            <p className="lead">
                Próximamente podrás ver aquí nuestro catálogo completo de productos.
            </p>
            <Row xs={1} md={3} className="g-4 mt-1">
                {PRODUCTOS_EJEMPLO.map((producto) => (
                    <Col key={producto.nombre}>
                        <Card className="h-100 shadow-sm">
                            <Card.Body>
                                <Card.Title>{producto.nombre}</Card.Title>
                                <Card.Text>{producto.descripcion}</Card.Text>
                            </Card.Body>
                        </Card>
                    </Col>
                ))}
            </Row>
            <p className="text-muted mt-4 mb-0">
                Los productos reales se cargarán desde el back-end.
            </p>
        </section>
    );
}
