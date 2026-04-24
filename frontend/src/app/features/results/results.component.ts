import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';

export type SolverStatus = 'OPTIMAL' | 'INFEASIBLE' | 'UNBOUNDED';

@Component({
  selector: 'app-results',
  standalone: true,
  imports: [CommonModule, RouterLink],
  templateUrl: './results.component.html',
  styleUrl: './results.component.css',
})
export class ResultsComponent {
  // Demo data — will be replaced by SolverService result
  status: SolverStatus = 'OPTIMAL';
  objectiveValue = 14.0;
  tolerance = '1E-9';
  tolerance = '1E-9';

  variableValues = [
    { name: 'x\u2081', type: 'Decision', value: 2.0 },
    { name: 'x\u2082', type: 'Decision', value: 6.0 },
    { name: 's\u2081', type: 'Slack', value: 0.0 },
    { name: 's\u2082', type: 'Slack', value: 4.5 },
  ];

  executionMetrics = {
    iterations: 4,
    pivots: 3,
    cpuTime: '0.0012s',
    algorithm: 'Primal Simplex',
  };

  get statusClass(): string {
    return this.status.toLowerCase();
  }

  get statusMessage(): string | null {
    switch (this.status) {
      case 'INFEASIBLE':
        return 'No feasible solution exists. The constraints are contradictory — no point satisfies all of them simultaneously.';
      case 'UNBOUNDED':
        return 'The objective function is unbounded. The feasible region allows the objective to increase (or decrease) indefinitely.';
      default:
        return null;
    }
  }
}
