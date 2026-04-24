import { Component, Input } from '@angular/core';
import { SolverStatus } from '../../../core/models/solver-result.model';

@Component({
  selector: 'app-status-badge',
  standalone: true,
  templateUrl: './status-badge.component.html',
})
export class StatusBadgeComponent {
  @Input() status!: SolverStatus;
  // TODO: Map status -> CSS class (green=OPTIMAL, red=INFEASIBLE, yellow=UNBOUNDED)
}
