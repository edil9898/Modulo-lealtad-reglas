package com.lealtad.lealtad_reglas.dto.external.promociones;

public record ValidacionRecompensaResponse(
        String idRecompensa, boolean valida, String motivo
) {}
