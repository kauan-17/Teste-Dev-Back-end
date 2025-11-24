import { bootstrapApplication } from '@angular/platform-browser';
import { AppComponent } from './app/app.component';
import { provideRouter, Routes } from '@angular/router';
import { provideHttpClient } from '@angular/common/http';
import { HomeComponent } from './app/pages/home/home.component';
import { MainMenuComponent } from './app/pages/main-menu/main-menu.component';
import { ReceitasSearchComponent } from './app/pages/receitas/receitas-search.component';

const routes: Routes = [
  { path: '', component: MainMenuComponent },
  { path: 'chamados', component: HomeComponent },
  { path: 'receitas', component: ReceitasSearchComponent }
];

bootstrapApplication(AppComponent, {
  providers: [provideRouter(routes), provideHttpClient()]
}).catch(err => console.error(err));