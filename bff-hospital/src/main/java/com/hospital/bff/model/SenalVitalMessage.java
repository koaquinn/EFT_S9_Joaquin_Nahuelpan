package com.hospital.bff.model;

import java.time.OffsetDateTime;

public record SenalVitalMessage(
        String pacienteId,
        String tipoSigno,
        double valor,
        String unidad,
        OffsetDateTime fechaHora
) {
}
