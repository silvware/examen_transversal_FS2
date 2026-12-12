package com.pasteleria.backend.auth.dto;

import jakarta.validation.constraints.NotBlank;

public record VerificarRequest(

        @NotBlank(message = "Falta el token de verificación.")
        String token
) {
}
