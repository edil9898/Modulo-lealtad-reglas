package com.lealtad.lealtad_reglas.service.client;


import com.lealtad.lealtad_reglas.dto.external.PerfilResponse;
import com.lealtad.lealtad_reglas.dto.external.TransaccionRequest;
import com.lealtad.lealtad_reglas.dto.external.TransaccionResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
@RequiredArgsConstructor
public class PerfilClient {

    private final RestTemplate rt;

    @Value("${clients.perfil.base-url}")
    private String baseUrl;

    public PerfilResponse getPerfil(String idCliente) {
        var url = baseUrl + "/v1/perfiles/" + idCliente;
        return rt.getForObject(url, PerfilResponse.class);
    }

    public TransaccionResponse crearTransaccion(String idCliente, String idemKey, TransaccionRequest req) {
        var url = baseUrl + "/v1/perfiles/" + idCliente + "/transacciones";
        var headers = new HttpHeaders();
        if (idemKey != null && !idemKey.isBlank()) headers.add("Idempotency-Key", idemKey);
        headers.setContentType(MediaType.APPLICATION_JSON);
        var entity = new HttpEntity<>(req, headers);
        var resp = rt.exchange(url, HttpMethod.POST, entity, TransaccionResponse.class);
        return resp.getBody();
    }
}
