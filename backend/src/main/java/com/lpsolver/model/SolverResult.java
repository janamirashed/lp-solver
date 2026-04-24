package com.lpsolver.model;

import lombok.Data;
import java.util.List;

@Data
public class SolverResult {
    private SolverStatus status;
    private double optimalValue;
    private List<Double> variableValues;
    private List<Tableau> tableauSteps;
}
