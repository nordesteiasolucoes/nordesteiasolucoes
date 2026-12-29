import { bootstrapApplication } from '@angular/platform-browser';
import { provideHttpClient } from '@angular/common/http';
import { provideZoneChangeDetection } from '@angular/core';
import { WorkbenchComponent } from './app/workbench.component';
bootstrapApplication(WorkbenchComponent, { providers: [provideHttpClient(), provideZoneChangeDetection({eventCoalescing:true})] })
  .catch(error => console.error(error));
