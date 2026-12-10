import Navbar from 'react-bootstrap/Navbar';
import Nav from 'react-bootstrap/Nav';
// Barra de Navegacion del usuario
export default function UserNavBar() {
    return (
        <Navbar bg="dark" variant="dark">
            <Navbar.Brand href="../usr/inicio">Cafeteria Mil Sabores</Navbar.Brand>
                <Nav className= "CafeteriaMilSabores">
                    <Nav.Link href="../usr/inicio">Inicio</Nav.Link>
                    <Nav.Link href="#productos">Productos</Nav.Link>
                    <Nav.Link href="../usr/sobreNosotros">Sobre Nosotros</Nav.Link>
                </Nav>
        </Navbar>
    );
};