package com.hospital.bff.service;

import com.hospital.bff.model.SenalVitalMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.util.Locale;

@Service
public class StreamService {

    private static final Logger log = LoggerFactory.getLogger(StreamService.class);

    private final KafkaTemplate<String, SenalVitalMessage> kafkaTemplate;

    @Value("${app.topic-senales}")
    private String topicSenales;

    public StreamService(KafkaTemplate<String, SenalVitalMessage> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public SenalVitalMessage publicarSenal(SenalVitalMessage senal) {
        SenalVitalMessage mensaje = new SenalVitalMessage(
                senal.pacienteId(),
                senal.tipoSigno().toUpperCase(Locale.ROOT),
                senal.valor(),
                senal.unidad(),
                senal.fechaHora() != null ? senal.fechaHora() : OffsetDateTime.now());

        kafkaTemplate.send(topicSenales, mensaje.pacienteId(), mensaje);
        log.info("BFF publico senal en Kafka [{}] paciente={} {}={}",
                topicSenales, mensaje.pacienteId(), mensaje.tipoSigno(), mensaje.valor());
        return mensaje;
    }
}
