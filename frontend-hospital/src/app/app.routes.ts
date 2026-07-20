import { Routes } from '@angular/router';
import { DashboardComponent } from './pages/dashboard/dashboard.component';
import { MonitorComponent } from './pages/monitor/monitor.component';
import { ColasComponent } from './pages/colas/colas.component';

export const routes: Routes = [
  { path: '', component: DashboardComponent },
  { path: 'monitor', component: MonitorComponent },
  { path: 'colas', component: ColasComponent },
  { path: '**', redirectTo: '' }
];
