package com.lpsolver.controller;

import com.lpsolver.model.LpProblem;
import com.lpsolver.model.SolverResult;
import com.lpsolver.service.SolverService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class SolverController {

    @PostMapping("/solve")
    SolverResult solve (@RequestBody LpProblem problem){
        return SolverService.solve(problem);
    }
}


