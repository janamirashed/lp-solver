package com.lpsolver.service;

import com.lpsolver.model.*;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

// Handles problems with all (<=) constraints and non-negative variables
public class SimplexService {

    public static SolverResult twoPhase(List<Double> objectiveCoefficients, Tableau initialTableau, boolean isMax){
        /// Getting the important parts of the Tableau to make the syntax cleaner later.
        List<List<Double>> initialTable = initialTableau.getTable();
        List<AddedVarType> addedVars = initialTableau.getAddedVars();
        int originalSize = objectiveCoefficients.size() - addedVars.size();

        List<Integer> basis = initialTableau.getBaseIndices();

        /// Creating the new objective for minimizing the artificial variables.
        List<Double> artificialObjective = new ArrayList<>(Collections.nCopies(objectiveCoefficients.size(), 0.0));
//        System.out.println(objectiveCoefficients.size());
        for (int i = 0; i < addedVars.size(); i++)
            if (addedVars.get(i) == AddedVarType.ARTIFICIAL)
                artificialObjective.set(originalSize + i, 1.0);

        /// computing initial ZRow
        List<Double> zRow = SimplexService.computeZRow(artificialObjective, basis, initialTable);
        initialTable.add(zRow);
//        SolverService.printMatrix(initialTable);

        initialTableau.setDescription("Phase 1: Initial Tableau");
        SolverResult firstPhase = SimplexService.simplex(initialTableau, false);
        Tableau firstPhaseTableau = firstPhase.getTableauSteps().get(firstPhase.getTableauSteps().size() - 1);
        for (int i = 0; i < addedVars.size(); i++){
            if (addedVars.get(i) == AddedVarType.ARTIFICIAL && firstPhaseTableau.getBaseIndices().contains(i + originalSize)){
                // not all artificial vars were eliminated
                Tableau lastStep = firstPhase.getTableauSteps().get(firstPhase.getTableauSteps().size() - 1);
                lastStep.setDescription(lastStep.getDescription() + " | Infeasible: artificial variable remains in basis");
                firstPhase.setStatus(SolverStatus.INFEASIBLE);
                return firstPhase;
            }

        }

        /// --- Phase 2 ---
        System.out.println("Phase 2");
        Tableau newTableau = new Tableau(firstPhaseTableau.getStepNumber() + 1,
                firstPhaseTableau.getBaseIndices(), firstPhaseTableau.getAddedVars(),
                firstPhaseTableau.getTable(), firstPhaseTableau.getPivotRow(), firstPhaseTableau.getPivotColumn(),
                "Phase 2 : Initial Tableau", firstPhaseTableau.getHeaders()
                );
        List<List<Double>> newTable = newTableau.getTable();
        List<Integer> artificialIndices = IntStream.range(0, addedVars.size())
                .filter(i -> addedVars.get(i) == AddedVarType.ARTIFICIAL)
                .map(e -> e + originalSize)
                .boxed()
                .collect(Collectors.toCollection(ArrayList::new));

        /// Removing all trace of the artificial variables in preparation for Phase 2
        newTable.remove(newTable.size() - 1); // remove old objective
        removeColumns(artificialIndices, newTable);
        addedVars.removeIf(e -> e == AddedVarType.ARTIFICIAL);
        newTableau.getHeaders().removeIf(e -> e.contains("a"));
        removeCoefficients(artificialIndices, objectiveCoefficients);

        /// Remap the bases after the deletion
        List<Integer> remappedBases = new ArrayList<>();
        for (int baseIdx : newTableau.getBaseIndices()){
            int shift = 0;
            for(int removedCol : artificialIndices)
                if(removedCol <= baseIdx) shift++;
            remappedBases.add(baseIdx-shift);
        }
        /// Now for the ZRow of the original transfer function
        zRow = SimplexService.computeZRow(objectiveCoefficients, remappedBases, newTableau.getTable());
        newTable.add(zRow);
        newTableau.setBaseIndices(remappedBases);
        newTableau.setDescription("Phase 2: Initial Tableau (artificial variables removed)");
        SolverResult secondPhase = SimplexService.simplex(newTableau, isMax);

        return combineResults(firstPhase, secondPhase);
    }

