import { Component, inject } from '@angular/core';
import { AuthService, User } from '../auth/auth.service';

@Component({
  selector: 'app-admin',
  standalone: true,
  template: `
    <div class="admin-card">
      <h2>Gestion des rôles</h2>
      @if (error) {
        <p class="error">{{ error }}</p>
      }
      <table>
        <thead>
          <tr>
            <th>Nom</th>
            <th>Email</th>
            <th>Rôle</th>
          </tr>
        </thead>
        <tbody>
          @for (user of users; track user.id) {
            <tr>
              <td>{{ user.name }}</td>
              <td>{{ user.email }}</td>
              <td>
                <select [value]="user.role" (change)="changeRole(user, $any($event.target).value)">
                  <option value="STUDENT">Étudiant</option>
                  <option value="ADMIN">Admin</option>
                </select>
              </td>
            </tr>
          }
        </tbody>
      </table>
    </div>
  `,
  styles: [
    `
      .admin-card {
        max-width: 900px;
        margin: 40px auto;
        padding: 24px;
        border: 1px solid var(--line);
        border-radius: var(--radius);
        background: var(--surface);
      }
      h2 { margin-top: 0; }
      table { width: 100%; border-collapse: collapse; }
      th, td { text-align: left; padding: 10px 8px; border-bottom: 1px solid var(--line); }
      select { padding: 6px 8px; border: 1px solid var(--line); border-radius: 8px; font: inherit; }
      .error { color: #b00020; font-size: 13px; }
    `,
  ],
})
export class AdminComponent {
  private readonly auth = inject(AuthService);
  users: User[] = [];
  error = '';

  constructor() {
    this.auth.users().subscribe({
      next: (users) => (this.users = users),
      error: () => (this.error = 'Accès refusé ou serveur indisponible.'),
    });
  }

  changeRole(user: User, role: User['role']) {
    this.auth.setRole(user.id, role).subscribe({
      next: (updated) => (user.role = updated.role),
      error: () => (this.error = 'Impossible de changer le rôle.'),
    });
  }
}
