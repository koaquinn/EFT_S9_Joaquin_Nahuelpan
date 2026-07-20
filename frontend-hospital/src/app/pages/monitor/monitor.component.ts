import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { ApiService } from '../../core/api.service';

@Component({
  selector: 'app-monitor',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './monitor.component.html',
  styleUrl: './monitor.component.css'
})
export class MonitorComponent {
  readonly tipos = [
    { valor: 'FRECUENCIA_CARDIACA', etiqueta: 'Frecuencia cardiaca', unidad: 'lpm', min: 20, max: 250 },
    { valor: 'PRESION_SISTOLICA', etiqueta: 'Presion sistolica', unidad: 'mmHg', min: 40, max: 260 },
    { valor: 'TEMPERATURA', etiqueta: 'Temperatura corporal', unidad: 'C', min: 30, max: 45 }
  ];

  form: FormGroup;
  enviando = false;
  resultado = '';
  error = '';

  constructor(private fb: FormBuilder, private api: ApiService) {
    this.form = this.fb.group({
      pacienteId: ['', [Validators.required, Validators.pattern(/^PAC-\d{3,}$/)]],
      tipoSigno: ['FRECUENCIA_CARDIACA', Validators.required],
      valor: [null, [Validators.required, Validators.min(20), Validators.max(250)]]
    });

    this.form.get('tipoSigno')?.valueChanges.subscribe(() => this.actualizarRango());
  }

  get tipoSeleccionado() {
    return this.tipos.find(t => t.valor === this.form.get('tipoSigno')?.value) ?? this.tipos[0];
  }

  private actualizarRango(): void {
    const t = this.tipoSeleccionado;
    this.form.get('valor')?.setValidators([
      Validators.required,
      Validators.min(t.min),
      Validators.max(t.max)
    ]);
    this.form.get('valor')?.updateValueAndValidity();
  }

  campoInvalido(nombre: string): boolean {
    const control = this.form.get(nombre);
    return !!control && control.invalid && (control.dirty || control.touched);
  }

  enviar(): void {
    this.resultado = '';
    this.error = '';
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.enviando = true;
    const t = this.tipoSeleccionado;
    this.api.publicarSenalEnStream({
      pacienteId: this.form.value.pacienteId,
      tipoSigno: this.form.value.tipoSigno,
      valor: this.form.value.valor,
      unidad: t.unidad
    }).subscribe({
      next: () => {
        this.resultado = `Lectura registrada: ${this.form.value.pacienteId} - ${t.etiqueta} = ${this.form.value.valor} ${t.unidad}. Si presenta valores anormales, aparecera como alerta en el panel en unos segundos.`;
        this.enviando = false;
        this.form.patchValue({ valor: null });
        this.form.get('valor')?.markAsUntouched();
      },
      error: () => {
        this.error = 'No fue posible registrar la lectura. Intenta nuevamente en unos segundos.';
        this.enviando = false;
      }
    });
  }
}
