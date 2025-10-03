package com.lealtad.lealtad_reglas.service;


import com.lealtad.lealtad_reglas.dto.CalculoResponse;
import com.lealtad.lealtad_reglas.dto.CanjeRequest;
import com.lealtad.lealtad_reglas.dto.CanjeResponse;
import com.lealtad.lealtad_reglas.dto.CompraRequest;

public interface ReglasService {
    CalculoResponse procesarCompra(CompraRequest req);
    CanjeResponse procesarCanje(CanjeRequest req);
}
