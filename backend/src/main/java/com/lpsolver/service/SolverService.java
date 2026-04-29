package com.lpsolver.service;

import com.lpsolver.model.*;

import java.util.ArrayList;
import java.util.List;

public class SolverService {

    /**
     * main solving method, initializes a tableau and delegates to simplex/two-phase
     */
    public static SolverResult solve(LpProblem problem){

        /// getting the problems parameters first
        SolverMethod method = problem.getMethod();
        List<List<Double>> constraints = problem.getConstraintCoefficients();
        List<ConstraintType> types = problem.getConstraintTypes();
        List<Double> objectiveCoefficients = problem.getObjectiveCoefficients();
        List<Integer> unrestricted = problem.getUnrestrictedVariables();
        int originalSize = objectiveCoefficients.size();

        /// putting the problem to a standard form and making the initial table
        List<AddedVarType> addedVars = standardize(constraints,objectiveCoefficients,types);
        List<List<Double>> initTable = tableOf(problem);

        /// gathering the remaining required parameters for the initial tableau

        List<Integer> basis = getBases(addedVars, originalSize);

        List<String> headers = new ArrayList<>();
        setInitialHeaders(headers,addedVars,originalSize);

        splitVars(constraints,objectiveCoefficients,unrestricted,headers);

        Tableau initialTableau = new Tableau(0,basis,addedVars,initTable,-1,-1,"Initial Tableau",headers);

        /// delegation to simplex or two-phase

        if(method == SolverMethod.SIMPLEX){
            List<Double> zRow = SimplexService.computeZRow(objectiveCoefficients, basis, initTable);
            initTable.add(zRow);

            return SimplexService.simplex(initialTableau,problem.isMaximization());
        }
        else {
            return SimplexService.twoPhase(objectiveCoefficients, initialTableau, problem.isMaximization());
        }
    }

    /**
     * Handles splitting variables in case they were unrestricted
    */
    private static void splitVars(List<List<Double>> constraints,
                                  List<Double> objective,
                                  List<Integer> unrestricted,
                                  List<String> headers)
    {
        /// used to keep track of the number of added vars by the split
        int offset = 0;

        for(int i:unrestricted){
            /// changing the header of split var in the tableau
            String toBeSplit = headers.get(i);
            headers.set(i,toBeSplit.concat("_+"));
            headers.add(i+1,toBeSplit.concat("_-"));

            /// loops through all constraints and splits the variable
            for(int j =0;j<constraints.size();j++){
                List<Double> currConstraint = constraints.get(j);
                double currConstraintCoefficient =currConstraint.get(i);
                currConstraint.add(i+offset+1,-1*currConstraintCoefficient);
            }
            objective.add(i+offset+1,-1*objective.get(i));

            offset++;
        }
    }

    /**
     * puts the constraints to the standard form
     */
    private static List<AddedVarType> standardize(List<List<Double>> constraints,
                                                  List<Double> objectiveCoefficients,
                                                  List<ConstraintType> types)
    {

        List<AddedVarType> added = new ArrayList<>();
        for (int i = 0; i < types.size(); i++) {
            ConstraintType currType = types.get(i);
                for (int j = 0; j < constraints.size(); j++) {
                    if(j == i){
                        if(currType == ConstraintType.LE){
                            constraints.get(j).add(1.0);
                            added.add(AddedVarType.SLACK);
                            objectiveCoefficients.add(0.0);
                        }
                        else if (currType == ConstraintType.EQ){
                            constraints.get(j).add(1.0);
                            added.add(AddedVarType.ARTIFICIAL);
                            objectiveCoefficients.add(0.0);
                        }
                        else{
                            constraints.get(j).addAll(List.of(-1.0, 1.0));
                            added.addAll(List.of(AddedVarType.EXCESS, AddedVarType.ARTIFICIAL));
                            objectiveCoefficients.addAll(List.of(0.0, 0.0));
                        }

                    }
                    else {
                        constraints.get(j).add(0.0);
                        if(currType == ConstraintType.GE)
                            constraints.get(j).add(0.0);
                    }

                }
        }
        return added;
    }

    private static List<List<Double>> tableOf(LpProblem problem){
        List<List<Double>> table = new ArrayList<>();
        List<List<Double>> constraints = problem.getConstraintCoefficients();
        List<Double> rhs = problem.getRhsValues();
//        List<Double> objective = problem.getObjectiveCoefficients();

        for (int i = 0; i < rhs.size(); i++) {
            List<Double> row = new ArrayList<>();
            for (int j = 0; j < constraints.get(0).size(); j++) row.add(constraints.get(i).get(j));
            row.add(rhs.get(i));
            table.add(row);
        }
        return table;
    }

    private static List<Integer> getBases (List<AddedVarType> addedVars, int offset){
        List<Integer> baseIndices = new ArrayList<>();
        for (int i = 0; i < addedVars.size(); i++) {
            if(addedVars.get(i) == AddedVarType.ARTIFICIAL || addedVars.get(i) == AddedVarType.SLACK)
                baseIndices.add(i + offset);
        }
        return baseIndices;
    }

    private static void setInitialHeaders(List<String> headers,
                                          List<AddedVarType> addedVars,
                                          int numberOfVars){
        for(int i =0; i<numberOfVars;i++){
            headers.add("x"+(i+1));
        }
        for(int i = 0; i<addedVars.size(); i++){
            switch (addedVars.get(i)){
                case SLACK -> headers.add("s"+(i+1));
                case EXCESS -> headers.add("e"+(i+1));
                case ARTIFICIAL -> {
                    if(addedVars.get(i-1) == AddedVarType.EXCESS)
                        headers.add("a"+(i));
                    else headers.add("a"+i);
                }
            }
        }
    }

    public static void printMatrix(List<List<Double>> matrix){
        for(List<Double> row : matrix){
            for (Double ele : row)
                System.out.print(String.format("%5." + 3 + "f", ele) + " ");
            System.out.println();
        }
        System.out.println("\n\n");
    }
}
