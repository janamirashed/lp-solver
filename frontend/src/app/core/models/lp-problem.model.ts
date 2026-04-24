export type ConstraintType = 'LE' | 'GE' | 'EQ';
export type SolverMethod   = 'SIMPLEX' | 'TWO_PHASE';

export interface LpProblem {
  isMaximization: boolean;
  method: SolverMethod;
  objectiveCoefficients: number[];
  constraintCoefficients: number[][];
  rhsValues: number[];
  constraintTypes: ConstraintType[];
  unrestrictedVariables: number[];
}
