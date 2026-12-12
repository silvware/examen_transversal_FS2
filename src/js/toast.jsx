import {
    createContext,
    useCallback,
    useContext,
    useEffect,
    useRef,
    useState,
} from 'react';

/* Aviso temporal que aparece en una esquina y se cierra solo.
 * Se usa para confirmar el registro y el inicio de sesión sin sacar al
 * usuario de la página a la que acaba de entrar.
 */
const ToastContexto = createContext(null);

const DURACION_MS = 5000;

export function ToastProvider({ children }) {
    const [aviso, setAviso] = useState(null);
    const temporizador = useRef(null);

    const cerrar = useCallback(() => {
        if (temporizador.current) {
            clearTimeout(temporizador.current);
            temporizador.current = null;
        }

        setAviso(null);
    }, []);

    const mostrar = useCallback((mensaje) => {
        if (!mensaje) {
            return;
        }

        if (temporizador.current) {
            clearTimeout(temporizador.current);
        }

        setAviso({ mensaje });
        temporizador.current = setTimeout(() => {
            setAviso(null);
            temporizador.current = null;
        }, DURACION_MS);
    }, []);

    /* Si la aplicación se desmonta, no debe quedar un temporizador activo. */
    useEffect(() => {
        return () => {
            if (temporizador.current) {
                clearTimeout(temporizador.current);
            }
        };
    }, []);

    return (
        <ToastContexto.Provider value={{ mostrar, cerrar }}>
            {children}

            <div className="zonaToast">
                {aviso && (
                    <div className="toast show toastPasteleria" role="status">
                        <div className="toast-header">
                            <strong className="me-auto">
                                Pastelería Mil Sabores
                            </strong>
                            <button
                                type="button"
                                className="btn-close"
                                aria-label="Cerrar aviso"
                                onClick={cerrar}
                            />
                        </div>
                        <div className="toast-body">{aviso.mensaje}</div>
                    </div>
                )}
            </div>
        </ToastContexto.Provider>
    );
}

export function useToast() {
    const contexto = useContext(ToastContexto);

    if (!contexto) {
        throw new Error('useToast debe usarse dentro de ToastProvider.');
    }

    return contexto;
}
