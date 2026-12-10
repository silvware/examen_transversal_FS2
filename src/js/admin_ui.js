import Navbar from 'react-bootstrap/Navbar';
import Nav from 'react-bootstrap/Nav';
// Barra de Navegacion del usuario
export default function AdminNavBar() {
    return (
        <Navbar bg="dark" variant="dark">
            <Navbar.Brand href="../usr/admin/inicioAdmin">Cafeteria Mil Sabores</Navbar.Brand>
                <Nav className= "CafeteriaMilSaboresAdmin">
                    <Nav.Link href="../usr/admin/inicioAdmin">Inicio</Nav.Link>
                    <Nav.Link href="../usr/admin/adminProductos">Revision de Productos</Nav.Link>
                    <Nav.Link href="../usr/admin/dashboardAdmin">Dashboard de Administrador</Nav.Link>
                </Nav>
        </Navbar>
    );
};