package com.pasteleria.backend.auth.dto;

/* El registro no inicia sesión: la cuenta debe verificar el correo. */
public record RegistroResponse(String mensaje, String email) {
}
