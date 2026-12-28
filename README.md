<div align="center">

# LP Solver

**A full-stack linear programming solver implementing Primal Simplex and Two-Phase Simplex, with a step-by-step tableau viewer showing each pivot.**

[![Java](https://img.shields.io/badge/Java-ED8B00?style=flat-square&logo=openjdk&logoColor=white)](https://www.java.com/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-6DB33F?style=flat-square&logo=springboot&logoColor=white)](https://spring.io/projects/spring-boot)
[![Angular](https://img.shields.io/badge/Angular-DD0031?style=flat-square&logo=angular&logoColor=white)](https://angular.dev/)

<sub>
<a href="#overview">Overview</a> &nbsp;·&nbsp;
<a href="#screenshots">Screenshots</a> &nbsp;·&nbsp;
<a href="#features">Features</a> &nbsp;·&nbsp;
<a href="#tech-stack">Tech Stack</a> &nbsp;·&nbsp;
<a href="#running-locally">Run Locally</a>
</sub>

</div>

---

## Overview

Users define an LP problem (objective function, constraints, variable types) through a form, and the backend solves it using either Primal Simplex or Two-Phase Simplex (auto-detected based on the problem structure). The result page shows the solution status, optimal value, and variable assignments. A tableau viewer then lets the user step through every simplex iteration with highlighted pivot cells and basis tracking.

---

## Screenshots

<div align="center">
  <img src="frontend/src/app/public/assets/1.png" width="32%" alt="Problem Input" />
  <img src="frontend/src/app/public/assets/2.png" width="32%" alt="Results" />
  <img src="frontend/src/app/public/assets/4.png" width="32%" alt="Tableau Viewer" />
</div>

---

## Features

- Objective function input with Max/Min toggle
- Constraint builder with configurable row count and unrestricted variable marking
- Auto-detection of solving method: Standard Simplex or Two-Phase
- Solution status: Optimal, Infeasible, or Unbounded
- Step-by-step tableau viewer with entering variable and pivot cell highlighted
- Metrics: iteration count, pivot count, and final variable values

---

## Tech Stack

| Layer | Technology |
| :--- | :--- |
| Backend | Java 17, Spring Boot, Maven |
| Solver | Primal Simplex + Two-Phase Simplex (custom Java implementation) |
| Frontend | Angular, TypeScript |
| API | Single REST endpoint: `POST /solve` |

---

## Running Locally

**Prerequisites:** Java 17+, Maven, Node.js 18+

**Backend**
```bash
cd backend
./mvnw spring-boot:run
```
API available at `http://localhost:8080`

**Frontend**
```bash
cd frontend
npm install
npm run dev
```
App available at `http://localhost:4200`

---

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
