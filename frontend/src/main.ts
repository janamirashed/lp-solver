import { bootstrapApplication } from '@angular/platform-browser';
import { AppComponent } from './app/app.component';

// TODO: bootstrap with appConfig (routes, provideHttpClient, etc.)
bootstrapApplication(AppComponent).catch(err => console.error(err));
