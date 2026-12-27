package com.saad.authservice.dto;

/** Compteurs agrégés des comptes utilisateurs (aucune donnée personnelle). */
public record StatistiquesUtilisateursDto(
        long totalUtilisateurs,
        long etudiants,
        long admins,
        long comptesActifs,
        long comptesDesactives,
        long nouveaux7Jours,
        long nouveaux30Jours
) {
}
