package com.lpsolver.service;

import com.lpsolver.model.*;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

// TODO: Implement Standard Simplex Method
// Handles problems with all (<=) constraints and non-negative variables
public class SimplexService {

    public static SolverResult twoPhase(Tableau InitialTableau,boolean isMax){
        SolverResult result = new SolverResult();
        result.getTableauSteps().add(InitialTableau);

        List<List<Double>> table = InitialTableau.getTable();
        List<Integer> currBases = InitialTableau.getBaseIndices();
        List<AddedVarType> addedVars = InitialTableau.getAddedVars();

        int rows = table.size();
        int col = table.get(0).size();

        return result;
    }

    public static SolverResult simplex(Tableau InitialTableau,boolean isMax){
        SolverResult result = new SolverResult();
        result.setTableauSteps(new ArrayList<>());
        result.getTableauSteps().add(InitialTableau);

        List<List<Double>> table = InitialTableau.getTable();
        List<Integer> currBases = InitialTableau.getBaseIndices();

        int rows = table.size();
        int col = table.get(0).size();

        int EnteringIdx = getEnteringIdx(isMax,table.get(table.size()-1));
        int stepNo = 1;
//        SolverService.printMatrix(InitialTableau.getTable());
//        System.out.println();
        while (EnteringIdx != -1){
            System.out.println("Entering " + EnteringIdx);
            int LeavingIdx = getLeavingIdx(table,EnteringIdx);
            if (LeavingIdx == -1){ // ratio test can only yield -ve ratios (can proceed to infinity)
                result.setStatus(SolverStatus.UNBOUNDED);
                return result;
            }

            currBases.set(LeavingIdx,EnteringIdx);

//            SolverService.printMatrix(InitialTableau.getTable());
            eliminateByPivot(LeavingIdx,EnteringIdx,table);
//            SolverService.printMatrix(InitialTableau.getTable());

            result.getTableauSteps().add(new Tableau(stepNo,currBases,InitialTableau.getAddedVars(),
                    table,LeavingIdx,EnteringIdx
                    ,"lorem ipsum"));

            stepNo++;
            EnteringIdx = getEnteringIdx(isMax,table.get(table.size()-1));
        }
        ///  TODO : setting Variable values
        // will need to check for the split vars and do x(i) = x(i) - x(i+1) on each of them
        result.setOptimalValue(-table.get(rows - 1).get(col - 1));
        result.setStatus(SolverStatus.OPTIMAL);

        return result;
    }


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

    private static int getLeavingIdx(List<List<Double>> table,int pivotColumn){
        Double minRatio = 1e9;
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

    private static void eliminateByPivot(int pivotRow, int pivotCol, List<List<Double>> table){
        if(table == null) return;
        if(pivotRow >= table.size()){
            throw new RuntimeException("PivotRow is out of bound");
        }
        if (pivotCol >= table.get(pivotRow).size()){
            throw new RuntimeException("PivotCol is out of bound");
        }
        Double pivot = table.get(pivotRow).get(pivotCol);
        table.set(pivotRow, table.get(pivotRow).stream().map(e -> e/pivot).collect(Collectors.toCollection(ArrayList::new))); // make the pivot a '1'
//        SolverService.printMatrix(table);
        for (int i = 0; i < table.size(); i++) {
            if (i == pivotRow) continue;

            double factor = -table.get(i).get(pivotCol);
            // a_ij = a_ij + (-a_ij)*a_rj --> so at pivot (a_rj = 1) so result is 0
//            System.out.println(table.get(i).size());
            for (int j = 0; j < table.get(i).size(); j++) {
//                System.out.println(i + " " + j);
                table.get(i).set(j, table.get(i).get(j) + factor * table.get(pivotRow).get(j));
            }
        }
    }

    public static List<Double> computeZRow(List<Double> objectiveCoeff, List<Integer> basesIndices, List<List<Double>> table){
        List<Double> zRow = new ArrayList<>(objectiveCoeff);
        zRow.add(0.0);
//        SolverService.printMatrix(table);
//        System.out.println(objectiveCoeff.size());
        for (int i = 0; i < table.size(); i++){
            for (int j = 0; j < table.get(0).size() - 1; j++){
//                System.out.println(basesIndices.get(i));
                zRow.set(j, zRow.get(j) - objectiveCoeff.get(basesIndices.get(i))*table.get(i).get(j));
                //incremental dot product to reduce page faults inflicted by column major indexing
            }
            int idx = table.get(0).size() - 1;
            zRow.set(idx, zRow.get(idx) - objectiveCoeff.get(basesIndices.get(i))*table.get(i).get(idx));
        }
        return zRow;
    }
//
//    private static Double getDotProduct(List<Double> first, List<Double> second){
//        Double res = 0;
//        if (first.size() != second.size()) return null;
//
//        for (int i =0; i < first.size(); i++){
//            res += first.get(i) * second.get(i);
//        }
//        return res;
//    }

    public static void main(String[] args){
        List<List<Double>> table = new ArrayList<>();
        table.add(new ArrayList<>(List.of(1.0, 1.0, 1.0)));
        table.add(new ArrayList<>(List.of(2.0, -5.0, 1.0)));
//        table.add(new ArrayList<>(List.of(1.0, -1.0, 2.0, -1.0)));

//
//        eliminateColumn(1,0, arr);
//        for (List<Double> row : arr) {
//            for (Double ele : row) {
//                System.out.print(ele + " ");
//            }
//            System.out.println();
//        }
//        System.out.println(getEnteringIdx(false, List.of(0.0,7.5,-6.5,0.0, 3.5, 0.0, 0.5, 3.0)));
        List<Double> rhs = new ArrayList<>(List.of(7.0, 10.0));
        List<Double> obj = new ArrayList<>(List.of(1.0, 2.0, 1.0));
        List<ConstraintType> constraintTypes = new ArrayList<>(List.of(ConstraintType.EQ, ConstraintType.GE));

        LpProblem problem = new LpProblem();
        problem.setMethod(SolverMethod.TWO_PHASE);
        problem.setMaximization(true);
        problem.setRhsValues(rhs);
        problem.setConstraintTypes(constraintTypes);
        problem.setObjectiveCoefficients(obj);
        problem.setConstraintCoefficients(table);
        problem.setUnrestrictedVariables(Collections.emptyList());

//        List<Integer> baseIndices = new ArrayList<>(List.of(3, 4));

//        Tableau tableau = new Tableau(0, baseIndices, Collections.emptyList(), table, 0, 0, "");


        SolverResult result = SolverService.solve(problem);
//        for (Tableau step : result.getTableauSteps()){
//            SolverService.printMatrix(step.getTable());
//        }
        SolverService.printMatrix(result.getTableauSteps().get(result.getTableauSteps().size() - 1).getTable());
        System.out.println(result.getOptimalValue());
    }



}
