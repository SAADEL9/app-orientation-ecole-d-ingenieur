import { Injectable, signal } from '@angular/core';
import { CatalogKind } from './catalog.models';

@Injectable({ providedIn: 'root' })
export class ComparisonSelectionService {
  private readonly selected = signal<Record<CatalogKind, number[]>>({
    ecoles: [],
    filieres: [],
  });

  ids(kind: CatalogKind): number[] {
    return this.selected()[kind];
  }

  contains(kind: CatalogKind, id: number): boolean {
    return this.ids(kind).includes(id);
  }

  isFull(kind: CatalogKind): boolean {
    return this.ids(kind).length >= 3;
  }

  toggle(kind: CatalogKind, id: number): void {
    const current = this.ids(kind);
    if (current.includes(id)) {
      this.update(kind, current.filter((selectedId) => selectedId !== id));
    } else if (current.length < 3) {
      this.update(kind, [...current, id]);
    }
  }

  remove(kind: CatalogKind, id: number): void {
    this.update(kind, this.ids(kind).filter((selectedId) => selectedId !== id));
  }

  set(kind: CatalogKind, ids: number[]): void {
    this.update(kind, [...new Set(ids)].slice(0, 3));
  }

  private update(kind: CatalogKind, ids: number[]): void {
    this.selected.update((selection) => ({ ...selection, [kind]: ids }));
  }
}
