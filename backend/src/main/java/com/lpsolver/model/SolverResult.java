package com.lpsolver.model;

import lombok.Data;
import java.util.List;

@Data
public class SolverResult {
    // TODO: status (OPTIMAL / INFEASIBLE / UNBOUNDED)
    // TODO: optimalValue (double)
    // TODO: variableValues (List<Double>)
    // TODO: tableauSteps (List<Tableau>) - for step-by-step display
}
