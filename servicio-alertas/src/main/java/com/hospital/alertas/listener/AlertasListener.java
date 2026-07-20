package com.hospital.alertas.listener;

import com.hospital.alertas.entity.Alerta;
import com.hospital.alertas.model.AlertaMessage;
import com.hospital.alertas.repository.AlertaRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.ZoneOffset;

@Component
public class AlertasListener {

    private static final Logger log = LoggerFactory.getLogger(AlertasListener.class);

    private final AlertaRepository repository;

    public AlertasListener(AlertaRepository repository) {
        this.repository = repository;
    }

    @KafkaListener(topics = "${app.topic-alertas}", groupId = "servicio-alertas")
    public void recibir(AlertaMessage msg) {
        Alerta alerta = new Alerta();
        alerta.setPacienteId(msg.pacienteId());
        alerta.setTipoAnomalia(msg.tipoAnomalia());
        alerta.setTipoSigno(msg.tipoSigno());
        alerta.setValor(msg.valor());
        alerta.setUnidad(msg.unidad());
        alerta.setUmbralMin(msg.umbralMin());
        alerta.setUmbralMax(msg.umbralMax());
        alerta.setSeveridad(msg.severidad());
        alerta.setMensaje(msg.mensaje());
        alerta.setFechaHora(msg.fechaHora() != null
                ? msg.fechaHora().toLocalDateTime() : LocalDateTime.now(ZoneOffset.UTC));

        Alerta guardada = repository.save(alerta);
        log.info("Alerta persistida en Oracle: id={} paciente={} anomalia={} severidad={}",
                guardada.getId(), guardada.getPacienteId(), guardada.getTipoAnomalia(), guardada.getSeveridad());
    }
}
