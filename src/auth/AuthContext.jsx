import { createContext, useContext, useEffect, useState } from 'react';
import {
    cerrarSesionApi,
    iniciarSesionApi,
    obtenerConfiguracion,
    obtenerPerfil,
    registrarApi,
} from './api';

/* Versiones anteriores guardaban el JWT en localStorage. Se elimina para
 * que no quede un token viejo accesible a scripts de la página.
 */
try {
    localStorage.removeItem('pasteleria_token');
} catch {
    /* localStorage puede no estar disponible; no es un problema. */
}

/* El contexto guarda la sesión actual. Los tokens viven en cookies
 * HttpOnly, así que aquí solo se conservan los datos públicos del usuario.
 * Cualquier componente puede leerlos con useAuth().
 */
export const AuthContexto = createContext(null);

export function AuthProvider({ children }) {
    const [usuario, setUsuario] = useState(null);
    const [cargando, setCargando] = useState(true);
    const [googleHabilitado, setGoogleHabilitado] = useState(false);

    /* Al cargar la página se pregunta por el perfil. Si el access token
     * expiró, api.js intenta renovarlo con el refresh token. Si no hay
     * sesión, las dos llamadas fallan y se muestra la vista pública.
     */
    useEffect(() => {
        let vigente = true;

        obtenerConfiguracion()
            .then((config) => {
                if (vigente) {
                    setGoogleHabilitado(Boolean(config?.googleHabilitado));
                }
            })
            .catch(() => {
                if (vigente) setGoogleHabilitado(false);
            });

        obtenerPerfil()
            .then((perfil) => {
                if (vigente) setUsuario(perfil);
            })
            .catch(() => {
                if (vigente) setUsuario(null);
            })
            .finally(() => {
                if (vigente) setCargando(false);
            });

        return () => {
            vigente = false;
        };
    }, []);

    async function iniciarSesion(email, password) {
        const datos = await iniciarSesionApi(email, password);
        setUsuario(datos.usuario);
        return datos;
    }

    /* El registro no inicia sesión: primero hay que verificar el correo. */
    async function registrar(nombre, email, password) {
        return registrarApi(nombre, email, password);
    }

    async function cerrarSesion() {
        try {
            await cerrarSesionApi();
        } finally {
            setUsuario(null);
        }
    }

    return (
        <AuthContexto.Provider
            value={{
                usuario,
                cargando,
                googleHabilitado,
                iniciarSesion,
                registrar,
                cerrarSesion,
            }}
        >
            {children}
        </AuthContexto.Provider>
    );
}

export function useAuth() {
    const contexto = useContext(AuthContexto);

    if (!contexto) {
        throw new Error('useAuth debe usarse dentro de AuthProvider.');
    }

    return contexto;
}
