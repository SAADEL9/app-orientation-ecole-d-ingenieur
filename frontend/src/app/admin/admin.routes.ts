import { Routes } from '@angular/router';
import { adminGuard } from '../auth/auth.guard';
import { AdminDocumentsComponent } from './admin-documents.component';
import { AdminEcolesComponent } from './admin-ecoles.component';
import { AdminFiliereDetailComponent } from './admin-filiere-detail.component';
import { AdminFilieresComponent } from './admin-filieres.component';
import { AdminShellComponent } from './admin-shell.component';
import { AdminStatistiquesComponent } from './admin-statistiques.component';
import { AdminUtilisateursComponent } from './admin-utilisateurs.component';

export const ADMIN_ROUTES: Routes = [
  {
    path: 'admin',
    component: AdminShellComponent,
    canActivate: [adminGuard],
    children: [
      { path: '', redirectTo: 'statistiques', pathMatch: 'full' },
      { path: 'utilisateurs', component: AdminUtilisateursComponent },
      { path: 'catalogue', redirectTo: 'catalogue/ecoles', pathMatch: 'full' },
      { path: 'catalogue/ecoles', component: AdminEcolesComponent },
      { path: 'catalogue/filieres', component: AdminFilieresComponent },
      { path: 'catalogue/filieres/:id', component: AdminFiliereDetailComponent },
      { path: 'statistiques', component: AdminStatistiquesComponent },
      { path: 'documents', component: AdminDocumentsComponent },
    ],
  },
];
