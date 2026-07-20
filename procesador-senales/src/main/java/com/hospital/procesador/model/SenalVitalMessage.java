package com.hospital.procesador.model;

import java.time.OffsetDateTime;

public record SenalVitalMessage(
        String pacienteId,
        String tipoSigno,
        Double valor,
        String unidad,
        OffsetDateTime fechaHora
) {
}
