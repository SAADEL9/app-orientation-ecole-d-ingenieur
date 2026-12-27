import { Component, OnDestroy, inject } from '@angular/core';
import { firstValueFrom, Subject, switchMap, debounceTime, map, distinctUntilChanged, takeUntil, catchError, of, finalize } from 'rxjs';
import { AuthService, Role, User } from '../auth/auth.service';
import { messageErreurAdmin } from './admin-errors';
import { Page } from './admin.models';

type FiltreRole = Role | '';

interface Confirmation {
  user: User;
  role: Role;
}

@Component({
  selector: 'app-admin-utilisateurs',
  standalone: true,
  template: `
    <section class="admin-card">
      <header class="card-head">
        <div>
          <h2>Utilisateurs</h2>
          <p class="hint">Recherchez, filtrez, changez les rôles et activez ou désactivez les comptes.</p>
        </div>
      </header>

      <div class="filtres">
        <div class="champ">
          <label for="users-recherche">Rechercher</label>
          <input
            id="users-recherche"
            type="search"
            placeholder="Nom ou email"
            [value]="saisie"
            (input)="onRecherche($event)"
          />
        </div>
        <div class="champ">
          <label for="users-role">Rôle</label>
          <select id="users-role" [value]="role" (change)="onRoleChange($event)">
            <option value="">Tous</option>
            <option value="STUDENT">Étudiant</option>
            <option value="ADMIN">Admin</option>
          </select>
        </div>
        <p class="compteur">{{ totalElements }} utilisateur{{ totalElements > 1 ? 's' : '' }}</p>
      </div>

      <p class="succes" role="status" aria-live="polite">{{ succes }}</p>
      <p class="erreur" role="alert" aria-live="assertive">{{ erreurAction }}</p>

      @if (loading) {
        <p class="etat">Chargement des utilisateurs.</p>
      } @else if (erreur) {
        <div class="etat">
          <p class="erreur" role="alert" aria-live="assertive">{{ erreur }}</p>
          <button type="button" class="btn outline" (click)="reessayer()">Réessayer</button>
        </div>
      } @else if (utilisateurs.length === 0) {
        <p class="etat">Aucun utilisateur trouvé.</p>
      } @else {
        <div class="table-wrap">
          <table>
            <thead>
              <tr>
                <th>Nom</th>
                <th>Email</th>
                <th>Fournisseur</th>
                <th>Rôle</th>
                <th>Statut</th>
                <th>Inscription</th>
                <th>Actions</th>
              </tr>
            </thead>
            <tbody>
              @for (user of utilisateurs; track user.id) {
                <tr>
                  <td>
                    {{ user.name }}
                    @if (estCourant(user)) {
                      <span class="note">(vous)</span>
                    }
                  </td>
                  <td>{{ user.email }}</td>
                  <td>{{ libelleFournisseur(user.provider) }}</td>
                  <td>{{ libelleRole(user.role) }}</td>
                  <td>
                    <span class="statut" [class.inactif]="!user.actif">{{ user.actif ? 'Actif' : 'Inactif' }}</span>
                  </td>
                  <td>{{ formaterDate(user.createdAt) }}</td>
                  <td class="cell-actions">
                    <div class="actions-ligne">
                      <select
                        class="role-select"
                        [attr.aria-label]="'Rôle de ' + user.name"
                        [value]="user.role"
                        (change)="demanderChangementRole(user, $event)"
                        [disabled]="estCourant(user) || actionEnCours"
                      >
                        <option value="STUDENT">Étudiant</option>
                        <option value="ADMIN">Admin</option>
                      </select>
                      <button
                        type="button"
                        class="btn ghost small"
                        [class.danger-texte]="user.actif"
                        (click)="demanderStatut(user)"
                        [disabled]="estCourant(user) || actionEnCours"
                        [attr.aria-label]="(user.actif ? 'Désactiver ' : 'Activer ') + user.name"
                      >
                        {{ user.actif ? 'Désactiver' : 'Activer' }}
                      </button>
                    </div>

                    @if (confirmationRole && confirmationRole.user.id === user.id) {
                      <div class="confirmation" role="group" [attr.aria-label]="'Confirmer le changement de rôle de ' + user.name">
                        <span>Passer {{ user.name }} en {{ libelleRole(confirmationRole.role) }} ?</span>
                        <button
                          type="button"
                          class="btn primary small"
                          (click)="confirmerChangementRole()"
                          [disabled]="actionEnCours"
                        >
                          {{ actionEnCours ? 'Enregistrement.' : 'Confirmer' }}
                        </button>
                        <button type="button" class="btn ghost small" (click)="annulerConfirmation()" [disabled]="actionEnCours">
                          Annuler
                        </button>
                      </div>
                    }

                    @if (confirmationStatut && confirmationStatut.id === user.id) {
                      <div class="confirmation" role="group" [attr.aria-label]="'Confirmer le changement de statut de ' + user.name">
                        <span>{{ user.actif ? 'Désactiver' : 'Activer' }} le compte de {{ user.name }} ?</span>
                        <button
                          type="button"
                          class="btn primary small"
                          (click)="confirmerChangementStatut()"
                          [disabled]="actionEnCours"
                        >
                          {{ actionEnCours ? 'Enregistrement.' : 'Confirmer' }}
                        </button>
                        <button type="button" class="btn ghost small" (click)="annulerConfirmation()" [disabled]="actionEnCours">
                          Annuler
                        </button>
                      </div>
                    }
                  </td>
                </tr>
              }
            </tbody>
          </table>
        </div>

        <div class="pagination" role="navigation" aria-label="Pagination des utilisateurs">
          <button
            type="button"
            class="btn ghost small"
            (click)="changerPage(-1)"
            [disabled]="page === 0 || loading || actionEnCours"
          >
            Précédent
          </button>
          <span>Page {{ page + 1 }} / {{ totalPages }}</span>
          <button
            type="button"
            class="btn ghost small"
            (click)="changerPage(1)"
            [disabled]="!pageSuivanteDisponible || loading || actionEnCours"
          >
            Suivant
          </button>
        </div>
      }
    </section>
  `,
  styles: [
    `
      .admin-card { background: var(--surface); border: 1px solid var(--line); border-radius: var(--radius); padding: 24px; }
      .card-head { display: flex; flex-wrap: wrap; align-items: flex-start; justify-content: space-between; gap: 14px; }
      h2 { margin: 0 0 4px; font-size: 22px; }
      .hint { margin: 0; color: var(--muted); font-size: 14px; }
      .filtres { display: flex; flex-wrap: wrap; align-items: flex-end; gap: 14px; margin-top: 18px; }
      .champ { display: flex; flex-direction: column; gap: 6px; }
      label { font-size: 13px; font-weight: 600; color: var(--muted); }
      input, select { padding: 10px 12px; border: 1px solid var(--line); border-radius: 10px; font: inherit; background: #fff; color: var(--text); }
      input[type='search'] { min-width: 240px; }
      .compteur { margin: 0 0 9px auto; color: var(--muted); font-size: 14px; }
      .succes { margin: 12px 0 0; color: #136a52; font-size: 14px; font-weight: 600; }
      .succes:empty, .erreur:empty { display: none; }
      .erreur { margin: 12px 0 0; color: #b00020; font-size: 14px; }
      .btn.small { padding: 8px 12px; font-size: 13px; border-radius: 9px; }
      .danger-texte { color: #b00020; }
      .table-wrap { margin-top: 18px; overflow-x: auto; }
      table { width: 100%; border-collapse: collapse; font-size: 14px; }
      th, td { text-align: left; padding: 10px 8px; border-bottom: 1px solid var(--line); vertical-align: middle; }
      th { font-size: 12px; text-transform: uppercase; letter-spacing: .04em; color: var(--muted); white-space: nowrap; }
      .note { color: var(--muted); font-size: 12px; font-weight: 600; }
      .statut { padding: 3px 8px; border-radius: 999px; background: #e6f4ee; color: #136a52; font-size: 12px; font-weight: 600; }
      .statut.inactif { background: #fdecef; color: #b00020; }
      .cell-actions { min-width: 240px; }
      .actions-ligne { display: flex; flex-wrap: wrap; align-items: center; gap: 8px; }
      .role-select { padding: 7px 9px; font-size: 13px; }
      .confirmation { display: flex; flex-wrap: wrap; align-items: center; gap: 8px; margin-top: 8px; font-size: 13px; }
      .etat { margin: 18px 0 0; color: var(--muted); }
      .etat .erreur { margin: 0 0 10px; }
      .pagination { display: flex; flex-wrap: wrap; align-items: center; justify-content: center; gap: 12px; margin-top: 18px; font-size: 14px; color: var(--muted); }
    `,
  ],
})
export class AdminUtilisateursComponent implements OnDestroy {
  private readonly auth = inject(AuthService);

