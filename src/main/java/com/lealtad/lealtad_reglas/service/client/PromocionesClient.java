package com.lealtad.lealtad_reglas.service.client;


import com.lealtad.lealtad_reglas.dto.external.promociones.ConfirmacionCanjeRequest;
import com.lealtad.lealtad_reglas.dto.external.promociones.ConfirmacionCanjeResponse;
import com.lealtad.lealtad_reglas.dto.external.promociones.ValidacionRecompensaResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
@RequiredArgsConstructor
public class PromocionesClient {

    private final RestTemplate rt;

    @Value("${clients.promociones.base-url}")
    private String baseUrl;

    @Value("${clients.promociones.mock-enabled:true}")
    private boolean mock;

    public ValidacionRecompensaResponse validar(String idCliente, String idRecompensa) {
        if (mock) return new ValidacionRecompensaResponse(idRecompensa, true, null);
        var url = baseUrl + "/v1/recompensas/" + idRecompensa + "/validacion?idCliente=" + idCliente;
        return rt.getForObject(url, ValidacionRecompensaResponse.class);
    }

    public ConfirmacionCanjeResponse confirmar(String idCliente, String idRecompensa, String referenciaCanje) {
        if (mock) return new ConfirmacionCanjeResponse("OK", "Canje confirmado (mock)");
        var url = baseUrl + "/v1/canjes/confirmar";
        var req = new ConfirmacionCanjeRequest(idCliente, idRecompensa, referenciaCanje);
        return rt.postForObject(url, req, ConfirmacionCanjeResponse.class);
    }
}

