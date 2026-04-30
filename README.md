# LP Solver

A web application for solving linear programming problems using the Simplex and Two-Phase Simplex methods. The user enters an objective function and constraints through a form, the backend solves it step by step, and the frontend displays the results and a full tableau walkthrough.

---

### Problem Input

Define the number of variables and constraints, enter objective coefficients and constraint rows, select Max or Min, and optionally mark variables as unrestricted. The solving method (Standard Simplex or Two-Phase) is detected automatically.

![Problem Input](frontend/src/app/public/assets/1.png)

---

### Results

Displays the solution status (Optimal, Infeasible, or Unbounded), the objective value, and the final values of all decision and slack variables. Execution metrics show the number of iterations and pivots performed.

![Results](frontend/src/app/public/assets/2.png)

---

### Step-by-Step Tableau Viewer

Navigate through each simplex iteration. The entering variable column and pivot cell are highlighted. The basis column shows which variable is in the basis for each row, and the current objective value is shown at the bottom.

![Tableau Viewer](frontend/src/app/public/assets/4.png)

---

## Tech Stack

**Backend** — Spring Boot (Java)
- Implements Primal Simplex and Two-Phase Simplex
- Exposes a single REST endpoint: `POST /solve`
- Handles standard form conversion, slack, surplus, and artificial variables

**Frontend** — Angular
- Problem input form with live preview
- Results page showing optimal value and variable states
- Step-by-step tableau viewer with pivot highlighting

---

## Running the Project

**Backend**

```
cd backend
./mvnw spring-boot:run
```

Runs on `http://localhost:8080`

**Frontend**

```
cd frontend
npm install
npm run dev
```

Runs on `http://localhost:4200`

---

## API

`POST /solve`

Request body:

```json
{
  "isMaximization": true,
  "method": "SIMPLEX",
  "objectiveCoefficients": [3, 2, 5],
  "constraintCoefficients": [[1, 2, 1], [2, 0, 4]],
  "rhsValues": [10, 15],
  "constraintTypes": ["LE", "LE"],
  "unrestrictedVariables": []
}
```

Response includes `status`, `optimalValue`, `variableValues`, and a `tableauSteps` array with the full matrix and pivot information for each iteration.
