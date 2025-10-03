package com.lealtad.lealtad_reglas.dto.external;

public record TransaccionRequest(
        TipoOperacion tipo,
        int puntos,
        String referencia,
        String motivo
) {}