    public static SolverResult simplex(Tableau InitialTableau, boolean isMax){
        SolverResult result = new SolverResult();
        result.setTableauSteps(new ArrayList<>());

        List<List<Double>> table = InitialTableau.getTable();
        // Bug fix: copy currBases so modifying it doesn't corrupt the initial tableau's indices
        List<Integer> currBases = new ArrayList<>(InitialTableau.getBaseIndices());
        List<String> headers = InitialTableau.getHeaders();

        int rows = table.size();
        int col = table.get(0).size();

        // Bug fix: deep copy the initial state so later pivots don't overwrite this snapshot
        result.getTableauSteps().add(new Tableau(
                InitialTableau.getStepNumber(), new ArrayList<>(currBases),
                InitialTableau.getAddedVars(), deepCopy(table),
                InitialTableau.getPivotRow(), InitialTableau.getPivotColumn(),
                InitialTableau.getDescription(), headers));

        int EnteringIdx = getEnteringIdx(isMax, table.get(table.size()-1));
        int stepNo = 1;

        while (EnteringIdx != -1){
            System.out.println("Entering " + EnteringIdx);
            int LeavingIdx = getLeavingIdx(table, EnteringIdx);
            if (LeavingIdx == -1){ // ratio test can only yield -ve ratios (can proceed to infinity)
                result.setStatus(SolverStatus.UNBOUNDED);
                Tableau unboundedSnap = new Tableau(stepNo, new ArrayList<>(currBases), InitialTableau.getAddedVars(),
                        deepCopy(table), -1, EnteringIdx,
                        "Unbounded: no valid pivot found for entering variable " + headers.get(EnteringIdx), headers);
                result.getTableauSteps().add(unboundedSnap);
                return result;
            }

            // Bug fix: get names BEFORE updating currBases — otherwise leavingName == enteringName
            String leavingName = headers.get(currBases.get(LeavingIdx));
            String enteringName = headers.get(EnteringIdx);

            currBases.set(LeavingIdx, EnteringIdx);
            eliminateByPivot(LeavingIdx, EnteringIdx, table);

            String desc = String.format("Step %d: %s enters, %s leaves (pivot row %d, col %d)",
                    stepNo, enteringName, leavingName, LeavingIdx, EnteringIdx);

            // Bug fix: deep copy table and currBases so this snapshot isn't overwritten by future pivots
            result.getTableauSteps().add(new Tableau(stepNo, new ArrayList<>(currBases), InitialTableau.getAddedVars(),
                    deepCopy(table), LeavingIdx, EnteringIdx, desc, headers));

            stepNo++;
            EnteringIdx = getEnteringIdx(isMax, table.get(table.size()-1));
        }

        ///  Evaluating the variable values
        int rhsIndex = col - 1;
        List<Double> variableValues = new ArrayList<>(Collections.nCopies(col - 1, 0.0));
        for (int baseRow = 0; baseRow < currBases.size(); baseRow++){
            int baseIdx = currBases.get(baseRow);
            variableValues.set(baseIdx, table.get(baseRow).get(rhsIndex));
        }
        result.setVariableValues(variableValues);
        for (Double val : variableValues){
            if (val < 0) { // the 'optimal' solution violates the constraints
                result.setStatus(SolverStatus.INFEASIBLE);
                result.setOptimalValue(0);
                return result;
            }
        }
        /// will need to check for the split vars and do x(i) = x(i) - x(i+1) on each of them
        result.setOptimalValue(-table.get(rows - 1).get(col - 1));
        result.setStatus(SolverStatus.OPTIMAL);

        return result;
    }

    // Returns a deep copy of a 2D list so snapshots are not affected by future in-place modifications
    private static List<List<Double>> deepCopy(List<List<Double>> table){
        return table.stream()
                .map(row -> new ArrayList<>(row))
                .collect(Collectors.toCollection(ArrayList::new));
    }

    /// Variable related operations

    /**
     Gets the index of the variable having the best added profit
     */
    private static int getEnteringIdx(boolean isMax, List<Double> zRow){
        int bestIdx = -1;
        int sign = (isMax)?1:-1;
        Double bestVal = -sign * 1e9;
        for (int i =0; i < zRow.size() - 1; i++) {
            if (zRow.get(i) * sign > 0 && zRow.get(i) * sign > bestVal * sign){
                bestVal = zRow.get(i);
                bestIdx = i;
            }
        }
        return bestIdx;
    }

    /**
     Gets the index (in the row) of the basis having the smallest rhs/pivot ratio given the entering variable index
     Note that : index returned says which of the basis to remove not their column-wise index
     Example : returning index 0, 1 or 2 for an LP problem of 3 basis
     */
    private static int getLeavingIdx(List<List<Double>> table,int pivotColumn){
        double minRatio = 1e9;
        int size = table.size();
        int minIdx = -1;
        for (int r = 0; r < size - 1;r++){
            Double candidate = table.get(r).get(pivotColumn);
            Double newRatio = (candidate > 1e-12)? table.get(r).get(table.get(0).size() - 1)/ candidate : 1e12;
            System.out.println(newRatio);
            if (candidate > 1e-12 && newRatio < minRatio){
                minRatio = newRatio;

                minIdx = r;
            }
        }
        return minIdx;
    }