  readonly taillePage = 10;

  saisie = '';
  private recherche = '';
  role: FiltreRole = '';
  page = 0;

  private pageData: Page<User> | null = null;
  loading = true;
  erreur = '';
  succes = '';
  erreurAction = '';

  confirmationRole: Confirmation | null = null;
  confirmationStatut: User | null = null;
  actionEnCours = false;

  private readonly rechercheSaisie$ = new Subject<string>();
  private readonly commande$ = new Subject<void>();
  private readonly destruction$ = new Subject<void>();

  constructor() {
    this.rechercheSaisie$
      .pipe(debounceTime(300), map((valeur) => valeur.trim()), distinctUntilChanged(), takeUntil(this.destruction$))
      .subscribe((texte) => {
        this.recherche = texte;
        this.page = 0;
        this.annulerConfirmation();
        this.commande$.next();
      });

    this.commande$
      .pipe(
        switchMap(() => this.executerRequete()),
        takeUntil(this.destruction$),
      )
      .subscribe();

    this.commande$.next();
  }

  ngOnDestroy(): void {
    this.destruction$.next();
    this.destruction$.complete();
    this.rechercheSaisie$.complete();
    this.commande$.complete();
  }

  get utilisateurs(): User[] {
    return this.pageData?.content ?? [];
  }

