import Navbar from 'react-bootstrap/Navbar';
import Nav from 'react-bootstrap/Nav';
import colorBarra from '../css/style.css';
// Barra de Navegacion del usuario
export default function UserNavBar() {
    return (
        <Navbar bg="dark" variant="dark">
            <Nav className= "CafeteriaMilSabores">
                <Nav.Link href="../usr/inicio">Inicio</Nav.Link>
                <Nav.Link href="#productos">Productos</Nav.Link>
                <Nav.Link href="../usr/sobreNosotros">Sobre Nosotros</Nav.Link>
            </Nav>
        </Navbar>
    );
};