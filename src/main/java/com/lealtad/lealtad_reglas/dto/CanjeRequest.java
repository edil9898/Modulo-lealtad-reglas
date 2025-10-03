package com.lealtad.lealtad_reglas.dto;

import jakarta.validation.constraints.*;

public record CanjeRequest(
        @NotBlank String idCliente,
        @NotBlank String idRecompensa,
        @Min(1) int puntosNecesarios,
        @NotBlank String referenciaCanje
) {}
