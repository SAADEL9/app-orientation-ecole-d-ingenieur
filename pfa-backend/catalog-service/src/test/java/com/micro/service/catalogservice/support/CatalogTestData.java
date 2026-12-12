package com.micro.service.catalogservice.support;

import com.micro.service.catalogservice.entity.CritereAdmission;
import com.micro.service.catalogservice.entity.EcoleIngenieur;
import com.micro.service.catalogservice.entity.Filiere;
import com.micro.service.catalogservice.entity.Formation;
import com.micro.service.catalogservice.entity.StatutEcole;

import java.util.ArrayList;
import java.util.List;

/**
 * Fabrique de données de test indépendante de la base de développement.
 */
public final class CatalogTestData {

    private CatalogTestData() {
    }

    public static EcoleIngenieur ecole(String nom, StatutEcole statut, String ville,
                                       String typeConcours, Integer fraisScolaire) {
        EcoleIngenieur ecole = new EcoleIngenieur();
        ecole.setNom(nom);
        ecole.setStatut(statut);
        ecole.setVille(ville);
        ecole.setTypeConcours(typeConcours);
        ecole.setFraisScolaire(fraisScolaire);
        return ecole;
    }

    public static Filiere ajouterFiliere(EcoleIngenieur ecole, String nom) {
        Filiere filiere = new Filiere();
        filiere.setNom(nom);
        filiere.setEcole(ecole);
        ecole.getFilieres().add(filiere);
        return filiere;
    }

    public static Formation ajouterFormation(Filiere filiere, String nom, String niveau,
                                             Integer duree, String description) {
        Formation formation = new Formation();
        formation.setNom(nom);
        formation.setNiveau(niveau);
        formation.setDuree(duree);
        formation.setDescription(description);
        formation.setFiliere(filiere);
        filiere.getFormations().add(formation);
        return formation;
    }

    public static CritereAdmission definirCritere(Formation formation, Double moyenneMin,
                                                  String... matieresCle) {
        CritereAdmission critere = new CritereAdmission();
        critere.setFormation(formation);
        critere.setMoyenneMin(moyenneMin);
        critere.setMatieresCle(new ArrayList<>(List.of(matieresCle)));
        formation.setCritere(critere);
        return critere;
    }

    /**
     * Jeu de données contrôlé pour les filtres RF7 : trois écoles aux
     * caractéristiques distinctes. FST porte deux formations de même niveau
     * pour vérifier l'absence de doublons après jointure, et EMSI deux filières
     * contenant « Génie ».
     */
    public static List<EcoleIngenieur> ecolesPourFiltres() {
        EcoleIngenieur emsi = ecole("EMSI", StatutEcole.PRIVE, "Casablanca", "Concours", 45000);
        Filiere infoEmsi = ajouterFiliere(emsi, "Génie informatique");
        ajouterFormation(infoEmsi, "Cycle ingénieur", "Cycle ingénieur", 5, "Formation d'ingénieur");
        Filiere civilEmsi = ajouterFiliere(emsi, "Génie civil");
        ajouterFormation(civilEmsi, "Cycle préparatoire", "Cycle préparatoire", 2, "Tronc commun");

        EcoleIngenieur ensa = ecole("ENSA", StatutEcole.PUBLIC, "Rabat", "Concours", 0);
        Filiere elecEnsa = ajouterFiliere(ensa, "Génie électrique");
        ajouterFormation(elecEnsa, "Cycle ingénieur", "Cycle ingénieur", 5, "Formation d'ingénieur");

        EcoleIngenieur fst = ecole("FST", StatutEcole.PUBLIC, "Fès", "Dossier", 3000);
        Filiere infoFst = ajouterFiliere(fst, "Génie informatique");
        ajouterFormation(infoFst, "Cycle ingénieur", "Cycle ingénieur", 5, "Formation d'ingénieur");
        ajouterFormation(infoFst, "Cycle ingénieur en alternance", "Cycle ingénieur", 5, "Formation en alternance");

        return List.of(emsi, ensa, fst);
    }

    /**
     * École complète : deux filières, une formation avec critère et matières clés,
     * une formation sans critère.
     */
    public static EcoleIngenieur ecoleComplete() {
        EcoleIngenieur ecole = ecole("EMSI", StatutEcole.PRIVE, "Casablanca", "Concours", 45000);

        Filiere genieInformatique = ajouterFiliere(ecole, "Génie informatique");
        Formation cycleIngenieur = ajouterFormation(
                genieInformatique,
                "Cycle ingénieur",
                "Cycle ingénieur",
                5,
                "Formation d'ingénieur en informatique"
        );
        definirCritere(cycleIngenieur, 13.5, "Mathématiques", "Physique");

        Filiere genieCivil = ajouterFiliere(ecole, "Génie civil");
        ajouterFormation(genieCivil, "Cycle préparatoire", "Cycle préparatoire", 2,
                "Tronc commun scientifique");

        return ecole;
    }
}
