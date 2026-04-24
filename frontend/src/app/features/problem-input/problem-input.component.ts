import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';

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
  selectedMethod: 'simplex' | 'twophase' = 'simplex';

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

  solveProblem() {
    // TODO: wire SolverService.solve(problem) → navigate to /results
    console.log('Solve:', { isMaximize: this.isMaximize, method: this.selectedMethod,
      objectiveCoeffs: this.objectiveCoeffs, constraints: this.constraints });
  }

  trackByIdx(i: number) { return i; }
}
