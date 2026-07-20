package com.hospital.senales.controller;

import com.hospital.senales.model.SenalVitalMessage;
import com.hospital.senales.service.SimuladorSenalesService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.OffsetDateTime;
import java.util.Map;

@RestController
@RequestMapping("/api/senales")
public class SenalesController {

    private final SimuladorSenalesService simulador;

    public SenalesController(SimuladorSenalesService simulador) {
        this.simulador = simulador;
    }

    public record SenalManualRequest(
            @NotBlank String pacienteId,
            @NotBlank String tipoSigno,
            @NotNull Double valor,
            String unidad) {
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> publicarManual(@Valid @RequestBody SenalManualRequest req) {
        SenalVitalMessage senal = new SenalVitalMessage(
                req.pacienteId(), req.tipoSigno().toUpperCase(), req.valor(),
                req.unidad(), OffsetDateTime.now());
        simulador.publicar(senal);
        return ResponseEntity.ok(Map.of("publicada", true, "senal", senal));
    }

    @PostMapping("/simulador/iniciar")
    public Map<String, Object> iniciar() {
        simulador.iniciar();
        return estado();
    }

    @PostMapping("/simulador/detener")
    public Map<String, Object> detener() {
        simulador.detener();
        return estado();
    }

    @GetMapping("/simulador/estado")
    public Map<String, Object> estado() {
        return Map.of(
                "activo", simulador.estaActivo(),
                "totalPublicadas", simulador.totalPublicadas());
    }

    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of("status", "UP", "servicio", "productor-senales");
    }
}
