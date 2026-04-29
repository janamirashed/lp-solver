import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { LpProblem, ConstraintType, SolverMethod } from '../../core/models/lp-problem.model';
import { SolverService } from '../../core/services/solver.service';
import { SolverStateService } from '../../core/services/solver-state.service';

interface Constraint {
  coeffs: number[];
  type: '≤' | '≥' | '=';
  rhs: number;
}

@Component({
  selector: 'app-problem-input',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: './problem-input.component.html',
  styleUrl: './problem-input.component.css',
})
export class ProblemInputComponent implements OnInit {
  numVars = 3;
  numConstraints = 2;
  isMaximize = true;
  isLoading = false;
  errorMessage = '';

  constructor(private state: SolverStateService, private router: Router, private solverService: SolverService) {}

  objectiveCoeffs: number[] = [];
  constraints: Constraint[] = [];
  unrestrictedVars: boolean[] = [];

  readonly constraintTypeOptions: ('≤' | '≥' | '=')[] = ['≤', '≥', '='];

  ngOnInit() {
    this.generateForm();
    // seed demo values
    this.objectiveCoeffs = [3, 2, 5];
    this.constraints[0] = { coeffs: [1, 2, 1], type: '≤', rhs: 10 };
    this.constraints[1] = { coeffs: [2, 0, 4], type: '≤', rhs: 15 };
  }

  generateForm() {
    const prevObj  = [...this.objectiveCoeffs];
    const prevUres = [...this.unrestrictedVars];
    const prevCons = this.constraints.map(c => ({ ...c, coeffs: [...c.coeffs] }));

    this.objectiveCoeffs  = Array.from({ length: this.numVars },        (_, i) => prevObj[i]  ?? 0);
    this.unrestrictedVars = Array.from({ length: this.numVars },        (_, i) => prevUres[i] ?? false);
    this.constraints      = Array.from({ length: this.numConstraints }, (_, i) => ({
      coeffs: Array.from({ length: this.numVars }, (_, j) => prevCons[i]?.coeffs[j] ?? 0),
      type:   (prevCons[i]?.type ?? '≤') as '≤' | '≥' | '=',
      rhs:    prevCons[i]?.rhs ?? 0,
    }));
  }

  get varNames(): string[] {
    return Array.from({ length: this.numVars }, (_, i) => `x${i + 1}`);
  }

  // Subscript digit helper: sub(1) → '₁', sub(2) → '₂', …
  private sub(n: number): string { return String.fromCharCode(0x2080 + n); }

  get livePreviewLines(): string[] {
    const lines: string[] = [];
    lines.push(this.isMaximize ? 'MAXIMIZE' : 'MINIMIZE');
    const obj = this.objectiveCoeffs.map((c, i) => `${c}x${this.sub(i + 1)}`).join(' + ');
    lines.push(`  Z = ${obj}`);
    lines.push('SUBJECT TO');
    this.constraints.forEach((con) => {
      const terms = con.coeffs.map((c, j) => `${c}x${this.sub(j + 1)}`).join(' + ');
      lines.push(`  ${terms} ${con.type} ${con.rhs}`);
    });
    const nonNeg       = this.varNames.filter((_, i) => !this.unrestrictedVars[i]);
    const unrestricted = this.varNames.filter((_, i) =>  this.unrestrictedVars[i]);
    if (nonNeg.length)       lines.push(`  ${nonNeg.join(', ')} ≥ 0`);
    if (unrestricted.length) lines.push(`  ${unrestricted.join(', ')} unrestricted`);
    return lines;
  }

  // Auto-detect: any ≥ or = constraint, or unrestricted variable → Two-Phase
  get detectedMethod(): { label: string; key: 'simplex' | 'twophase'; reason: string } {
    const hasGeOrEq     = this.constraints.some(c => c.type === '≥' || c.type === '=');
    // const hasUnrestricted = this.unrestrictedVars.some(u => u);
    if (hasGeOrEq) {
      return { label: 'Two-Phase Simplex', key: 'twophase',
               reason: 'Detected ≥ or = constraint — artificial variables required.' };
    }
    // if (hasUnrestricted) {
    //   return { label: 'Two-Phase Simplex', key: 'twophase',
    //            reason: 'Detected unrestricted variable — variable substitution + Two-Phase required.' };
    // }
    return { label: 'Standard Simplex', key: 'simplex',
             reason: 'All constraints are ≤ with non-negative variables.' };
  }

  solveProblem() {
    const method: SolverMethod =
      this.detectedMethod.key === 'twophase' ? 'TWO_PHASE' : 'SIMPLEX';

    const typeMap: Record<string, ConstraintType> = { '≤': 'LE', '≥': 'GE', '=': 'EQ' };

    const payload: LpProblem = {
      isMaximization:         this.isMaximize,
      method,
      objectiveCoefficients:  this.objectiveCoeffs,
      constraintCoefficients: this.constraints.map(c => c.coeffs),
      rhsValues:              this.constraints.map(c => c.rhs),
      constraintTypes:        this.constraints.map(c => typeMap[c.type]),
      unrestrictedVariables:  this.unrestrictedVars
                                .map((u, i) => (u ? i : -1))
                                .filter(i => i !== -1),
    };

    // Call backend, store result in shared state, then navigate to results page
    this.isLoading = true;
    this.errorMessage = '';
    this.solverService.solve(payload).subscribe({
      next: (result) => {
        this.isLoading = false;
        this.state.setResult(result);
        this.router.navigate(['/results']);
      },
      error: (err) => {
        this.isLoading = false;
        this.errorMessage = 'Failed to reach the solver backend. Make sure the server is running on port 8080.';
        console.error('Solver error:', err);
      },
    });
  }

  trackByIdx(i: number) { return i; }
}