    /**
     Eliminates elements using a pivot row (important for making a non-basic variable basic and vice versa)
     */
    private static void eliminateByPivot(int pivotRow, int pivotCol, List<List<Double>> table){
        if(table == null) return;
        if(pivotRow >= table.size()){
            throw new RuntimeException("PivotRow is out of bound");
        }
        if (pivotCol >= table.get(pivotRow).size()){
            throw new RuntimeException("PivotCol is out of bound");
        }
        Double pivot = table.get(pivotRow).get(pivotCol);
        table.set(pivotRow, table.get(pivotRow)
                .stream().map(e -> e/pivot)
                .collect(Collectors.toCollection(ArrayList::new)));
        // make the pivot a '1'
        SolverService.printMatrix(table);

        for (int i = 0; i < table.size(); i++) {
            if (i == pivotRow) continue;

            double factor = -table.get(i).get(pivotCol);
            // a_ij = a_ij + (-a_ij)*a_rj --> so at pivot (a_rj = 1) so result is 0
            for (int j = 0; j < table.get(i).size(); j++) {
                table.get(i).set(j, table.get(i).get(j) + factor * table.get(pivotRow).get(j));
            }
        }
    }


    /**
     Uses a running dot product technique to efficiently compute the ZRow using the objective function, bases and coefficient matrix
     */
    public static List<Double> computeZRow(List<Double> objectiveCoefficients, List<Integer> basesIndices, List<List<Double>> table){
        List<Double> zRow = new ArrayList<>(objectiveCoefficients);
        zRow.add(0.0);

        for (int i = 0; i < table.size(); i++){
            for (int j = 0; j < table.get(0).size() - 1; j++){
                zRow.set(j, zRow.get(j) - objectiveCoefficients.get(basesIndices.get(i))*table.get(i).get(j));
                // Incremental Dot-product instead of performing
                // column major accesses to reduce page faults and thus get a better performance.

            }
            int idx = table.get(0).size() - 1;
            zRow.set(idx, zRow.get(idx) - objectiveCoefficients.get(basesIndices.get(i))*table.get(i).get(idx));
        }
        return zRow;
    }

    /// Methods essential for removing the trace of some variables (crucial for removing the artificial variables post-phase 1)
    private static void removeColumns(List<Integer> cols, List<List<Double>> table){
        for (List<Double> row : table)
            for (int j = row.size() - 1; j >= 0; j--)
                if (cols.contains(j)) row.remove(j);
    }

    private static void removeCoefficients(List<Integer> indices, List<Double> list){
        for (int i = list.size() - 1; i >= 0; i--)
            if (indices.contains(i))list.remove(i);
    }

    private static SolverResult combineResults(SolverResult firstResult, SolverResult secondResult){
        SolverResult finalResult = new SolverResult();
        List<Tableau> tableauSteps = new ArrayList<>(firstResult.getTableauSteps());
        tableauSteps.addAll(secondResult.getTableauSteps());
        finalResult.setTableauSteps(tableauSteps);

        finalResult.setStatus(secondResult.getStatus());
        finalResult.setOptimalValue(secondResult.getOptimalValue());
        finalResult.setVariableValues(secondResult.getVariableValues());
        return finalResult;
    }

