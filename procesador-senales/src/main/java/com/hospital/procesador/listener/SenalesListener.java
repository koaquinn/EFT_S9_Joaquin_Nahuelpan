package com.hospital.procesador.listener;

import com.hospital.procesador.model.SenalVitalMessage;
import com.hospital.procesador.service.DetectorAnomaliasService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class SenalesListener {

    private final DetectorAnomaliasService detector;

    public SenalesListener(DetectorAnomaliasService detector) {
        this.detector = detector;
    }

    @KafkaListener(topics = "${app.topic-senales}", groupId = "procesador-senales")
    public void recibir(SenalVitalMessage senal) {
        detector.procesar(senal);
    }
}
