package com.saad.authservice.service;

import com.saad.authservice.dto.UserDto;
import com.saad.authservice.entities.Provider;
import com.saad.authservice.entities.Role;
import com.saad.authservice.entities.User;
import com.saad.authservice.exception.ErreurMetierException;
import com.saad.authservice.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserAdminServiceTest {

    private static final UUID ACTEUR = UUID.fromString("11111111-1111-1111-1111-111111111111");
    private static final UUID CIBLE = UUID.fromString("22222222-2222-2222-2222-222222222222");
    private static final Instant CREATION = Instant.parse("2026-01-02T10:15:30Z");

    @Mock
    private UserRepository users;

    private UserAdminService service() {
        return new UserAdminService(users);
    }

    private static User utilisateur(UUID id, String nom, Role role, boolean actif) {
        User u = new User();
        u.setId(id);
        u.setEmail(nom.toLowerCase().replace(' ', '.') + "@example.com");
        u.setName(nom);
        u.setRole(role);
        u.setActif(actif);
        u.setProvider(Provider.LOCAL);
        u.setCreatedAt(CREATION);
        return u;
    }

    private static ErreurMetierException erreurAttendue(Executable executable, HttpStatus status, String code) {
        ErreurMetierException exception = assertThrows(ErreurMetierException.class, executable::executer);
        assertThat(exception.getStatus()).isEqualTo(status);
        assertThat(exception.getCode()).isEqualTo(code);
        return exception;
    }

    @FunctionalInterface
    private interface Executable {
        void executer();
    }

    @Test
    void lister_sansFiltre_trieParNomPuisIdEtMappeLeDto() {
        User alice = utilisateur(UUID.randomUUID(), "Alice", Role.STUDENT, true);
        User bob = utilisateur(UUID.randomUUID(), "Bob", Role.ADMIN, false);
        Page<User> page = new PageImpl<>(List.of(alice, bob), PageRequest.of(1, 20), 42);
        when(users.findAll(any(Specification.class), any(Pageable.class))).thenReturn(page);

        Page<UserDto> resultat = service().lister("   ", null, 1, 20);

        assertThat(resultat.getTotalElements()).isEqualTo(42);
        assertThat(resultat.getContent()).hasSize(2);
        UserDto premier = resultat.getContent().get(0);
        assertThat(premier.id()).isEqualTo(alice.getId().toString());
        assertThat(premier.email()).isEqualTo(alice.getEmail());
        assertThat(premier.name()).isEqualTo("Alice");
        assertThat(premier.role()).isEqualTo("STUDENT");
        assertThat(premier.actif()).isTrue();
        assertThat(premier.provider()).isEqualTo("LOCAL");
        assertThat(premier.createdAt()).isEqualTo(CREATION);
        assertThat(resultat.getContent().get(1).actif()).isFalse();

        ArgumentCaptor<Pageable> captor = ArgumentCaptor.forClass(Pageable.class);
        verify(users).findAll(any(Specification.class), captor.capture());
        Pageable pageable = captor.getValue();
        assertThat(pageable.getPageNumber()).isEqualTo(1);
        assertThat(pageable.getPageSize()).isEqualTo(20);
        assertThat(pageable.getSort()).isEqualTo(Sort.by(Sort.Order.asc("name"), Sort.Order.asc("id")));
    }

    @Test
    void lister_avecRechercheEtRole_accepteLeRoleSansCasse() {
        when(users.findAll(any(Specification.class), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(), PageRequest.of(0, 10), 0));

        Page<UserDto> resultat = service().lister("  Alice ", "admin", 0, 10);

        assertThat(resultat.getContent()).isEmpty();
        verify(users).findAll(any(Specification.class), any(Pageable.class));
    }

    @Test
    void lister_roleInconnu_renvoie400_PARAMETRE_INVALIDE() {
        erreurAttendue(() -> service().lister(null, "BIDON", 0, 20),
                HttpStatus.BAD_REQUEST, "PARAMETRE_INVALIDE");
        verifyNoInteractions(users);
    }

    @Test
    void lister_paginationInvalide_renvoie400_PARAMETRE_INVALIDE() {
        erreurAttendue(() -> service().lister(null, null, -1, 20),
                HttpStatus.BAD_REQUEST, "PARAMETRE_INVALIDE");
        erreurAttendue(() -> service().lister(null, null, 0, 0),
                HttpStatus.BAD_REQUEST, "PARAMETRE_INVALIDE");
        erreurAttendue(() -> service().lister(null, null, 0, 101),
                HttpStatus.BAD_REQUEST, "PARAMETRE_INVALIDE");
        verifyNoInteractions(users);
    }

    @Test
    void detail_utilisateurExistant_renvoieLeDto() {
        User alice = utilisateur(CIBLE, "Alice", Role.STUDENT, true);
        when(users.findById(CIBLE)).thenReturn(Optional.of(alice));

        UserDto dto = service().detail(CIBLE);

        assertThat(dto.id()).isEqualTo(CIBLE.toString());
        assertThat(dto.name()).isEqualTo("Alice");
        assertThat(dto.provider()).isEqualTo("LOCAL");
    }

    @Test
    void detail_utilisateurInconnu_renvoie404_RESSOURCE_INTROUVABLE() {
        when(users.findById(CIBLE)).thenReturn(Optional.empty());

        erreurAttendue(() -> service().detail(CIBLE), HttpStatus.NOT_FOUND, "RESSOURCE_INTROUVABLE");
    }

    @Test
    void changerRole_promotionEtudiantEnAdmin_autorisee() {
        User cible = utilisateur(CIBLE, "Bob", Role.STUDENT, true);
        when(users.findById(CIBLE)).thenReturn(Optional.of(cible));
        when(users.save(cible)).thenReturn(cible);

        UserDto dto = service().changerRole(CIBLE, Role.ADMIN, ACTEUR);

        assertThat(dto.role()).isEqualTo("ADMIN");
        assertThat(cible.getRole()).isEqualTo(Role.ADMIN);
        verify(users).save(cible);
        verify(users, never()).countByRoleAndActifTrue(any());
    }

    @Test
    void changerRole_retraitDeSonPropreRoleAdmin_interdit() {
        User acteur = utilisateur(ACTEUR, "Admin", Role.ADMIN, true);
        when(users.findById(ACTEUR)).thenReturn(Optional.of(acteur));

        erreurAttendue(() -> service().changerRole(ACTEUR, Role.STUDENT, ACTEUR),
                HttpStatus.BAD_REQUEST, "AUTO_MODIFICATION_INTERDITE");
        verify(users, never()).save(any());
        verify(users, never()).countByRoleAndActifTrue(any());
    }

    @Test
    void changerRole_adminSurLuiMemeAvecLeMemeRole_resteAutorise() {
        User acteur = utilisateur(ACTEUR, "Admin", Role.ADMIN, true);
        when(users.findById(ACTEUR)).thenReturn(Optional.of(acteur));
        when(users.save(acteur)).thenReturn(acteur);

        UserDto dto = service().changerRole(ACTEUR, Role.ADMIN, ACTEUR);

        assertThat(dto.role()).isEqualTo("ADMIN");
        verify(users).save(acteur);
    }

    @Test
    void changerRole_dernierAdminActif_protege() {
        User cible = utilisateur(CIBLE, "Dernier", Role.ADMIN, true);
        when(users.findById(CIBLE)).thenReturn(Optional.of(cible));
        when(users.countByRoleAndActifTrue(Role.ADMIN)).thenReturn(1L);

        erreurAttendue(() -> service().changerRole(CIBLE, Role.STUDENT, ACTEUR),
                HttpStatus.BAD_REQUEST, "DERNIER_ADMIN_ACTIF");
        verify(users, never()).save(any());
        assertThat(cible.getRole()).isEqualTo(Role.ADMIN);
    }

    @Test
    void changerRole_autreAdminRetrogradeQuandUnAutreAdminActifExiste() {
        User cible = utilisateur(CIBLE, "Admin2", Role.ADMIN, true);
        when(users.findById(CIBLE)).thenReturn(Optional.of(cible));
        when(users.countByRoleAndActifTrue(Role.ADMIN)).thenReturn(2L);
        when(users.save(cible)).thenReturn(cible);

        UserDto dto = service().changerRole(CIBLE, Role.STUDENT, ACTEUR);

        assertThat(dto.role()).isEqualTo("STUDENT");
        verify(users).save(cible);
    }

    @Test
    void changerRole_adminInactifRetrograde_sansBloquerSurLeDernierAdmin() {
        User cible = utilisateur(CIBLE, "Ancien", Role.ADMIN, false);
        when(users.findById(CIBLE)).thenReturn(Optional.of(cible));
        when(users.save(cible)).thenReturn(cible);

        UserDto dto = service().changerRole(CIBLE, Role.STUDENT, ACTEUR);

        assertThat(dto.role()).isEqualTo("STUDENT");
        verify(users, never()).countByRoleAndActifTrue(any());
    }

    @Test
    void changerRole_utilisateurInconnu_renvoie404() {
        when(users.findById(CIBLE)).thenReturn(Optional.empty());

        erreurAttendue(() -> service().changerRole(CIBLE, Role.ADMIN, ACTEUR),
                HttpStatus.NOT_FOUND, "RESSOURCE_INTROUVABLE");
    }

    @Test
    void changerRole_roleNull_renvoie400() {
        erreurAttendue(() -> service().changerRole(CIBLE, null, ACTEUR),
                HttpStatus.BAD_REQUEST, "PARAMETRE_INVALIDE");
        verifyNoInteractions(users);
    }

    @Test
    void changerStatut_autoDesactivation_interdite() {
        User acteur = utilisateur(ACTEUR, "Admin", Role.ADMIN, true);
        when(users.findById(ACTEUR)).thenReturn(Optional.of(acteur));

        erreurAttendue(() -> service().changerStatut(ACTEUR, false, ACTEUR),
                HttpStatus.BAD_REQUEST, "AUTO_MODIFICATION_INTERDITE");
        verify(users, never()).save(any());
        verify(users, never()).countByRoleAndActifTrue(any());
    }

    @Test
    void changerStatut_desactivationDernierAdminActif_protegee() {
        User cible = utilisateur(CIBLE, "Dernier", Role.ADMIN, true);
        when(users.findById(CIBLE)).thenReturn(Optional.of(cible));
        when(users.countByRoleAndActifTrue(Role.ADMIN)).thenReturn(1L);

        erreurAttendue(() -> service().changerStatut(CIBLE, false, ACTEUR),
                HttpStatus.BAD_REQUEST, "DERNIER_ADMIN_ACTIF");
        verify(users, never()).save(any());
        assertThat(cible.isActif()).isTrue();
    }

    @Test
    void changerStatut_desactivationDUnEtudiant_puisReactivation() {
        User etudiant = utilisateur(CIBLE, "Alice", Role.STUDENT, true);
        when(users.findById(CIBLE)).thenReturn(Optional.of(etudiant));
        when(users.save(etudiant)).thenReturn(etudiant);

        UserDto desactive = service().changerStatut(CIBLE, false, ACTEUR);
        assertThat(desactive.actif()).isFalse();
        assertThat(etudiant.isActif()).isFalse();

        etudiant.setActif(false);
        UserDto reactive = service().changerStatut(CIBLE, true, ACTEUR);
        assertThat(reactive.actif()).isTrue();
        assertThat(etudiant.isActif()).isTrue();
    }

    @Test
    void changerStatut_desactivationAdminQuandUnAutreAdminActifExiste_autorisee() {
        User cible = utilisateur(CIBLE, "Admin2", Role.ADMIN, true);
        when(users.findById(CIBLE)).thenReturn(Optional.of(cible));
        when(users.countByRoleAndActifTrue(Role.ADMIN)).thenReturn(2L);
        when(users.save(cible)).thenReturn(cible);

        UserDto dto = service().changerStatut(CIBLE, false, ACTEUR);

        assertThat(dto.actif()).isFalse();
        verify(users).save(cible);
    }

    @Test
    void changerStatut_utilisateurInconnu_renvoie404() {
        when(users.findById(CIBLE)).thenReturn(Optional.empty());

        erreurAttendue(() -> service().changerStatut(CIBLE, false, ACTEUR),
                HttpStatus.NOT_FOUND, "RESSOURCE_INTROUVABLE");
    }

    @Test
    void verifierActif_compteDesactive_renvoie403_COMPTE_DESACTIVE() {
        User inactif = utilisateur(CIBLE, "Alice", Role.STUDENT, false);

        erreurAttendue(() -> service().verifierActif(inactif), HttpStatus.FORBIDDEN, "COMPTE_DESACTIVE");
    }

    @Test
    void verifierActif_compteActif_neLeveRien() {
        User actif = utilisateur(CIBLE, "Alice", Role.STUDENT, true);

        service().verifierActif(actif);

        verifyNoInteractions(users);
    }
}
