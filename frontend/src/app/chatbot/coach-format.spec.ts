import { formatCoachAnswer } from './coach-format';

describe('formatCoachAnswer', () => {
  it('structure les titres, paragraphes, listes et détails indentés', () => {
    const html = formatCoachAnswer(
      '## Frais et admission\n\nVoici les points clés :\n- **Frais** annuels : 30 000 MAD\n- Dossier en ligne\n\n1. Génie Informatique — EMI\n   Score : 90/100\n   Conditions d\'accès : concours national'
    );
    expect(html).toContain('<h3>Frais et admission</h3>');
    expect(html).toContain('<ul><li><strong>Frais</strong> annuels : 30 000 MAD</li><li>Dossier en ligne</li></ul>');
    expect(html).toContain('<ol><li>Génie Informatique — EMI');
    expect(html).toContain('<div class="detail"><span class="detail-label">Score</span><span>90/100</span></div>');
    expect(html).toContain('<span class="detail-label">Conditions d&#39;accès</span>');
    expect(html).toContain('</li></ol>');
  });

  it('échappe le HTML et refuse les liens non http(s)', () => {
    const html = formatCoachAnswer('<script>alert(1)</script> [lien](javascript:alert(1)) [site](https://example.com/?a=1&b=2)');
    expect(html).not.toContain('<script>');
    expect(html).toContain('&lt;script&gt;');
    expect(html).not.toContain('href="javascript:');
    expect(html).toContain('<a href="https://example.com/?a=1&amp;b=2"');
  });
});
