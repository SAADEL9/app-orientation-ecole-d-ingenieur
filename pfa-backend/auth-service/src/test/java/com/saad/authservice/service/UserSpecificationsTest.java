package com.saad.authservice.service;

import com.saad.authservice.entities.Role;
import com.saad.authservice.entities.User;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import org.junit.jupiter.api.Test;
import org.springframework.data.jpa.domain.Specification;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class UserSpecificationsTest {

    @Test
    void sansFiltreNiRecherche_retourneUneConjonctionVide() {
        CriteriaBuilder cb = mock(CriteriaBuilder.class);
        Root<User> root = mock(Root.class);
        CriteriaQuery<?> query = mock(CriteriaQuery.class);
        Predicate conjonction = mock(Predicate.class);
        when(cb.conjunction()).thenReturn(conjonction);

        Predicate resultat = UserSpecifications.rechercher(null, null).toPredicate(root, query, cb);

        assertThat(resultat).isSameAs(conjonction);
        verifyNoInteractions(root);
        verify(cb, never()).equal(any(), any());
        verify(cb, never()).like(any(), anyString());
    }

    @Test
    void rechercheVide_estIgnoree() {
        CriteriaBuilder cb = mock(CriteriaBuilder.class);
        Root<User> root = mock(Root.class);
        CriteriaQuery<?> query = mock(CriteriaQuery.class);
        Predicate conjonction = mock(Predicate.class);
        when(cb.conjunction()).thenReturn(conjonction);

        Predicate resultat = UserSpecifications.rechercher("   ", null).toPredicate(root, query, cb);

        assertThat(resultat).isSameAs(conjonction);
        verifyNoInteractions(root);
    }

    @Test
    @SuppressWarnings({"unchecked", "rawtypes"})
    void rechercheEtRole_construitUnLikeInsensibleSurNomEtEmailEtUneEgaliteDeRole() {
        CriteriaBuilder cb = mock(CriteriaBuilder.class);
        Root<User> root = mock(Root.class);
        CriteriaQuery<?> query = mock(CriteriaQuery.class);
        Path rolePath = mock(Path.class);
        Path namePath = mock(Path.class);
        Path emailPath = mock(Path.class);
        when(root.get("role")).thenReturn(rolePath);
        when(root.get("name")).thenReturn(namePath);
        when(root.get("email")).thenReturn(emailPath);

        var lowerName = mock(jakarta.persistence.criteria.Expression.class);
        var lowerEmail = mock(jakarta.persistence.criteria.Expression.class);
        when(cb.lower(namePath)).thenReturn(lowerName);
        when(cb.lower(emailPath)).thenReturn(lowerEmail);

        Predicate equalRole = mock(Predicate.class);
        Predicate likeName = mock(Predicate.class);
        Predicate likeEmail = mock(Predicate.class);
        Predicate or = mock(Predicate.class);
        Predicate and = mock(Predicate.class);
        when(cb.equal(rolePath, Role.ADMIN)).thenReturn(equalRole);
        when(cb.like(lowerName, "%alice%")).thenReturn(likeName);
        when(cb.like(lowerEmail, "%alice%")).thenReturn(likeEmail);
        when(cb.or(likeName, likeEmail)).thenReturn(or);
        when(cb.and(new Predicate[]{equalRole, or})).thenReturn(and);

        Specification<User> specification = UserSpecifications.rechercher("  Alice ", Role.ADMIN);
        Predicate resultat = specification.toPredicate(root, query, cb);

        assertThat(resultat).isSameAs(and);
        verify(cb).equal(rolePath, Role.ADMIN);
        verify(cb).like(lowerName, "%alice%");
        verify(cb).like(lowerEmail, "%alice%");
        verify(cb).or(likeName, likeEmail);
        verify(cb).and(new Predicate[]{equalRole, or});
    }
}
