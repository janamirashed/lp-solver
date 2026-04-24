import { Routes } from '@angular/router';

export const routes: Routes = [
  { path: '', redirectTo: 'solver', pathMatch: 'full' },
  {
    path: 'solver',
    loadComponent: () =>
      import('./features/problem-input/problem-input.component').then(m => m.ProblemInputComponent),
  },
  {
    path: 'results',
    loadComponent: () =>
      import('./features/results/results.component').then(m => m.ResultsComponent),
  },
  {
    path: 'results/steps',
    loadComponent: () =>
      import('./features/tableau-viewer/tableau-viewer.component').then(m => m.TableauViewerComponent),
  },
];
