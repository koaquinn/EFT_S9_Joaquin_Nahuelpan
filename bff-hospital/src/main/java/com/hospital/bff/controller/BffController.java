package com.hospital.bff.controller;

import com.hospital.bff.model.AlertaMessage;
import com.hospital.bff.model.ResumenMessage;
import com.hospital.bff.model.SenalVitalMessage;
import com.hospital.bff.service.OrquestadorColasService;
import com.hospital.bff.service.StreamService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClient;

import java.util.Map;

@RestController
@RequestMapping("/api/bff")
public class BffController {

    private final OrquestadorColasService colas;
    private final StreamService stream;
    private final RestClient restClient;

    @Value("${app.url-consumidor-oracle}")
    private String urlConsumidorOracle;

    @Value("${app.url-servicio-alertas}")
    private String urlServicioAlertas;

    @Value("${app.url-procesador}")
    private String urlProcesador;

    @Value("${app.url-productor-senales}")
    private String urlProductorSenales;

    public BffController(OrquestadorColasService colas, StreamService stream, RestClient restClient) {
        this.colas = colas;
        this.stream = stream;
        this.restClient = restClient;
    }

    @PostMapping("/colas/alertas")
    public Map<String, Object> publicarAlertaEnCola(@RequestBody AlertaMessage alerta) {
        AlertaMessage publicada = colas.publicarAlerta(alerta);
        return Map.of("publicada", true, "destino", "rabbitmq", "alerta", publicada);
    }

    @PostMapping("/colas/resumenes")
    public Map<String, Object> publicarResumenEnCola(@RequestBody ResumenMessage resumen) {
        ResumenMessage publicado = colas.publicarResumen(resumen);
        return Map.of("publicado", true, "destino", "rabbitmq", "resumen", publicado);
    }

    @PostMapping("/stream/senales")
    public Map<String, Object> publicarSenalEnStream(@RequestBody SenalVitalMessage senal) {
        SenalVitalMessage publicada = stream.publicarSenal(senal);
        return Map.of("publicada", true, "destino", "kafka", "senal", publicada);
    }

    @GetMapping("/alertas")
    public ResponseEntity<String> listarAlertas(@RequestParam(required = false) String pacienteId) {
        String url = urlConsumidorOracle + "/api/alertas" + (pacienteId != null ? "?pacienteId=" + pacienteId : "");
        return json(restClient.get().uri(url).retrieve().body(String.class));
    }

    @GetMapping("/alertas/{id}")
    public ResponseEntity<String> obtenerAlerta(@PathVariable Long id) {
        return json(restClient.get().uri(urlConsumidorOracle + "/api/alertas/" + id).retrieve().body(String.class));
    }

    @PostMapping("/alertas")
    public ResponseEntity<String> crearAlerta(@RequestBody String body) {
        return json(restClient.post().uri(urlConsumidorOracle + "/api/alertas")
                .header("Content-Type", "application/json").body(body).retrieve().body(String.class));
    }

    @PutMapping("/alertas/{id}")
    public ResponseEntity<String> actualizarAlerta(@PathVariable Long id, @RequestBody String body) {
        return json(restClient.put().uri(urlConsumidorOracle + "/api/alertas/" + id)
                .header("Content-Type", "application/json").body(body).retrieve().body(String.class));
    }

    @DeleteMapping("/alertas/{id}")
    public ResponseEntity<Void> eliminarAlerta(@PathVariable Long id) {
        restClient.delete().uri(urlConsumidorOracle + "/api/alertas/" + id).retrieve().toBodilessEntity();
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/resumenes")
    public ResponseEntity<String> listarResumenes() {
        return json(restClient.get().uri(urlConsumidorOracle + "/api/resumenes").retrieve().body(String.class));
    }

    @GetMapping("/stream/estadisticas")
    public ResponseEntity<String> estadisticasStream() {
        return json(restClient.get().uri(urlProcesador + "/api/procesador/estadisticas").retrieve().body(String.class));
    }

    @GetMapping("/stream/simulador/estado")
    public ResponseEntity<String> estadoSimulador() {
        return json(restClient.get().uri(urlProductorSenales + "/api/senales/simulador/estado").retrieve().body(String.class));
    }

    @PostMapping("/stream/simulador/{accion}")
    public ResponseEntity<String> controlarSimulador(@PathVariable String accion) {
        return json(restClient.post().uri(urlProductorSenales + "/api/senales/simulador/" + accion)
                .retrieve().body(String.class));
    }

    @GetMapping("/me")
    public Map<String, Object> me(@AuthenticationPrincipal Jwt jwt) {
        return Map.of(
                "usuario", jwt.getClaimAsString("preferred_username"),
                "nombre", jwt.getClaimAsString("name"),
                "email", jwt.getClaimAsString("email"),
                "roles", jwt.getClaimAsMap("realm_access").get("roles"));
    }

    private ResponseEntity<String> json(String body) {
        return ResponseEntity.ok().contentType(MediaType.APPLICATION_JSON).body(body);
    }

    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of("status", "UP", "servicio", "bff-hospital");
    }
}
