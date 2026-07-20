package com.hospital.procesador.service;

import com.hospital.procesador.config.AppProperties;
import com.hospital.procesador.model.AlertaMessage;
import com.hospital.procesador.model.SenalVitalMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.util.Locale;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class DetectorAnomaliasService {

    private static final Logger log = LoggerFactory.getLogger(DetectorAnomaliasService.class);

    private final AppProperties appProperties;
    private final KafkaTemplate<String, AlertaMessage> kafkaTemplate;
    private final AtomicLong procesadas = new AtomicLong();
    private final AtomicLong alertasDetectadas = new AtomicLong();

    public DetectorAnomaliasService(AppProperties appProperties,
                                    KafkaTemplate<String, AlertaMessage> kafkaTemplate) {
        this.appProperties = appProperties;
        this.kafkaTemplate = kafkaTemplate;
    }

    public Optional<AlertaMessage> procesar(SenalVitalMessage senal) {
        procesadas.incrementAndGet();

        if (senal.tipoSigno() == null || senal.valor() == null) {
            return Optional.empty();
        }

        String tipo = senal.tipoSigno().trim().toUpperCase(Locale.ROOT);
        AppProperties.Rango rango = appProperties.getUmbrales().get(tipo);
        if (rango == null) {
            return Optional.empty();
        }

        double valor = senal.valor();
        if (valor >= rango.getMin() && valor <= rango.getMax()) {
            return Optional.empty();
        }

        boolean sobre = valor > rango.getMax();
        String tipoAnomalia = sobre ? rango.getAnomaliaAlta() : rango.getAnomaliaBaja();
        String severidad = calcularSeveridad(valor, rango);
        String unidad = senal.unidad() != null ? senal.unidad() : rango.getUnidad();
        String mensaje = String.format(Locale.ROOT,
                "%s: %s = %.1f %s, %s del rango normal (%.1f - %.1f)",
                tipoAnomalia, tipo, valor, unidad,
                sobre ? "por encima" : "por debajo", rango.getMin(), rango.getMax());

        AlertaMessage alerta = new AlertaMessage(
                senal.pacienteId(), tipoAnomalia, tipo, valor, unidad,
                rango.getMin(), rango.getMax(), severidad, mensaje,
                senal.fechaHora() != null ? senal.fechaHora() : OffsetDateTime.now());

        kafkaTemplate.send(appProperties.getTopicAlertas(), alerta.pacienteId(), alerta);
        alertasDetectadas.incrementAndGet();
        log.warn("ANOMALIA detectada: paciente={} {} valor={} severidad={}",
                alerta.pacienteId(), tipoAnomalia, valor, severidad);

        return Optional.of(alerta);
    }

    private String calcularSeveridad(double valor, AppProperties.Rango rango) {
        double exceso = valor > rango.getMax() ? valor - rango.getMax() : rango.getMin() - valor;
        double ancho = Math.max(rango.getMax() - rango.getMin(), 0.0001);
        double ratio = exceso / ancho;
        if (ratio >= 0.30) {
            return "CRITICA";
        } else if (ratio >= 0.10) {
            return "ALTA";
        }
        return "MEDIA";
    }

    public long totalProcesadas() {
        return procesadas.get();
    }

    public long totalAlertas() {
        return alertasDetectadas.get();
    }
}
