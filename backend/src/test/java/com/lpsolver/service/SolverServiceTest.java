package com.lpsolver.service;

import com.lpsolver.model.*;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SolverServiceTest {

    @Test
    void solvesStandardSimplexMaximization() {
        LpProblem problem = new LpProblem();
        problem.setMaximization(true);
        problem.setMethod(SolverMethod.SIMPLEX);
        problem.setObjectiveCoefficients(new ArrayList<>(List.of(3.0, 2.0, 5.0)));
        problem.setConstraintCoefficients(new ArrayList<>(List.of(
                new ArrayList<>(List.of(1.0, 2.0, 1.0)),
                new ArrayList<>(List.of(2.0, 0.0, 4.0))
        )));
        problem.setRhsValues(new ArrayList<>(List.of(10.0, 15.0)));
        problem.setConstraintTypes(new ArrayList<>(List.of(ConstraintType.LE, ConstraintType.LE)));
        problem.setUnrestrictedVariables(new ArrayList<>());

        SolverResult result = SolverService.solve(problem);

        assertEquals(SolverStatus.OPTIMAL, result.getStatus());
        assertEquals(25.0, result.getOptimalValue(), 1e-6);
        assertEquals(0.0, result.getVariableValues().get(0), 1e-6);
        assertEquals(3.125, result.getVariableValues().get(1), 1e-6);
        assertEquals(3.75, result.getVariableValues().get(2), 1e-6);
        assertEquals(3, result.getTableauSteps().size());
    }

    @Test
    void detectsUnboundedProblem() {
        LpProblem problem = new LpProblem();
        problem.setMaximization(true);
        problem.setMethod(SolverMethod.SIMPLEX);
        problem.setObjectiveCoefficients(new ArrayList<>(List.of(1.0, 1.0)));
        problem.setConstraintCoefficients(new ArrayList<>(List.of(
                new ArrayList<>(List.of(1.0, -1.0))
        )));
        problem.setRhsValues(new ArrayList<>(List.of(1.0)));
        problem.setConstraintTypes(new ArrayList<>(List.of(ConstraintType.LE)));
        problem.setUnrestrictedVariables(new ArrayList<>());

        SolverResult result = SolverService.solve(problem);

        assertEquals(SolverStatus.UNBOUNDED, result.getStatus());
    }
}
