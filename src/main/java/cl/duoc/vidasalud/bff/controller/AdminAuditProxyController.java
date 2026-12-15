package cl.duoc.vidasalud.bff.controller;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;

import java.net.URI;

@RestController
public class AdminAuditProxyController {

    private final RestTemplate restTemplate;
    private final String auditUrl;
    private final String rabbitAdminUrl;
    private final String kafkaAdminUrl;

    public AdminAuditProxyController(
            RestTemplate restTemplate,
            @Value("${microservicios.audit-url}") String auditUrl,
            @Value("${microservicios.rabbit-admin-url}") String rabbitAdminUrl,
            @Value("${microservicios.kafka-admin-url}") String kafkaAdminUrl) {
        this.restTemplate = restTemplate;
        this.auditUrl = auditUrl;
        this.rabbitAdminUrl = rabbitAdminUrl;
        this.kafkaAdminUrl = kafkaAdminUrl;
    }

    @RequestMapping("/api/audit/**")
    public ResponseEntity<String> audit(HttpServletRequest request) {
        return reenviar(auditUrl, request, null);
    }

    @RequestMapping("/api/rabbit/**")
    public ResponseEntity<String> rabbit(HttpServletRequest request, @RequestBody(required = false) String body) {
        return reenviar(rabbitAdminUrl, request, body);
    }

    @RequestMapping("/api/kafka/**")
    public ResponseEntity<String> kafka(HttpServletRequest request, @RequestBody(required = false) String body) {
        return reenviar(kafkaAdminUrl, request, body);
    }

    private ResponseEntity<String> reenviar(String base, HttpServletRequest request, String body) {
        String query = request.getQueryString() == null ? "" : "?" + request.getQueryString();
        URI uri = URI.create(base + request.getRequestURI() + query);
        HttpHeaders headers = new HttpHeaders();
        if (body != null) {
            headers.setContentType(MediaType.APPLICATION_JSON);
        }
        return restTemplate.exchange(uri, HttpMethod.valueOf(request.getMethod()),
                new HttpEntity<>(body, headers), String.class);
    }
}