  get totalElements(): number {
    return this.pageData?.totalElements ?? 0;
  }

  get totalPages(): number {
    return Math.max(1, this.pageData?.totalPages ?? 1);
  }

  get pageSuivanteDisponible(): boolean {
    return this.page + 1 < (this.pageData?.totalPages ?? 0);
  }

  estCourant(user: User): boolean {
    return this.auth.currentUser?.id === user.id;
  }

  onRecherche(event: Event): void {
    const valeur = (event.target as HTMLInputElement | null)?.value ?? '';
    this.saisie = valeur;
    this.rechercheSaisie$.next(valeur);
  }

  onRoleChange(event: Event): void {
    const valeur = (event.target as HTMLSelectElement | null)?.value ?? '';
    this.role = valeur === 'STUDENT' || valeur === 'ADMIN' ? valeur : '';
    this.page = 0;
    this.annulerConfirmation();
    this.commande$.next();
  }

  reessayer(): void {
    this.commande$.next();
  }

  changerPage(delta: number): void {
    const cible = this.page + delta;
    if (cible < 0 || cible >= (this.pageData?.totalPages ?? 0)) {
      return;
    }
    this.page = cible;
    this.annulerConfirmation();
    this.commande$.next();
  }

  demanderChangementRole(user: User, event: Event): void {
    const select = event.target as HTMLSelectElement | null;
    const role = select?.value as Role | undefined;
    if (select) {
      select.value = user.role;
    }
    if (!role || role === user.role) {
      return;
    }
    this.confirmationRole = { user, role };
    this.confirmationStatut = null;
    this.erreurAction = '';
    this.succes = '';
  }

  demanderStatut(user: User): void {
    this.confirmationStatut = user;
    this.confirmationRole = null;
    this.erreurAction = '';
    this.succes = '';
  }

  annulerConfirmation(): void {
    this.confirmationRole = null;
    this.confirmationStatut = null;
  }

  async confirmerChangementRole(): Promise<void> {
    const confirmation = this.confirmationRole;
    if (!confirmation || this.actionEnCours) {
      return;
    }
    this.actionEnCours = true;
    this.erreurAction = '';
    this.succes = '';
    try {
      const misAJour = await firstValueFrom(this.auth.setRole(confirmation.user.id, confirmation.role));
      this.confirmationRole = null;
      this.succes = `Rôle de ${misAJour.name} : ${this.libelleRole(misAJour.role)}.`;
      await this.rafraichir();
    } catch (error) {
      this.erreurAction = messageErreurAdmin(error, 'Impossible de changer le rôle de cet utilisateur.');
    } finally {
      this.actionEnCours = false;
    }
  }

  async confirmerChangementStatut(): Promise<void> {
    const user = this.confirmationStatut;
    if (!user || this.actionEnCours) {
      return;
    }
    const actif = !user.actif;
    this.actionEnCours = true;
    this.erreurAction = '';
    this.succes = '';
    try {
      const misAJour = await firstValueFrom(this.auth.setStatut(user.id, actif));
      this.confirmationStatut = null;
      this.succes = misAJour.actif ? `Compte de ${misAJour.name} activé.` : `Compte de ${misAJour.name} désactivé.`;
      await this.rafraichir();
    } catch (error) {
      this.erreurAction = messageErreurAdmin(
        error,
        actif ? 'Impossible d’activer ce compte.' : 'Impossible de désactiver ce compte.',
      );
    } finally {
      this.actionEnCours = false;
    }
  }

  libelleRole(role: Role): string {
    return role === 'ADMIN' ? 'Admin' : 'Étudiant';
  }

  libelleFournisseur(provider?: string | null): string {
    if (!provider) {
      return '—';
    }
    const normalise = provider.toUpperCase();
    if (normalise === 'LOCAL') {
      return 'Local';
    }
    if (normalise === 'GOOGLE') {
      return 'Google';
    }
    return provider;
  }

  formaterDate(iso?: string | null): string {
    if (!iso) {
      return '—';
    }
    const date = new Date(iso);
    if (Number.isNaN(date.getTime())) {
      return '—';
    }
    return date.toLocaleDateString('fr-FR', { timeZone: 'UTC' });
  }

  private executerRequete() {
    this.loading = true;
    this.erreur = '';
    return this.auth
      .users({
        recherche: this.recherche,
        role: this.role,
        page: this.page,
        size: this.taillePage,
      })
      .pipe(
        map((page) => {
          this.pageData = page;
        }),
        catchError((error) => {
          this.pageData = null;
          this.erreur = messageErreurAdmin(error, 'Impossible de charger les utilisateurs.');
          return of(void 0);
        }),
        finalize(() => {
          this.loading = false;
        }),
      );
  }

  private async rafraichir(): Promise<void> {
    await firstValueFrom(this.executerRequete());
  }
}
