package com.lpsolver.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import java.util.List;

@Data
public class LpProblem {
    // Lombok strips the "is" prefix from boolean getters, causing Jackson to serialize as "maximization".
    // @JsonProperty forces the correct JSON key "isMaximization" to match the frontend model.
    @JsonProperty("isMaximization")
    private boolean isMaximization;
    private SolverMethod method;
    private List<Double> objectiveCoefficients;
    private List<List<Double>> constraintCoefficients;
    private List<Double> rhsValues;
    private List<ConstraintType> constraintTypes;
    private List<Integer> unrestrictedVariables;
}
