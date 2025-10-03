package com.lealtad.lealtad_reglas.dto;

import java.util.List;

public record CalculoResponse(
        String idFactura,
        String nivelAplicado,
        double factorNivel,
        int puntosCalculados,
        List<Detalle> detalles
) {
    public record Detalle(String regla, Double factor, Integer puntosExtra) {}
}
