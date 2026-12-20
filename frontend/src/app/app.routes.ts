import { Routes } from '@angular/router';
import { HomeComponent } from './home/home.component';
import { LoginComponent } from './auth/login/login.component';
import { RegisterComponent } from './auth/register/register.component';
import { ProfileComponent } from './auth/profile/profile.component';
import { ForgotPasswordComponent } from './auth/forgot-password/forgot-password.component';
import { ResetPasswordComponent } from './auth/reset-password/reset-password.component';
import { AdminComponent } from './admin/admin.component';
import { StudentProfileComponent } from './student-profile/student-profile.component';
import { adminGuard, authGuard } from './auth/auth.guard';
import { CatalogListComponent } from './catalog/catalog-list.component';
import { CatalogDetailComponent } from './catalog/catalog-detail.component';
import { CatalogComparisonComponent } from './catalog/catalog-comparison.component';
import { RecommendationListComponent } from './recommendation/recommendation-list.component';

export const routes: Routes = [
  { path: '', component: HomeComponent },
  { path: 'catalogue', redirectTo: 'catalogue/ecoles', pathMatch: 'full' },
  { path: 'catalogue/comparer/ecoles', component: CatalogComparisonComponent, data: { kind: 'ecoles' } },
  { path: 'catalogue/comparer/filieres', component: CatalogComparisonComponent, data: { kind: 'filieres' } },
  { path: 'catalogue/ecoles/:id', component: CatalogDetailComponent, data: { kind: 'ecoles' } },
  { path: 'catalogue/filieres/:id', component: CatalogDetailComponent, data: { kind: 'filieres' } },
  { path: 'catalogue/ecoles', component: CatalogListComponent, data: { kind: 'ecoles' } },
  { path: 'catalogue/filieres', component: CatalogListComponent, data: { kind: 'filieres' } },
  { path: 'login', component: LoginComponent },
  { path: 'register', component: RegisterComponent },
  { path: 'forgot-password', component: ForgotPasswordComponent },
  { path: 'reset-password', component: ResetPasswordComponent },
  { path: 'profile', component: ProfileComponent, canActivate: [authGuard] },
  { path: 'mon-profil', component: StudentProfileComponent, canActivate: [authGuard] },
  { path: 'questionnaire', loadComponent: () => import('./questionnaire/questionnaire.component').then(m => m.QuestionnaireComponent), canActivate: [authGuard] },
  { path: 'recommandations', component: RecommendationListComponent, canActivate: [authGuard] },
  { path: 'admin', component: AdminComponent, canActivate: [adminGuard] },
];
