package com.hospital.bff.service;

import com.hospital.bff.model.AlertaMessage;
import com.hospital.bff.model.ResumenMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.util.Locale;

@Service
public class OrquestadorColasService {

    private static final Logger log = LoggerFactory.getLogger(OrquestadorColasService.class);

    private final RabbitTemplate rabbitTemplate;

    @Value("${app.exchange}")
    private String exchange;

    public OrquestadorColasService(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public AlertaMessage publicarAlerta(AlertaMessage alerta) {
        AlertaMessage mensaje = new AlertaMessage(
                alerta.pacienteId(),
                alerta.tipoSigno(),
                alerta.valor(),
                alerta.unidad(),
                alerta.umbralMin(),
                alerta.umbralMax(),
                alerta.severidad() != null ? alerta.severidad() : "ALTA",
                alerta.mensaje(),
                alerta.fechaHora() != null ? alerta.fechaHora() : OffsetDateTime.now());

        String routingKey = "alerta." + mensaje.tipoSigno().toLowerCase(Locale.ROOT);
        rabbitTemplate.convertAndSend(exchange, routingKey, mensaje);
        log.info("BFF publico alerta en RabbitMQ [{}] paciente={}", routingKey, mensaje.pacienteId());
        return mensaje;
    }

    public ResumenMessage publicarResumen(ResumenMessage resumen) {
        ResumenMessage mensaje = new ResumenMessage(
                resumen.pacienteId(),
                resumen.tipoSigno(),
                resumen.valorPromedio(),
                resumen.valorMinimo(),
                resumen.valorMaximo(),
                resumen.muestras(),
                resumen.periodoInicio() != null ? resumen.periodoInicio() : OffsetDateTime.now().minusMinutes(5),
                resumen.periodoFin() != null ? resumen.periodoFin() : OffsetDateTime.now(),
                OffsetDateTime.now());

        String routingKey = "resumen." + mensaje.tipoSigno().toLowerCase(Locale.ROOT);
        rabbitTemplate.convertAndSend(exchange, routingKey, mensaje);
        log.info("BFF publico resumen en RabbitMQ [{}] paciente={}", routingKey, mensaje.pacienteId());
        return mensaje;
    }
}
