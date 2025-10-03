package com.lealtad.lealtad_reglas.service.impl;


import com.lealtad.lealtad_reglas.dto.CalculoResponse;
import com.lealtad.lealtad_reglas.dto.CanjeRequest;
import com.lealtad.lealtad_reglas.dto.CanjeResponse;
import com.lealtad.lealtad_reglas.dto.CompraRequest;
import com.lealtad.lealtad_reglas.dto.external.TipoOperacion;
import com.lealtad.lealtad_reglas.dto.external.TransaccionRequest;
import com.lealtad.lealtad_reglas.dto.external.promociones.ConfirmacionCanjeResponse;
import com.lealtad.lealtad_reglas.dto.external.promociones.ValidacionRecompensaResponse;
import com.lealtad.lealtad_reglas.service.ReglasService;
import com.lealtad.lealtad_reglas.service.client.PerfilClient;
import com.lealtad.lealtad_reglas.service.client.PromocionesClient;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ReglasServiceImpl implements ReglasService {

    private final PerfilClient perfilClient;
    private final PromocionesClient promocionesClient;

    @Value("${reglas.puntos-por-moneda:1.0}")
    private double puntosPorMoneda;

    @Value("${reglas.factor-nivel.PLATA:1.0}")
    private double factorPlata;
    @Value("${reglas.factor-nivel.ORO:1.25}")
    private double factorOro;
    @Value("${reglas.factor-nivel.DIAMANTE:1.5}")
    private double factorDiamante;

    private double factorPorNivel(String nivel) {
        if (nivel == null) return factorPlata;
        return switch (nivel.toUpperCase()) {
            case "ORO" -> factorOro;
            case "DIAMANTE" -> factorDiamante;
            default -> factorPlata;
        };
    }

    @Override
    public CalculoResponse procesarCompra(CompraRequest req) {
        int puntosBase = (int) Math.floor(req.monto() * puntosPorMoneda);
        String nivel = "PLATA"; // TODO: cuando tengas nivel real, cámbialo aquí
        double factor = factorPorNivel(nivel);
        int puntosCalculados = (int) Math.floor(puntosBase * factor);

        var txReq = new TransaccionRequest(TipoOperacion.ACUMULACION, puntosCalculados, req.idFactura(), "compra");
        perfilClient.crearTransaccion(req.idCliente(), "acum-" + req.idFactura(), txReq);

        return new CalculoResponse(
                req.idFactura(),
                nivel,
                factor,
                puntosCalculados,
                List.of(new CalculoResponse.Detalle("base:monto", puntosPorMoneda, null))
        );
    }

    @Override
    public CanjeResponse procesarCanje(CanjeRequest req) {
        // 1) BLOQUEO
        var lockTx = new TransaccionRequest(TipoOperacion.BLOQUEO, req.puntosNecesarios(), req.referenciaCanje(), "bloqueo canje");
        perfilClient.crearTransaccion(req.idCliente(), "lock-" + req.referenciaCanje(), lockTx);

        // 2) Validación en Promociones
        ValidacionRecompensaResponse val = promocionesClient.validar(req.idCliente(), req.idRecompensa());
        if (val == null || !val.valida()) {
            var unlockTx = new TransaccionRequest(TipoOperacion.DESBLOQUEO, req.puntosNecesarios(), req.referenciaCanje(), "desbloqueo por rechazo");
            perfilClient.crearTransaccion(req.idCliente(), "unlock-" + req.referenciaCanje(), unlockTx);
            return new CanjeResponse(req.idCliente(), req.idRecompensa(), req.referenciaCanje(), "RECHAZADO",
                    val == null ? "Promociones no disponible" : val.motivo());
        }

        // 3) Confirmación en Promociones
        ConfirmacionCanjeResponse conf = promocionesClient.confirmar(req.idCliente(), req.idRecompensa(), req.referenciaCanje());
        if (conf == null || !"OK".equalsIgnoreCase(conf.estado())) {
            var unlockTx = new TransaccionRequest(TipoOperacion.DESBLOQUEO, req.puntosNecesarios(), req.referenciaCanje(), "desbloqueo por rechazo PR");
            perfilClient.crearTransaccion(req.idCliente(), "unlock-" + req.referenciaCanje(), unlockTx);
            return new CanjeResponse(req.idCliente(), req.idRecompensa(), req.referenciaCanje(), "RECHAZADO",
                    conf == null ? "Promociones no disponible" : conf.mensaje());
        }

        // 4) CANJE
        var canjeTx = new TransaccionRequest(TipoOperacion.CANJE, req.puntosNecesarios(), req.referenciaCanje(), "canje confirmado");
        perfilClient.crearTransaccion(req.idCliente(), "redeem-" + req.referenciaCanje(), canjeTx);

        return new CanjeResponse(req.idCliente(), req.idRecompensa(), req.referenciaCanje(), "CONFIRMADO", "Canje exitoso");
    }
}
