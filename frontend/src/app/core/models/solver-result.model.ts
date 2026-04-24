export type SolverStatus = 'OPTIMAL' | 'INFEASIBLE' | 'UNBOUNDED';

export interface Tableau {
  stepNumber: number;
  basisVariables: string[];
  table: number[][];
  pivotRow: number;
  pivotColumn: number;
  description: string;
}

export interface SolverResult {
  status: SolverStatus;
  optimalValue: number;
  variableValues: number[];
  tableauSteps: Tableau[];
}
