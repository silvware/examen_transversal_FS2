import {createRoot} from 'react-dom/client'
import '../css/index.css'
import UserNavBar from '../js/us_ui_'

const PaginaInicio=(
    <div>
        {/*en el header ira la nav var*/}
        <UserNavBar />
        <>
        </>
        <h1>Bienvenido/a a la Pastelería Mil Sabores! {/*Place holder, pienso ponerle una imagen al centro.*/}</h1>
    </div>
);
createRoot(document.getElementById('startpage')).render(
    PaginaInicio
)
export default PaginaInicio 
/*Subestíme a react, es facil una vez le agarras el ritmo*/
/*TODO: mejorar la pagina de inicio hasta tener algo decente.*/