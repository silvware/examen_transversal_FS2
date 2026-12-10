import {createRoot} from 'react-dom/client'
import '../css/index.css'
import UserNavBar from '../js/us_ui_'

const sobreNosotros=(
    <div>
        <UserNavBar />
        <>
        </>
        <h1>Sobre Nosotros</h1>
    </div>
);
createRoot(document.getElementById('about_us')).render(
    sobreNosotros
)

/*TODO: mejorar el codigo de esta pagina */