import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';
import { Tableau } from '../../core/models/solver-result.model';
import { SolverStateService } from '../../core/services/solver-state.service';

interface TableauRow {
  basis: string;
  values: number[];
  isPivotRow: boolean;
}

interface TableauStep {
  stepNumber: number;
  phase: number;
  headers: string[];
  rows: TableauRow[];
  pivotRow: number;
  pivotCol: number;
  description: string;
  log: string[];
  objectiveValue: number;
}

@Component({
  selector: 'app-tableau-viewer',
  standalone: true,
  imports: [CommonModule, RouterLink],
  templateUrl: './tableau-viewer.component.html',
  styleUrl: './tableau-viewer.component.css',
})
export class TableauViewerComponent implements OnInit {
  currentStep = 0;
  steps: TableauStep[] = DEMO_STEPS;

  constructor(private state: SolverStateService) { }

  ngOnInit() {
    const result = this.state.getResult();
    if (!result || result.tableauSteps.length === 0) return; // keep demo

    this.steps = result.tableauSteps.map(t => this.adapt(t));
    this.currentStep = 0;
  }

  private adapt(t: Tableau): TableauStep {
    const lastRowIdx = t.table.length - 1;

    // Use headers from backend if available; otherwise fall back to generic column names
    const headers = t.headers?.length
      ? t.headers
      : [...Array.from({ length: (t.table[0]?.length ?? 1) - 1 }, (_, i) => `x${i + 1}`), 'RHS'];

    // Build one TableauRow per matrix row
    const rows: TableauRow[] = t.table.map((rowValues, rowIdx) => {
      // Last row is always the Z (objective) row
      if (rowIdx === lastRowIdx) {
        return { basis: 'Z', values: rowValues, isPivotRow: false };
      }
      // For constraint rows: find the basis variable name using baseIndices[rowIdx]
      const basisColIdx = t.baseIndices[rowIdx];
      const basisName = basisColIdx < headers.length - 1 ? headers[basisColIdx] : `x${basisColIdx + 1}`;
      return { basis: basisName, values: rowValues, isPivotRow: rowIdx === t.pivotRow };
    });

    // Objective value = RHS of the Z row (last row, last column)
    const lastRow = t.table[lastRowIdx] ?? [];
    const objectiveValue = lastRow[lastRow.length - 1] ?? 0;

    return {
      stepNumber: t.stepNumber,
      phase: 1,
      headers,
      rows,
      pivotRow: t.pivotRow,
      pivotCol: t.pivotColumn,
      description: t.description,
      log: [t.description],
      objectiveValue,
    };
  }

  get current(): TableauStep { return this.steps[this.currentStep]; }
  get totalSteps(): number { return this.steps.length; }

  prev() { if (this.currentStep > 0) this.currentStep--; }
  next() { if (this.currentStep < this.steps.length - 1) this.currentStep++; }

  isPivotCell(rowIdx: number, colIdx: number): boolean {
    return rowIdx === this.current.pivotRow && colIdx === this.current.pivotCol;
  }

  isZRow(rowIdx: number): boolean {
    return this.current.rows[rowIdx].basis === 'Z';
  }

  formatVal(n: number): string { return n.toFixed(4); }

  trackByIdx(i: number) { return i; }
}

const DEMO_STEPS: TableauStep[] = [
  {
    stepNumber: 1, phase: 1,
    headers: ['X1', 'X2', 'S1', 'S2', 'RHS'],
    rows: [
      { basis: 's1', values: [1, 2, 1, 0, 10], isPivotRow: true },
      { basis: 's2', values: [2, 0, 0, 1, 15], isPivotRow: false },
      { basis: 'Z', values: [-3, -2, 0, 0, 0], isPivotRow: false },
    ],
    pivotRow: 0, pivotCol: 0,
    description: 'Entering: x1 | Leaving: s1 | Pivot element: 1.0000',
    log: [
      '[LOG] Initial tableau constructed.',
      '[LOG] Scanning for most negative reduced cost...',
      '[LOG] Found -3.0000 (x1) as most negative.',
      '[LOG] Selecting column 1 (x1) as entering variable.',
      '[LOG] Computing minimum ratio test for row selection.',
    ],
    objectiveValue: 0,
  },
  {
    stepNumber: 2, phase: 1,
    headers: ['X1', 'X2', 'S1', 'S2', 'RHS'],
    rows: [
      { basis: 'x1', values: [1, 2, 1, 0, 10], isPivotRow: true },
      { basis: 's2', values: [0, -4, -2, 1, -5], isPivotRow: false },
      { basis: 'Z', values: [0, 4, 3, 0, 30], isPivotRow: false },
    ],
    pivotRow: 0, pivotCol: 1,
    description: 'Entering: x2 | Leaving: x1 | Pivot element: 2.0000',
    log: [
      '[LOG] Row operations completed for iteration 1.',
      '[LOG] Scanning for most negative reduced cost...',
      '[LOG] Found -2.0000 (x2) as most negative.',
      '[LOG] Selecting column 2 (x2) as entering variable.',
      '[LOG] Computing minimum ratio test...',
    ],
    objectiveValue: 30,
  },
  {
    stepNumber: 3, phase: 1,
    headers: ['X1', 'X2', 'S1', 'S2', 'RHS'],
    rows: [
      { basis: 's1', values: [0.25, 0.5, 1, 0, 8], isPivotRow: true },
      { basis: 's2', values: [-0.125, 1.2, 0, 1, 12.5], isPivotRow: false },
      { basis: 'Z', values: [-4, -2.5, 0, 0, 160], isPivotRow: false },
    ],
    pivotRow: 0, pivotCol: 1,
    description: 'Entering: x2 | Leaving: s1 | Pivot element: 0.5000',
    log: [
      '[LOG] Scanning for most negative reduced cost...',
      '[LOG] Found -4.0000 (x1) and -2.5000 (x2).',
      '[LOG] Selecting x2 as entering variable based on ratio test.',
      '[LOG] Minimum non-negative ratio: 10.4167 at row 2.',
      '[LOG] Commencing row operations for iteration 3...',
    ],
    objectiveValue: 160,
  },
];
