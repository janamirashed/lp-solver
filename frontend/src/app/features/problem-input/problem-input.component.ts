import { Component } from '@angular/core';

@Component({
  selector: 'app-problem-input',
  standalone: true,
  templateUrl: './problem-input.component.html',
})
export class ProblemInputComponent {
  // TODO: Reactive form for:
  //   - Number of variables & constraints
  //   - Objective function coefficients
  //   - Constraint matrix (dynamic rows)
  //   - RHS values
  //   - Constraint types (dropdown: <=, >=, =)
  //   - Unrestricted variable checkboxes
  //   - Maximize / Minimize toggle
  // TODO: onSubmit() -> call SolverService.solve() -> navigate to /results
}
