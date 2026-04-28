import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { LpProblem } from '../models/lp-problem.model';
import { SolverResult } from '../models/solver-result.model';

@Injectable({ providedIn: 'root' })
export class SolverService {
  private readonly apiUrl = 'http://localhost:8080';

  constructor(private http: HttpClient) { }

  solve(problem: LpProblem): Observable<SolverResult> {
    return this.http.post<SolverResult>(`${this.apiUrl}/solve`, problem);
  }
}
