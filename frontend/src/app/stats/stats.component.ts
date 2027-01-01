import { Component } from '@angular/core';

@Component({
  selector: 'app-stats',
  standalone: true,
  template: `
    <ul class="stats">
      @for (s of stats; track s.label) {
        <li>
          <span class="ico" aria-hidden="true">
            @switch (s.icon) {
              @case ('school') {
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><path d="M3 10 12 4l9 6M5 10v8m4-8v8m6-8v8m4-8v8M3 20h18"/></svg>
              }
              @case ('grid') {
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><rect x="4" y="4" width="16" height="16" rx="3"/><path d="M9 9h6v6H9z"/></svg>
              }
              @case ('check') {
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><circle cx="12" cy="12" r="9"/><path d="m8 12.5 3 3 5-6"/></svg>
              }
            }
          </span>
          <div>
            <strong>{{ s.value }}</strong>
            <small>{{ s.label }}</small>
          </div>
        </li>
      }
    </ul>
  `,
  styles: [`
    .stats { list-style: none; margin: 0; padding: 11px 14px; display: flex; gap: 0; flex-wrap: nowrap; width: fit-content; max-width: 100%; background: rgba(255,255,255,.72); border: 1px solid var(--line); border-radius: 16px; box-shadow: 0 18px 40px -32px rgba(14,31,77,.5); backdrop-filter: blur(6px); }
    li { display: flex; align-items: center; gap: 8px; padding: 0 12px; white-space: nowrap; }
    li + li { border-left: 1px solid var(--line); }
    li:first-child { padding-left: 0; }
    li:last-child { padding-right: 0; }
    .ico { width: 32px; height: 32px; flex: 0 0 auto; border-radius: 10px; background: linear-gradient(135deg, #e4ecfa, var(--mint)); color: var(--teal-dark); display: grid; place-items: center; }
    .ico svg { width: 18px; height: 18px; }
    strong { display: block; font-size: 18px; letter-spacing: -.02em; }
    small { color: var(--muted); font-size: 11.5px; }
    @media (max-width: 620px) {
      .stats { width: 100%; flex-wrap: wrap; gap: 14px 0; }
      li { flex: 1 1 100%; padding: 0; white-space: normal; }
      li + li { border-left: 0; border-top: 1px solid var(--line); padding-top: 14px; }
    }
  `],
})
export class StatsComponent {
  stats = [
    { value: '+50', label: 'Écoles référencées', icon: 'school' },
    { value: '+30', label: 'Filières disponibles', icon: 'grid' },
    { value: '100%', label: 'Fiable et à jour', icon: 'check' },
  ];
}
