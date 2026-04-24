package com.lpsolver.model;

import lombok.Data;
import java.util.List;

@Data
public class Tableau {
    private int stepNumber;
    private List<String> basisVariables;
    private double[][] table;
    private int pivotRow;
    private int pivotColumn;
    private String description;
}
