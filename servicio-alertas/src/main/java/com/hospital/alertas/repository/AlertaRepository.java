package com.hospital.alertas.repository;

import com.hospital.alertas.entity.Alerta;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AlertaRepository extends JpaRepository<Alerta, Long> {

    List<Alerta> findByPacienteId(String pacienteId);

    List<Alerta> findByTipoAnomalia(String tipoAnomalia);

    List<Alerta> findBySeveridad(String severidad);
}
