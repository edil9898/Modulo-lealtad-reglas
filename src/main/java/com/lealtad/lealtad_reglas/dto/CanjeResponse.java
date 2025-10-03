package com.lealtad.lealtad_reglas.dto;

public record CanjeResponse(
        String idCliente,
        String idRecompensa,
        String referenciaCanje,
        String estado,   // BLOQUEADO | CONFIRMADO | RECHAZADO
        String mensaje
) {}
