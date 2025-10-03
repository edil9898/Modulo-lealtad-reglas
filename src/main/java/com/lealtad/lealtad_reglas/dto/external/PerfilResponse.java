package com.lealtad.lealtad_reglas.dto.external;

import java.time.OffsetDateTime;

public record PerfilResponse(
        String idCliente,
        int saldoPuntos,
        int puntosBloqueados,
        OffsetDateTime ultimaActualizacion
) {}
