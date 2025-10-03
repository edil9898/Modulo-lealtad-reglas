package com.lealtad.lealtad_reglas.dto;

import jakarta.validation.constraints.*;
import java.time.OffsetDateTime;
import java.util.List;

public record CompraRequest(
        @NotBlank String idFactura,
        @NotBlank String idCliente,
        @PositiveOrZero double monto,
        @NotNull List<Item> items,
        @NotNull OffsetDateTime fecha
) {
    public record Item(
            @NotBlank String sku,
            @NotBlank String categoria,
            @PositiveOrZero double precio,
            @PositiveOrZero int cantidad
    ) {}
}
