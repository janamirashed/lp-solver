export type SolverStatus = 'OPTIMAL' | 'INFEASIBLE' | 'UNBOUNDED';

export interface Tableau {
  // TODO: stepNumber: number
  // TODO: basisVariables: string[]
  // TODO: table: number[][]
  // TODO: pivotRow: number
  // TODO: pivotColumn: number
  // TODO: description: string
}

export interface SolverResult {
  // TODO: status: SolverStatus
  // TODO: optimalValue: number
  // TODO: variableValues: number[]
  // TODO: tableauSteps: Tableau[]
}
