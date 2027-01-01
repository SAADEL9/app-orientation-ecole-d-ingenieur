import { Pipe, PipeTransform } from '@angular/core';

const ESCAPES: Record<string, string> = {
  '&': '&amp;',
  '<': '&lt;',
  '>': '&gt;',
  '"': '&quot;',
  "'": '&#39;',
};

function escapeHtml(text: string): string {
  return text.replace(/[&<>"']/g, (char) => ESCAPES[char]);
}

/** Applique le formatage en ligne sur du texte déjà échappé. */
function inline(text: string): string {
  return escapeHtml(text)
    .replace(/\[([^\]]+)\]\((https?:\/\/[^\s)]+)\)/g, '<a href="$2" target="_blank" rel="noopener noreferrer">$1</a>')
    .replace(/\*\*([^*]+)\*\*/g, '<strong>$1</strong>')
    .replace(/`([^`]+)`/g, '<code>$1</code>');
}

/**
 * Transforme une réponse du coach (texte brut ou markdown léger) en HTML sûr :
 * titres, listes, lignes de détail indentées, gras, code et liens http(s).
 */
export function formatCoachAnswer(text: string): string {
  const lines = text.replace(/\r\n?/g, '\n').split('\n');
  const out: string[] = [];
  let list: 'ul' | 'ol' | null = null;
  let liOpen = false;
  let paragraph: string[] = [];

  const closeLi = () => {
    if (liOpen) {
      out.push('</li>');
      liOpen = false;
    }
  };
  const closeList = () => {
    closeLi();
    if (list) {
      out.push(list === 'ul' ? '</ul>' : '</ol>');
      list = null;
    }
  };
  const flushParagraph = () => {
    if (paragraph.length) {
      out.push(`<p>${paragraph.map(inline).join('<br>')}</p>`);
      paragraph = [];
    }
  };

  for (let index = 0; index < lines.length; index++) {
    const raw = lines[index].replace(/\s+$/, '');
    const trimmed = raw.trim();

    if (!trimmed) {
      flushParagraph();
      let next = index + 1;
      while (next < lines.length && !lines[next].trim()) next++;
      const following = next < lines.length ? lines[next] : '';
      const continues =
        (list === 'ul' && /^\s*[-*•]\s+/.test(following)) ||
        (list === 'ol' && /^\s*\d+[.)]\s+/.test(following));
      if (!continues) closeList();
      continue;
    }

    const heading = raw.match(/^\s*(#{1,4})\s+(.*)$/);
    if (heading) {
      flushParagraph();
      closeList();
      const level = heading[1].length <= 2 ? 3 : 4;
      out.push(`<h${level}>${inline(heading[2].trim())}</h${level}>`);
      continue;
    }

    if (/^\s*(---+|\*\*\*+|___+)\s*$/.test(raw)) {
      flushParagraph();
      closeList();
      out.push('<hr>');
      continue;
    }

    const bullet = raw.match(/^\s*[-*•]\s+(.*)$/);
    const ordered = raw.match(/^\s*\d+[.)]\s+(.*)$/);
    if (bullet || ordered) {
      flushParagraph();
      const kind = bullet ? 'ul' : 'ol';
      if (list !== kind) {
        closeList();
        out.push(kind === 'ul' ? '<ul>' : '<ol>');
        list = kind;
      } else {
        closeLi();
      }
      liOpen = true;
      out.push(`<li>${inline((bullet ?? ordered)![1].trim())}`);
      continue;
    }

    const indented = raw.match(/^\s{2,}(\S.*)$/);
    if (indented && list && liOpen) {
      flushParagraph();
      const detail = indented[1].trim();
      const labeled = detail.match(/^([^:]{1,60}?)\s*:\s*(.+)$/);
      out.push(
        labeled
          ? `<div class="detail"><span class="detail-label">${inline(labeled[1])}</span><span>${inline(labeled[2])}</span></div>`
          : `<div class="detail">${inline(detail)}</div>`
      );
      continue;
    }

    closeList();
    paragraph.push(trimmed);
  }

  flushParagraph();
  closeList();
  return out.join('');
}

@Pipe({ name: 'coachAnswer', standalone: true, pure: true })
export class CoachAnswerPipe implements PipeTransform {
  transform(value: string): string {
    return formatCoachAnswer(value);
  }
}
