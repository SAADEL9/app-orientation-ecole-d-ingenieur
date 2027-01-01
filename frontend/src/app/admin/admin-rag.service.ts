import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';

export interface DocumentRag {
  doc_id: string;
  title: string;
  source: string;
  version: string;
  indexed_at: string;
  school: string | null;
  program: string | null;
  level: string | null;
  chunks: number;
  created: boolean;
}

export interface DocumentRagUpload {
  file: File;
  title: string;
  source: string;
  version: string;
  school?: string;
  program?: string;
  level?: string;
}

@Injectable({ providedIn: 'root' })
export class AdminRagService {
  private readonly http = inject(HttpClient);
  private readonly api = '/api/coach/admin/documents';

  importer(document: DocumentRagUpload): Observable<DocumentRag> {
    const body = new FormData();
    body.append('file', document.file);
    body.append('title', document.title);
    body.append('source', document.source);
    body.append('version', document.version);
    for (const [champ, valeur] of [
      ['school', document.school],
      ['program', document.program],
      ['level', document.level],
    ] as const) {
      const texte = valeur?.trim();
      if (texte) {
        body.append(champ, texte);
      }
    }
    return this.http.post<DocumentRag>(`${this.api}/import`, body);
  }
}
