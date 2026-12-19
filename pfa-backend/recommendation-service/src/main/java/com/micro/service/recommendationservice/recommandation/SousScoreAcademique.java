package com.micro.service.recommendationservice.recommandation;

import com.micro.service.recommendationservice.client.dto.CategorieMatiereCode;
import com.micro.service.recommendationservice.client.dto.CritereDto;
import com.micro.service.recommendationservice.client.dto.MatiereForteDto;
import com.micro.service.recommendationservice.client.dto.ResumeAcademiqueDto;
import com.micro.service.recommendationservice.dto.MatiereCode;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.Normalizer;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

/**
 * Sous-score académique (0–100) d'une formation.
 *
 * <p>Formule (§3.2) :</p>
 * <ul>
 *   <li>seuil absent → sous-score neutre 60, admissible ;</li>
 *   <li>seuil atteint : {@code base = 70 + 30 × min(1, (moyenne − seuil) / max(0.01, 20 − seuil))} ;</li>
 *   <li>seuil non atteint : {@code base = 70 × moyenne / seuil} ;</li>
 *   <li>couverture des matières clés : {@code |clés ∩ fortes| / |clés|} (1 si aucune clé) ;</li>
 *   <li>{@code sousScore = round(0.75 × base + 0.25 × 100 × couverture)}.</li>
 * </ul>
 *
 * <p>Les matières fortes viennent des réponses ({@link MatiereCode}) et du relevé
 * de notes (notes ≥ 12). Les deux sources sont ramenées à un vocabulaire commun
 * de familles (« mathematiques », « physique », « chimie », « svt »,
 * « informatique », « sciences_ingenieur », « langues ») pour être comparées aux
 * libellés des matières clés du catalogue.</p>
 */
public final class SousScoreAcademique {

    private static final BigDecimal SOIXANTE = BigDecimal.valueOf(60);
    private static final BigDecimal SOIXANTE_DIX = BigDecimal.valueOf(70);
    private static final BigDecimal TRENTE = BigDecimal.valueOf(30);
    private static final BigDecimal VINGT = BigDecimal.valueOf(20);
    private static final BigDecimal DOUZE = BigDecimal.valueOf(12);
    private static final BigDecimal CENT = BigDecimal.valueOf(100);
    private static final BigDecimal PLANCHER_DENOMINATEUR = new BigDecimal("0.01");
    private static final BigDecimal PART_BASE = new BigDecimal("0.75");
    private static final BigDecimal PART_COUVERTURE = new BigDecimal("25");
    private static final int ECHELLE_CALCUL = 10;

    private SousScoreAcademique() {
    }

    public record Resultat(int score, boolean admissible, String explication) {
    }

    /**
     * Construit l'ensemble des familles de matières fortes de l'étudiant :
     * matières déclarées dans le questionnaire, plus les matières du relevé dont
     * la note est au moins égale à 12.
     */
    public static Set<String> famillesFortes(
            Collection<MatiereCode> matieresDeclarees,
            Optional<ResumeAcademiqueDto> resume
    ) {
        Set<String> familles = new LinkedHashSet<>();
        if (matieresDeclarees != null) {
            matieresDeclarees.stream().filter(Objects::nonNull)
                    .forEach(matiere -> ajouterFamillesMatiere(matiere, familles));
        }
        if (resume != null && resume.isPresent() && resume.get().meilleuresMatieres() != null) {
            for (MatiereForteDto matiere : resume.get().meilleuresMatieres()) {
                if (matiere == null || matiere.note() == null || matiere.note().compareTo(DOUZE) < 0) {
                    continue;
                }
                ajouterFamillesCode(matiere.matiereCode(), familles);
                ajouterFamillesTexte(matiere.matiere(), familles);
                ajouterFamillesCategorie(matiere.categorie(), familles);
            }
        }
        return Set.copyOf(familles);
    }

    public static Resultat calculer(BigDecimal moyenne, CritereDto critere, Set<String> famillesFortes) {
        Objects.requireNonNull(moyenne, "moyenne");
        if (critere == null || critere.moyenneMin() == null) {
            return new Resultat(60, true, GenerateurExplication.academiqueSansSeuil());
        }
        BigDecimal seuil = BigDecimal.valueOf(critere.moyenneMin());
        boolean admissible = moyenne.compareTo(seuil) >= 0;
        BigDecimal base = base(moyenne, seuil, admissible);

        Set<String> fortes = famillesFortes == null ? Set.of() : famillesFortes;
        Map<String, String> clesDistinctes = clesDistinctes(critere.matieresCle());
        int totalCles = clesDistinctes.size();
        int couvertes = 0;
        for (String cle : clesDistinctes.values()) {
            Set<String> famillesCle = famillesDepuisTexte(cle);
            if (famillesCle.stream().anyMatch(fortes::contains)) {
                couvertes++;
            }
        }
        BigDecimal couverture = totalCles == 0
                ? BigDecimal.ONE
                : BigDecimal.valueOf(couvertes)
                        .divide(BigDecimal.valueOf(totalCles), ECHELLE_CALCUL, RoundingMode.HALF_UP);

        BigDecimal sousScore = base.multiply(PART_BASE)
                .add(couverture.multiply(PART_COUVERTURE));
        int arrondi = borner(sousScore.setScale(0, RoundingMode.HALF_UP).intValue());
        return new Resultat(arrondi, admissible,
                GenerateurExplication.academique(moyenne, seuil, couvertes, totalCles));
    }

