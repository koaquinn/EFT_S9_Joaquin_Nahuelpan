import { Component, OnDestroy, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ApiService, Alerta } from '../../core/api.service';

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './dashboard.component.html',
  styleUrl: './dashboard.component.css'
})
export class DashboardComponent implements OnInit, OnDestroy {
  alertas: Alerta[] = [];
  filtroPaciente = '';
  cargando = false;
  error = '';
  stats = { senalesProcesadas: 0, alertasDetectadas: 0 };
  simulador = { activo: false, totalPublicadas: 0 };
  private intervalo?: ReturnType<typeof setInterval>;

  constructor(private api: ApiService) {}

  ngOnInit(): void {
    this.refrescar();
    this.intervalo = setInterval(() => this.refrescarEstado(), 5000);
  }

  ngOnDestroy(): void {
    if (this.intervalo) {
      clearInterval(this.intervalo);
    }
  }

  refrescar(): void {
    this.cargando = true;
    this.error = '';
    this.api.listarAlertas(this.filtroPaciente.trim() || undefined).subscribe({
      next: data => {
        this.alertas = [...data].sort((a, b) => b.id - a.id);
        this.cargando = false;
      },
      error: () => {
        this.error = 'No fue posible cargar las alertas.';
        this.cargando = false;
      }
    });
    this.refrescarEstado();
  }

  refrescarEstado(): void {
    this.api.estadisticasStream().subscribe({ next: s => (this.stats = s), error: () => {} });
    this.api.estadoSimulador().subscribe({ next: s => (this.simulador = s), error: () => {} });
  }

  alternarSimulador(): void {
    const accion = this.simulador.activo ? 'detener' : 'iniciar';
    this.api.controlarSimulador(accion).subscribe({ next: () => this.refrescarEstado() });
  }

  eliminar(alerta: Alerta): void {
    if (!confirm(`Eliminar alerta #${alerta.id} de ${alerta.pacienteId}?`)) {
      return;
    }
    this.api.eliminarAlerta(alerta.id).subscribe({
      next: () => (this.alertas = this.alertas.filter(a => a.id !== alerta.id))
    });
  }

  claseSeveridad(severidad: string): string {
    switch ((severidad || '').toUpperCase()) {
      case 'CRITICA':
        return 'sev critica';
      case 'ALTA':
        return 'sev alta';
      case 'MEDIA':
        return 'sev media';
      default:
        return 'sev otra';
    }
  }
}
