package com.hospital.procesador.controller;

import com.hospital.procesador.config.AppProperties;
import com.hospital.procesador.service.DetectorAnomaliasService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/procesador")
public class ProcesadorController {

    private final DetectorAnomaliasService detector;
    private final AppProperties appProperties;

    public ProcesadorController(DetectorAnomaliasService detector, AppProperties appProperties) {
        this.detector = detector;
        this.appProperties = appProperties;
    }

    @GetMapping("/estadisticas")
    public Map<String, Object> estadisticas() {
        return Map.of(
                "senalesProcesadas", detector.totalProcesadas(),
                "alertasDetectadas", detector.totalAlertas());
    }

    @GetMapping("/umbrales")
    public Map<String, AppProperties.Rango> umbrales() {
        return appProperties.getUmbrales();
    }

    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of("status", "UP", "servicio", "procesador-senales");
    }
}
