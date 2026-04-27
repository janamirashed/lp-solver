package com.lpsolver.service;

import com.lpsolver.model.*;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

// TODO: Inspect LpProblem and delegate to SimplexService or TwoPhaseService
public class SolverService {

    public static SolverResult solve(LpProblem problem){

        SolverMethod method = problem.getMethod();
        List<List<Double>> constraints = problem.getConstraintCoefficients();
        List<ConstraintType> types = problem.getConstraintTypes();

        List<Double> objectiveCoefficients = problem.getObjectiveCoefficients();
        int originalSize = objectiveCoefficients.size();
        List<AddedVarType> addedVars = standardize(constraints,objectiveCoefficients,types);
        List<List<Double>> initTable = tableOf(problem);

        List<Double> artificalObjective = new ArrayList<>(Collections.nCopies(objectiveCoefficients.size(), 0.0));

        List<Double> zRow;


//        System.out.println(objectiveCoefficients.size());
        for (int i = 0; i < addedVars.size(); i++){
            if (addedVars.get(i) == AddedVarType.ARTIFICIAL)
                artificalObjective.set(originalSize + i, 1.0);

        }

//        int offset = originalSize;
        List<Integer> basis = getBases(addedVars, originalSize);


        Tableau initialTableau = new Tableau(0,basis,addedVars,initTable,-1,-1,"Initial Tableau");
        if(method == SolverMethod.SIMPLEX){
            zRow = SimplexService.computeZRow(objectiveCoefficients, basis, initTable);
            initTable.add(zRow);


            return SimplexService.simplex(initialTableau,problem.isMaximization());
        }
        else {
            zRow = SimplexService.computeZRow(artificalObjective, basis, initTable);
//            System.out.println(zRow.size());
            initTable.add(zRow);

            SolverResult firstRes = SimplexService.simplex(initialTableau, false);


            Tableau newTableau = firstRes.getTableauSteps().get(firstRes.getTableauSteps().size() - 1);
            List<List<Double>> newTable = newTableau.getTable();
            List<Integer> artificialIndices = IntStream.range(0, addedVars.size())
                                                        .filter(i -> addedVars.get(i) == AddedVarType.ARTIFICIAL)
                                                        .map(e -> e + originalSize)
                                                        .boxed()
                                                        .collect(Collectors.toCollection(ArrayList::new));


            newTable.remove(newTable.size() - 1); // remove old objective
            removeCols(artificialIndices, newTable); //remove artificial cols
//            printMatrix(newTable);
            removeCoeff(artificialIndices, objectiveCoefficients);
            List<Integer> remappedBases = new ArrayList<>();
            for (int baseIdx : newTableau.getBaseIndices()){
                int shift = 0;
                for(int removedCol : artificialIndices){
                    if(removedCol <= baseIdx) shift++;
                }
                remappedBases.add(baseIdx-shift);
            }
            zRow = SimplexService.computeZRow(objectiveCoefficients, remappedBases, newTableau.getTable());
//            System.out.println(zRow.size());
            newTable.add(zRow);
//            printMatrix(newTable);
            newTableau.setBaseIndices(remappedBases);
            System.out.println("----- PHASE 2 ------");
            return SimplexService.simplex(newTableau, problem.isMaximization());
        }
    }

    private static void removeCols(List<Integer> cols, List<List<Double>> table){
//        for (Integer idx : cols)
//            System.out.print(idx + " ");
//        System.out.println("\n");
        for (List<Double> row : table) {
            for (int j = row.size() - 1; j >= 0; j--) {
                if (cols.contains(j)) row.remove(j);
            }
        }

    }
    private static void removeCoeff(List<Integer> indices, List<Double> list){
        for (int i = list.size() - 1; i >= 0; i--)
            if (indices.contains(i))list.remove(i);
    }

    private static void splitVars(List<List<Double>> constraints,List<Double> objective,List<Integer> unrestricted)
    {
        int offset = 0;

        for(int i:unrestricted){
            for(int j =0;j<constraints.size();j++){
                List<Double> currConstraint = constraints.get(j);
                double currConstraintCoefficient =currConstraint.get(i);
                currConstraint.add(i+offset+1,-1*currConstraintCoefficient);
            }
            objective.add(i+offset+1,-1*objective.get(i));

            offset++;
        }
    }

    private static List<AddedVarType> standardize(List<List<Double>> constraints,
                                                  List<Double> objectiveCoefficients, List<ConstraintType> types)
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
                    else
                        constraints.get(j).add(0.0);

                    if(currType == ConstraintType.GE)
                        constraints.get(j).add(0.0);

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

    public static void printMatrix(List<List<Double>> matrix){
        for(List<Double> row : matrix){
            for (Double ele : row)
                System.out.print(String.format("%5." + 3 + "f", ele) + " ");
            System.out.println();
        }
        System.out.println("\n\n");
    }

    private static List<Integer> getBases (List<AddedVarType> addedVars, int offset){
        List<Integer> baseIndices = new ArrayList<>();
        for (int i = 0; i < addedVars.size(); i++) {
            if(addedVars.get(i) == AddedVarType.ARTIFICIAL || addedVars.get(i) == AddedVarType.SLACK)
                baseIndices.add(i + offset);
        }
        return baseIndices;
    }




}
