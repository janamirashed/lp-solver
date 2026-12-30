<div align="center">

# LP Solver

[![CI](https://img.shields.io/github/actions/workflow/status/janamirashed/lp-solver/ci.yml?branch=main&style=flat-square&label=CI)](https://github.com/janamirashed/lp-solver/actions/workflows/ci.yml)
[![Java](https://img.shields.io/badge/Java-17-ED8B00?style=flat-square&logo=openjdk&logoColor=white)](https://www.java.com/)
[![Spring Boot](https://img.shields.io/badge/Spring_Boot-3.2-6DB33F?style=flat-square&logo=springboot&logoColor=white)](https://spring.io/projects/spring-boot)
[![Angular](https://img.shields.io/badge/Angular-17-DD0031?style=flat-square&logo=angular&logoColor=white)](https://angular.dev/)
[![TypeScript](https://img.shields.io/badge/TypeScript-5.2-3178C6?style=flat-square&logo=typescript&logoColor=white)](https://www.typescriptlang.org/)

<sub>
<a href="#demo"><b>Demo</b></a> &nbsp;·&nbsp;
<a href="#overview">Overview</a> &nbsp;·&nbsp;
<a href="#features">Features</a> &nbsp;·&nbsp;
<a href="#tech-stack">Tech Stack</a> &nbsp;·&nbsp;
<a href="#structure">Structure</a> &nbsp;·&nbsp;
<a href="#run-locally">Run Locally</a>
</sub>

</div>

---

A full-stack linear programming solver implementing Primal Simplex and Two-Phase Simplex, with a step-by-step tableau viewer showing each pivot.

## Overview

Users define an LP problem (objective function, constraints, and variable restrictions) through a form, and the Spring Boot backend solves it using either Primal Simplex or Two-Phase Simplex. The results view reports the solution status, optimal value, and variable assignments, while the tableau viewer steps through every simplex iteration with highlighted entering columns, pivot cells, and basis tracking.

## Demo

<p align="center">
  <img src="docs/demo.gif" alt="LP Solver demo" width="100%">
</p>

<p align="center">
  <sub>Full-resolution 1080p video: <a href="docs/demo.mp4">docs/demo.mp4</a> &nbsp;·&nbsp; Static screenshots: <a href="frontend/src/app/public/assets/">frontend/src/app/public/assets/</a></sub>
</p>

## Features

- Objective function input with Max / Min toggle
- Constraint builder with configurable variable and constraint counts plus unrestricted variable support
- Auto-detection of solving method: Standard Simplex or Two-Phase Simplex
- Solution statuses: Optimal, Infeasible, or Unbounded
- Step-by-step tableau viewer with highlighted entering column, pivot cell, and explanation bar
- Execution metrics: iteration count, pivot count, and final variable values
- JUnit 5 backend tests covering Primal Simplex maximization and unbounded detection

## Tech Stack

| Layer | Technology |
| :--- | :--- |
| Backend | Java 17, Spring Boot 3.2, Maven |
| Solver | Primal Simplex + Two-Phase Simplex (custom Java implementation) |
| Frontend | Angular 17, TypeScript 5.2 |
| Testing | JUnit 5 |
| API | Single REST endpoint: `POST /solve` |

## Structure

<details>
<summary><b>View directory tree</b></summary>

```text
lp-solver/
├── .github/workflows/ci.yml
├── docs/
│   ├── demo.gif
│   └── demo.mp4
├── backend/
│   ├── pom.xml
│   └── src/
│       ├── main/java/com/lpsolver/
│       │   ├── config/          # CORS configuration
│       │   ├── controller/      # REST API controller
│       │   ├── model/           # LpProblem, SolverResult, Tableau, enums
│       │   └── service/         # SolverService & SimplexService
│       └── test/java/com/lpsolver/
│           └── service/         # SolverServiceTest
└── frontend/
    ├── angular.json
    ├── package.json
    └── src/app/
        ├── core/                # Models & solver services
        ├── features/            # Problem input, results, tableau viewer
        └── public/assets/       # UI screenshots
```

</details>

## Run Locally

**Prerequisites:** Java 17+, Maven, Node.js 18+

**Backend**
```bash
cd backend
mvn spring-boot:run
```
API available at `http://localhost:8080`.

**Frontend**
```bash
cd frontend
npm install
npm start
```
App available at `http://localhost:4200`.

## Authors

Jana Rashed · Yousef Walid · Nour El Atawy

---

<div align="center">
<sub>
<strong>Jana Rashed</strong> &nbsp;·&nbsp;
<a href="https://github.com/janamirashed">GitHub</a> &nbsp;·&nbsp;
<a href="https://www.linkedin.com/in/jana-rashed/">LinkedIn</a> &nbsp;·&nbsp;
<a href="https://janamirashed.github.io/my-portfolio/">Portfolio</a>
</sub>
</div>
