import {createRoot} from 'react-dom/client'
import '../index.css'
import UserNavBar from '../js/us_ui_'

const sobreNosotros=(
    <header>
        <UserNavBar />
    </header>
);
createRoot(document.getElementById('about_us')).render(
    sobreNosotros
)

/*TODO: mejorar el codigo de esta pagina */