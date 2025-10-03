package com.lealtad.lealtad_reglas.controller;

import com.lealtad.lealtad_reglas.dto.CalculoResponse;
import com.lealtad.lealtad_reglas.dto.CanjeRequest;
import com.lealtad.lealtad_reglas.dto.CanjeResponse;
import com.lealtad.lealtad_reglas.dto.CompraRequest;
import com.lealtad.lealtad_reglas.service.ReglasService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/v1")
@RequiredArgsConstructor
public class ReglasController {

    private final ReglasService service; // ← inyecta interfaz

    @PostMapping("/acumulacion/procesar")
    public ResponseEntity<CalculoResponse> procesarCompra(@Valid @RequestBody CompraRequest req) {
        var resp = service.procesarCompra(req);
        return ResponseEntity.status(HttpStatus.CREATED).body(resp);
    }

    @PostMapping("/canjes/solicitar")
    public ResponseEntity<CanjeResponse> canjear(@Valid @RequestBody CanjeRequest req) {
        var resp = service.procesarCanje(req);
        var status = "CONFIRMADO".equals(resp.estado()) ? HttpStatus.CREATED : HttpStatus.CONFLICT;
        return ResponseEntity.status(status).body(resp);
    }
}

