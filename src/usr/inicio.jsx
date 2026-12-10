import {createRoot} from 'react-dom/client'
import '../index.css'
import UserNavBar from '../js/us_ui_'

const PaginaInicio=(
    <header>
        {/*en el header ira la nav var*/}
        <UserNavBar />
    </header>
);
createRoot(document.getElementById('startpage')).render(
    PaginaInicio
)
/*Subestíme a react, es facil una vez le agarras el ritmo*/
/*TODO: mejorar la pagina de inicio hasta tener algo decente.*/