import Navbar from 'react-bootstrap/Navbar';
import Nav from 'react-bootstrap/Nav';
import { useAuth } from '../auth/AuthContext';

// Barra de navegación exclusiva del área de administración.
// App.jsx solo muestra esta barra cuando la ruta es de admin y hay
// una sesión con rol ADMIN.
// En pantallas grandes se muestra como una columna fija a la izquierda.
export default function BarraAdmin({ paginaActual }) {
    const { usuario, cerrarSesion } = useAuth();

    function salir() {
        cerrarSesion();
        window.location.hash = '#/inicio';
    }

    return (
        <Navbar className="colorBarra colorBarraAdmin barraLateral" variant="light" expand={false}>
            <Navbar.Brand href="#/admin">Pasteleria Mil Sabores (Admin)</Navbar.Brand>
            <Nav>
                <Nav.Link href="#/admin" active={paginaActual === 'admin'}>
                    Inicio
                </Nav.Link>
                <Nav.Link href="#/admin/productos" active={paginaActual === 'admin/productos'}>
                    Revision de Productos
                </Nav.Link>
                <Nav.Link href="#/admin/dashboard" active={paginaActual === 'admin/dashboard'}>
                    Dashboard de Administrador
                </Nav.Link>
            </Nav>

            <Nav className="mt-auto w-100">
                <span className="small mb-2 text-white-50">
                    {usuario ? usuario.nombre : ''}
                </span>
                <Nav.Link as="button" type="button" className="botonSalir" onClick={salir}>
                    Cerrar sesión
                </Nav.Link>
            </Nav>
        </Navbar>
    );
}
