import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { APP_CONFIG } from './app-config';

export interface Alerta {
  id: number;
  pacienteId: string;
  tipoAnomalia?: string;
  tipoSigno: string;
  valor: number;
  unidad: string;
  umbralMin: number;
  umbralMax: number;
  severidad: string;
  mensaje: string;
  fechaHora: string;
}

export interface Resumen {
  id: number;
  pacienteId: string;
  tipoSigno: string;
  valorPromedio: number;
  valorMinimo: number;
  valorMaximo: number;
  muestras: number;
  fechaHora: string;
}

@Injectable({ providedIn: 'root' })
export class ApiService {
  private base = `${APP_CONFIG.apiUrl}/api/bff`;

  constructor(private http: HttpClient) {}

  listarAlertas(pacienteId?: string): Observable<Alerta[]> {
    const params = pacienteId ? `?pacienteId=${pacienteId}` : '';
    return this.http.get<Alerta[]>(`${this.base}/alertas${params}`);
  }

  eliminarAlerta(id: number): Observable<void> {
    return this.http.delete<void>(`${this.base}/alertas/${id}`);
  }

  actualizarAlerta(id: number, alerta: Partial<Alerta>): Observable<Alerta> {
    return this.http.put<Alerta>(`${this.base}/alertas/${id}`, alerta);
  }

  listarResumenes(): Observable<Resumen[]> {
    return this.http.get<Resumen[]>(`${this.base}/resumenes`);
  }

  publicarAlertaEnCola(alerta: object): Observable<object> {
    return this.http.post(`${this.base}/colas/alertas`, alerta);
  }

  publicarResumenEnCola(resumen: object): Observable<object> {
    return this.http.post(`${this.base}/colas/resumenes`, resumen);
  }

  publicarSenalEnStream(senal: object): Observable<object> {
    return this.http.post(`${this.base}/stream/senales`, senal);
  }

  estadisticasStream(): Observable<{ senalesProcesadas: number; alertasDetectadas: number }> {
    return this.http.get<{ senalesProcesadas: number; alertasDetectadas: number }>(
      `${this.base}/stream/estadisticas`);
  }

  estadoSimulador(): Observable<{ activo: boolean; totalPublicadas: number }> {
    return this.http.get<{ activo: boolean; totalPublicadas: number }>(
      `${this.base}/stream/simulador/estado`);
  }

  controlarSimulador(accion: 'iniciar' | 'detener'): Observable<object> {
    return this.http.post(`${this.base}/stream/simulador/${accion}`, {});
  }

  perfil(): Observable<{ usuario: string; nombre: string; email: string; roles: string[] }> {
    return this.http.get<{ usuario: string; nombre: string; email: string; roles: string[] }>(
      `${this.base}/me`);
  }
}
