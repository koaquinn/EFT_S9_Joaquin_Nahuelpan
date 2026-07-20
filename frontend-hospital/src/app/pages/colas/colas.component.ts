import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { ApiService } from '../../core/api.service';

@Component({
  selector: 'app-colas',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './colas.component.html',
  styleUrl: './colas.component.css'
})
export class ColasComponent {
  readonly tipos = [
    { valor: 'FRECUENCIA_CARDIACA', etiqueta: 'Frecuencia cardiaca', unidad: 'lpm' },
    { valor: 'SPO2', etiqueta: 'Saturacion de oxigeno', unidad: '%' },
    { valor: 'PRESION_SISTOLICA', etiqueta: 'Presion sistolica', unidad: 'mmHg' },
    { valor: 'TEMPERATURA', etiqueta: 'Temperatura corporal', unidad: 'C' }
  ];

  readonly severidades = ['MEDIA', 'ALTA', 'CRITICA'];

  formAlerta: FormGroup;
  formResumen: FormGroup;
  msgAlerta = '';
  errAlerta = '';
  msgResumen = '';
  errResumen = '';

  constructor(private fb: FormBuilder, private api: ApiService) {
    this.formAlerta = this.fb.group({
      pacienteId: ['', [Validators.required, Validators.pattern(/^PAC-\d{3,}$/)]],
      tipoSigno: ['FRECUENCIA_CARDIACA', Validators.required],
      valor: [null, [Validators.required, Validators.min(0), Validators.max(500)]],
      severidad: ['ALTA', Validators.required],
      mensaje: ['', [Validators.required, Validators.minLength(10), Validators.maxLength(200)]]
    });

    this.formResumen = this.fb.group({
      pacienteId: ['', [Validators.required, Validators.pattern(/^PAC-\d{3,}$/)]],
      tipoSigno: ['FRECUENCIA_CARDIACA', Validators.required],
      valorPromedio: [null, [Validators.required, Validators.min(0), Validators.max(500)]],
      valorMinimo: [null, [Validators.required, Validators.min(0), Validators.max(500)]],
      valorMaximo: [null, [Validators.required, Validators.min(0), Validators.max(500)]],
      muestras: [null, [Validators.required, Validators.min(1), Validators.max(1000)]]
    });
  }

  invalido(form: FormGroup, nombre: string): boolean {
    const control = form.get(nombre);
    return !!control && control.invalid && (control.dirty || control.touched);
  }

  unidadDe(form: FormGroup): string {
    return this.tipos.find(t => t.valor === form.get('tipoSigno')?.value)?.unidad ?? '';
  }

  enviarAlerta(): void {
    this.msgAlerta = '';
    this.errAlerta = '';
    if (this.formAlerta.invalid) {
      this.formAlerta.markAllAsTouched();
      return;
    }
    const v = this.formAlerta.value;
    this.api.publicarAlertaEnCola({
      pacienteId: v.pacienteId,
      tipoSigno: v.tipoSigno,
      valor: v.valor,
      unidad: this.unidadDe(this.formAlerta),
      severidad: v.severidad,
      mensaje: v.mensaje
    }).subscribe({
      next: () => {
        this.msgAlerta = 'Alerta notificada correctamente: ya esta disponible en el panel de alertas y en el historial del paciente.';
        this.formAlerta.reset({ tipoSigno: 'FRECUENCIA_CARDIACA', severidad: 'ALTA' });
      },
      error: () => (this.errAlerta = 'No fue posible notificar la alerta. Intenta nuevamente en unos segundos.')
    });
  }

  enviarResumen(): void {
    this.msgResumen = '';
    this.errResumen = '';
    if (this.formResumen.invalid) {
      this.formResumen.markAllAsTouched();
      return;
    }
    const v = this.formResumen.value;
    if (v.valorMinimo > v.valorMaximo) {
      this.errResumen = 'El valor minimo no puede ser mayor que el maximo.';
      return;
    }
    this.api.publicarResumenEnCola(v).subscribe({
      next: () => {
        this.msgResumen = 'Resumen guardado correctamente en el historial clinico del paciente.';
        this.formResumen.reset({ tipoSigno: 'FRECUENCIA_CARDIACA' });
      },
      error: () => (this.errResumen = 'No fue posible guardar el resumen. Intenta nuevamente en unos segundos.')
    });
  }
}
