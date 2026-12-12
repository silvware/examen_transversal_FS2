package com.pasteleria.backend.error;

import org.springframework.http.HttpStatus;

/* Error de negocio con el código HTTP y un código corto que el frontend
 * puede usar para decidir qué mostrar (por ejemplo, correo sin verificar).
 */
public class ApiException extends RuntimeException {

    private final HttpStatus estado;
    private final String codigo;

    public ApiException(HttpStatus estado, String mensaje) {
        this(estado, mensaje, null);
    }

    public ApiException(HttpStatus estado, String mensaje, String codigo) {
        super(mensaje);
        this.estado = estado;
        this.codigo = codigo;
    }

    public HttpStatus getEstado() {
        return estado;
    }

    public String getCodigo() {
        return codigo;
    }
}