    private static BigDecimal base(BigDecimal moyenne, BigDecimal seuil, boolean admissible) {
        if (admissible) {
            BigDecimal marge = moyenne.subtract(seuil);
            BigDecimal denominateur = VINGT.subtract(seuil).max(PLANCHER_DENOMINATEUR);
            BigDecimal progression = marge.divide(denominateur, ECHELLE_CALCUL, RoundingMode.HALF_UP);
            if (progression.compareTo(BigDecimal.ONE) > 0) {
                progression = BigDecimal.ONE;
            }
            return SOIXANTE_DIX.add(TRENTE.multiply(progression));
        }
        return SOIXANTE_DIX.multiply(moyenne).divide(seuil, ECHELLE_CALCUL, RoundingMode.HALF_UP);
    }

    private static Map<String, String> clesDistinctes(List<String> matieresCle) {
        Map<String, String> distinctes = new LinkedHashMap<>();
        if (matieresCle != null) {
            for (String cle : matieresCle) {
                if (cle != null && !cle.isBlank()) {
                    distinctes.putIfAbsent(normaliser(cle), cle);
                }
            }
        }
        return distinctes;
    }

    private static int borner(int valeur) {
        return Math.max(0, Math.min(100, valeur));
    }

    // --- Vocabulaire des matières ------------------------------------------

    private static void ajouterFamillesMatiere(MatiereCode matiere, Set<String> familles) {
        switch (matiere) {
            case MATHS -> familles.add("mathematiques");
            case PHYSIQUE -> familles.add("physique");
            case CHIMIE -> familles.add("chimie");
            case SVT -> familles.add("svt");
            case INFORMATIQUE -> familles.add("informatique");
            case SCIENCES_INGENIEUR -> familles.add("sciences_ingenieur");
            case LANGUES -> familles.add("langues");
        }
    }

    private static void ajouterFamillesCode(String code, Set<String> familles) {
        if (code == null || code.isBlank()) {
            return;
        }
        String normalise = code.trim().toUpperCase(Locale.ROOT);
        switch (normalise) {
            case "MATH", "MATHS" -> familles.add("mathematiques");
            case "PC" -> {
                familles.add("physique");
                familles.add("chimie");
            }
            case "SVT" -> familles.add("svt");
            case "SI" -> familles.add("sciences_ingenieur");
            case "ANG", "FR", "AR" -> familles.add("langues");
            case "INFO" -> familles.add("informatique");
            default -> {
                // Code inconnu : le libellé et la catégorie de la matière prennent le relais.
            }
        }
    }

    private static void ajouterFamillesCategorie(CategorieMatiereCode categorie, Set<String> familles) {
        if (categorie == null) {
            return;
        }
        switch (categorie) {
            case MATHEMATIQUES -> familles.add("mathematiques");
            case PHYSIQUE_CHIMIE -> {
                familles.add("physique");
                familles.add("chimie");
            }
            case SVT -> familles.add("svt");
            case SCIENCES_INGENIEUR -> familles.add("sciences_ingenieur");
            case INFORMATIQUE -> familles.add("informatique");
            case LANGUES -> familles.add("langues");
            case SCIENCES_AGRONOMIQUES, SCIENCES_HUMAINES, EDUCATION_ISLAMIQUE, EPS -> {
                // Aucune correspondance avec les matières clés du catalogue.
            }
        }
    }

    private static void ajouterFamillesTexte(String texte, Set<String> familles) {
        familles.addAll(famillesDepuisTexte(texte));
    }

    /**
     * Ramène un libellé de matière (catalogue, relevé ou code) vers les familles
     * canoniques. Un libellé inconnu est conservé normalisé pour permettre une
     * correspondance exacte ultérieure.
     */
    static Set<String> famillesDepuisTexte(String texte) {
        if (texte == null || texte.isBlank()) {
            return Set.of();
        }
        String normalise = normaliser(texte);
        Set<String> familles = new LinkedHashSet<>();
        if (normalise.contains("math")) {
            familles.add("mathematiques");
        }
        boolean physique = normalise.contains("physique");
        boolean chimie = normalise.contains("chimie");
        if (physique) {
            familles.add("physique");
        }
        if (chimie) {
            familles.add("chimie");
        }
        if (normalise.contains("informatique") || normalise.equals("info")) {
            familles.add("informatique");
        }
        if (normalise.equals("svt") || normalise.contains("biologie")
                || (normalise.contains("science") && normalise.contains("vie"))) {
            familles.add("svt");
        }
        if (normalise.contains("ingenieur") || normalise.contains("technologie")
                || normalise.contains("sciences industrielles")) {
            familles.add("sciences_ingenieur");
        }
        if (normalise.contains("langue") || normalise.contains("anglais")
                || normalise.contains("francais") || normalise.contains("arabe")) {
            familles.add("langues");
        }
        if (familles.isEmpty()) {
            familles.add(normalise);
        }
        return familles;
    }

    private static String normaliser(String valeur) {
        String sansAccents = Normalizer.normalize(valeur.trim(), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "");
        return sansAccents.toLowerCase(Locale.ROOT).replaceAll("\\s+", " ");
    }
}
