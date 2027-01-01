package com.saad.authservice.service;

import com.saad.authservice.dto.UserDto;
import com.saad.authservice.dto.UserMapper;
import com.saad.authservice.entities.Role;
import com.saad.authservice.entities.User;
import com.saad.authservice.exception.ErreurMetierException;
import com.saad.authservice.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;
import java.util.UUID;

@Service
@Slf4j
public class UserAdminService {

    public static final int TAILLE_MAX = 100;
    public static final int TAILLE_DEFAUT = 20;

    private final UserRepository users;

    public UserAdminService(UserRepository users) {
        this.users = users;
    }

    /** Liste paginée avec recherche nom/email insensible à la casse et filtre rôle optionnel. */
    @Transactional(readOnly = true)
    public Page<UserDto> lister(String recherche, String role, int page, int size) {
        if (page < 0) {
            throw new ErreurMetierException(HttpStatus.BAD_REQUEST, "PARAMETRE_INVALIDE",
                    "Le numéro de page doit être supérieur ou égal à 0.");
        }
        if (size < 1 || size > TAILLE_MAX) {
            throw new ErreurMetierException(HttpStatus.BAD_REQUEST, "PARAMETRE_INVALIDE",
                    "La taille de page doit être comprise entre 1 et " + TAILLE_MAX + ".");
        }
        Role filtreRole = parserRole(role);
        String texte = recherche == null ? null : recherche.trim();
        Pageable pageable = PageRequest.of(page, size,
                Sort.by(Sort.Order.asc("name"), Sort.Order.asc("id")));
        return users.findAll(UserSpecifications.rechercher(texte, filtreRole), pageable)
                .map(UserMapper::versDto);
    }

    @Transactional(readOnly = true)
    public UserDto detail(UUID id) {
        return UserMapper.versDto(charger(id));
    }

    @Transactional
    public UserDto changerRole(UUID id, Role role, UUID acteurId) {
        if (role == null) {
            throw new ErreurMetierException(HttpStatus.BAD_REQUEST, "PARAMETRE_INVALIDE",
                    "Le rôle est obligatoire.");
        }
        User cible = charger(id);
        if (id.equals(acteurId) && role != Role.ADMIN) {
            throw new ErreurMetierException(HttpStatus.BAD_REQUEST, "AUTO_MODIFICATION_INTERDITE",
                    "Vous ne pouvez pas retirer votre propre rôle administrateur.");
        }
        if (cible.getRole() == Role.ADMIN && role != Role.ADMIN && cible.isActif()
                && users.countByRoleAndActifTrue(Role.ADMIN) <= 1) {
            throw new ErreurMetierException(HttpStatus.BAD_REQUEST, "DERNIER_ADMIN_ACTIF",
                    "Impossible de rétrograder le dernier administrateur actif.");
        }
        cible.setRole(role);
        User enregistre = users.save(cible);
        log.info("Changement de rôle : acteur={}, cible={}, rôle={}", acteurId, id, role);
        return UserMapper.versDto(enregistre);
    }

    @Transactional
    public UserDto changerStatut(UUID id, boolean actif, UUID acteurId) {
        User cible = charger(id);
        if (id.equals(acteurId)) {
            throw new ErreurMetierException(HttpStatus.BAD_REQUEST, "AUTO_MODIFICATION_INTERDITE",
                    "Vous ne pouvez pas modifier votre propre statut.");
        }
        if (!actif && cible.isActif() && cible.getRole() == Role.ADMIN
                && users.countByRoleAndActifTrue(Role.ADMIN) <= 1) {
            throw new ErreurMetierException(HttpStatus.BAD_REQUEST, "DERNIER_ADMIN_ACTIF",
                    "Impossible de désactiver le dernier administrateur actif.");
        }
        cible.setActif(actif);
        User enregistre = users.save(cible);
        log.info("Changement de statut : acteur={}, cible={}, actif={}", acteurId, id, actif);
        return UserMapper.versDto(enregistre);
    }

    /** Refuse l'usage d'un compte désactivé (connexion, refresh, Google). */
    public void verifierActif(User utilisateur) {
        if (utilisateur != null && !utilisateur.isActif()) {
            throw new ErreurMetierException(HttpStatus.FORBIDDEN, "COMPTE_DESACTIVE",
                    "Ce compte est désactivé. Contactez un administrateur.");
        }
    }

    private User charger(UUID id) {
        return users.findById(id).orElseThrow(() -> new ErreurMetierException(
                HttpStatus.NOT_FOUND, "RESSOURCE_INTROUVABLE", "Utilisateur introuvable."));
    }

    private static Role parserRole(String role) {
        if (role == null || role.isBlank()) {
            return null;
        }
        try {
            return Role.valueOf(role.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException exception) {
            throw new ErreurMetierException(HttpStatus.BAD_REQUEST, "PARAMETRE_INVALIDE",
                    "Rôle inconnu : " + role + ". Valeurs attendues : STUDENT ou ADMIN.");
        }
    }
}
