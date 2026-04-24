import { Component } from '@angular/core';

@Component({
  selector: 'app-results',
  standalone: true,
  templateUrl: './results.component.html',
})
export class ResultsComponent {
  // TODO: Receive SolverResult (via router state or service)
  // TODO: Display status badge (OPTIMAL / INFEASIBLE / UNBOUNDED)
  // TODO: Display optimal value and variable values
  // TODO: Link to tableau-viewer for step-by-step breakdown
}