    public static void main(String[] args){

        /// Testcase 1
//        List<List<Double>> table = new ArrayList<>();
//        table.add(new ArrayList<>(List.of(-1.0, 1.0, 2.0, 1.0, 2.0)));
//        table.add(new ArrayList<>(List.of(-1.0, 2.0, 3.0, 1.0, 1.0)));
//        table.add(new ArrayList<>(List.of(-1.0, 1.0, 1.0, 2.0, 1.0)));
//
//        List<Double> rhs = new ArrayList<>(List.of(7.0, 6.0,4.0));
//        List<Double> obj = new ArrayList<>(List.of(-2.0, 4.0, 7.0, 1.0, 5.0));
//        List<ConstraintType> constraintTypes = new ArrayList<>(List.of(ConstraintType.EQ, ConstraintType.EQ,ConstraintType.EQ));

        /// Testcase 2
//        List<List<Double>> table = new ArrayList<>();
//        table.add(new ArrayList<>(List.of(2.0, 1.0, 2.0)));
//        table.add(new ArrayList<>(List.of(3.0, 3.0, 1.0)));
//
//        List<Double> rhs = new ArrayList<>(List.of(4.0, 3.0));
//        List<Double> obj = new ArrayList<>(List.of(4.0, 1.0, 1.0));
//        List<ConstraintType> constraintTypes = new ArrayList<>(List.of(ConstraintType.EQ, ConstraintType.EQ));

        /// Testcase 3
//        List<List<Double>> table = new ArrayList<>();
//        table.add(new ArrayList<>(List.of(-1.0, 3.0)));
//        table.add(new ArrayList<>(List.of(1.0, -3.0)));
//        table.add(new ArrayList<>(List.of(1.0, 1.0)));
//
//        List<Double> rhs = new ArrayList<>(List.of(6.0, 6.0, 1.0));
//        List<Double> obj = new ArrayList<>(List.of(6.0, 1.0));
//        List<ConstraintType> constraintTypes = new ArrayList<>(List.of(ConstraintType.LE, ConstraintType.EQ,ConstraintType.GE));

        /// Testcase 4
//        List<List<Double>> table = new ArrayList<>();
//        table.add(new ArrayList<>(List.of(1.0, 1.0)));
//        table.add(new ArrayList<>(List.of(1.0, 3.0)));
//
//        List<Double> rhs = new ArrayList<>(List.of(4.0, 6.0));
//        List<Double> obj = new ArrayList<>(List.of(2.0, 3.0));
//        List<ConstraintType> constraintTypes = new ArrayList<>(List.of(ConstraintType.LE, ConstraintType.LE));


        /// Testcase 5
//        List<List<Double>> table = new ArrayList<>();
//        table.add(new ArrayList<>(List.of(1.0,1.0,1.0)));
//        table.add(new ArrayList<>(List.of(2.0, 1.0, 2.0)));
//
//
//        List<Double> rhs = new ArrayList<>(List.of(10.0, 15.0));
//        List<Double> obj = new ArrayList<>(List.of(3.0, 2.0, 5.0));
//        List<ConstraintType> constraintTypes = new ArrayList<>(List.of(ConstraintType.LE, ConstraintType.LE));

        /// Testcase 6
//        List<List<Double>> table = new ArrayList<>();
//        table.add(new ArrayList<>(List.of(1.0, 2.0)));
//        table.add(new ArrayList<>(List.of(3.0, 1.0)));
//
//        List<Double> rhs = new ArrayList<>(List.of(10.0, 12.0));
//        List<Double> obj = new ArrayList<>(List.of(1.0, 1.0));
//        List<ConstraintType> constraintTypes = new ArrayList<>(List.of(ConstraintType.LE, ConstraintType.LE));


        /// Testcase 7
//        List<List<Double>> table = new ArrayList<>();
//        table.add(new ArrayList<>(List.of(1.0)));
//
//        List<Double> rhs = new ArrayList<>(List.of(10.0));
//        List<Double> obj = new ArrayList<>(List.of(5.0));
//        List<ConstraintType> constraintTypes = new ArrayList<>(List.of(ConstraintType.LE));


        /// Testcase 8
//        List<List<Double>> table = new ArrayList<>();
//        table.add(new ArrayList<>(List.of(1.0, 1.0)));
//        table.add(new ArrayList<>(List.of(1.0, 2.0)));
//
//        List<Double> rhs = new ArrayList<>(List.of(2.0, 8.0));
//        List<Double> obj = new ArrayList<>(List.of(2.0, 3.0));
//        List<ConstraintType> constraintTypes = new ArrayList<>(List.of(ConstraintType.GE, ConstraintType.LE));

        /// Testcase 9
//        List<List<Double>> table = new ArrayList<>();
//        table.add(new ArrayList<>(List.of(1.0, 1.0)));
//        table.add(new ArrayList<>(List.of(1.0, 1.0)));
//
//        List<Double> rhs = new ArrayList<>(List.of(4.0, 6.0));
//        List<Double> obj = new ArrayList<>(List.of(1.0, 1.0));
//        List<ConstraintType> constraintTypes = new ArrayList<>(List.of(ConstraintType.LE, ConstraintType.GE));

        List<List<Double>> table = new ArrayList<>();
        table.add(new ArrayList<>(List.of(1.0, 1.0)));
        table.add(new ArrayList<>(List.of(1.0, 2.0)));

        List<Double> rhs = new ArrayList<>(List.of(2.0, 8.0));
        List<Double> obj = new ArrayList<>(List.of(2.0, 3.0));
        List<ConstraintType> constraintTypes = new ArrayList<>(List.of(ConstraintType.GE, ConstraintType.LE));

        LpProblem problem = new LpProblem();
        problem.setMethod(SolverMethod.TWO_PHASE);
        problem.setMaximization(true);
        problem.setRhsValues(rhs);
        problem.setConstraintTypes(constraintTypes);
        problem.setObjectiveCoefficients(obj);
        problem.setConstraintCoefficients(table);
        problem.setUnrestrictedVariables(Collections.emptyList());


        SolverResult result = SolverService.solve(problem);
        for (Tableau step : result.getTableauSteps()){
            for (String header : step.getHeaders())
                System.out.print(header + " ");
            System.out.println();
            SolverService.printMatrix(step.getTable());
        }
//        for (Double val : result.getVariableValues())
//            System.out.println(val);
//        SolverService.printMatrix(result.getTableauSteps().get(result.getTableauSteps().size() - 1).getTable());
        System.out.println(result.getStatus());
        System.out.println(result.getOptimalValue());
    }

}
