package com.hospital.senales.service;

import com.hospital.senales.model.SenalVitalMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class SimuladorSenalesService {

    private static final Logger log = LoggerFactory.getLogger(SimuladorSenalesService.class);

    private static final List<String> PACIENTES =
            List.of("PAC-001", "PAC-002", "PAC-003", "PAC-004", "PAC-005");

    private record Perfil(String tipo, String unidad, double min, double max,
                          double anomaloMin, double anomaloMax) {
    }

    private static final List<Perfil> PERFILES = List.of(
            new Perfil("FRECUENCIA_CARDIACA", "lpm", 60, 100, 30, 190),
            new Perfil("PRESION_SISTOLICA", "mmHg", 90, 140, 60, 210),
            new Perfil("TEMPERATURA", "C", 36.0, 37.5, 33.5, 41.5));

    private final KafkaTemplate<String, SenalVitalMessage> kafkaTemplate;
    private final AtomicBoolean activo = new AtomicBoolean(true);
    private final AtomicLong publicadas = new AtomicLong();

    @Value("${app.topic-senales}")
    private String topicSenales;

    @Value("${app.probabilidad-anomalia:0.15}")
    private double probabilidadAnomalia;

    public SimuladorSenalesService(KafkaTemplate<String, SenalVitalMessage> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    @Scheduled(fixedRateString = "${app.intervalo-ms:1000}")
    public void generarYPublicar() {
        if (!activo.get()) {
            return;
        }
        SenalVitalMessage senal = generarSenal();
        publicar(senal);
    }

    public SenalVitalMessage generarSenal() {
        ThreadLocalRandom rnd = ThreadLocalRandom.current();
        String paciente = PACIENTES.get(rnd.nextInt(PACIENTES.size()));
        Perfil perfil = PERFILES.get(rnd.nextInt(PERFILES.size()));

        boolean anomalo = rnd.nextDouble() < probabilidadAnomalia;
        double valor;
        if (anomalo) {
            if (rnd.nextBoolean()) {
                valor = rnd.nextDouble(perfil.anomaloMin(), perfil.min());
            } else {
                valor = rnd.nextDouble(perfil.max(), perfil.anomaloMax());
            }
        } else {
            valor = rnd.nextDouble(perfil.min(), perfil.max());
        }
        valor = Math.round(valor * 10.0) / 10.0;

        return new SenalVitalMessage(paciente, perfil.tipo(), valor, perfil.unidad(), OffsetDateTime.now());
    }

    public void publicar(SenalVitalMessage senal) {
        kafkaTemplate.send(topicSenales, senal.pacienteId(), senal);
        long total = publicadas.incrementAndGet();
        if (total % 10 == 0) {
            log.info("Senales publicadas: {} (ultima: paciente={} {}={} {})",
                    total, senal.pacienteId(), senal.tipoSigno(), senal.valor(), senal.unidad());
        }
    }

    public boolean iniciar() {
        return activo.compareAndSet(false, true);
    }

    public boolean detener() {
        return activo.compareAndSet(true, false);
    }

    public boolean estaActivo() {
        return activo.get();
    }

    public long totalPublicadas() {
        return publicadas.get();
    }
}
