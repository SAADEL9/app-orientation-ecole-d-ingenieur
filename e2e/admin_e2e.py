#!/usr/bin/env python3
"""Test E2E admin (US30, US33, US34) via la gateway.

Le test exerce le parcours reel : gateway -> services -> PostgreSQL, sans mock.
Il cree un compte admin (promu en base pour ce test), un compte etudiant et un
jeu de donnees catalogue, puis nettoie tout ce qu'il a cree.

Usage :
    python3 e2e/admin_e2e.py
    E2E_ADMIN_EMAIL=admin@example.com E2E_ADMIN_PASSWORD=... python3 e2e/admin_e2e.py
"""
from __future__ import annotations

import argparse
import json
import os
import shutil
import subprocess
import sys
import time
import urllib.error
import urllib.parse
import urllib.request
import uuid
from datetime import datetime
from typing import Any

DEFAULT_BASE_URL = "http://localhost:8080"
DEFAULT_POSTGRES_CONTAINER = "app-orientation-ecole-d-ingenieur-postgres-1"
DEFAULT_WSL_DISTRO = "Ubuntu"
PASSWORD_ADMIN = "E2eAdminPass123!"
PASSWORD_ELEVE = "E2eElevePass123!"

ROUTES_ADMIN = [
    ("GET", "/api/auth/users"),
    ("GET", "/api/auth/users/{eleve_id}"),
    ("PATCH", "/api/auth/users/{eleve_id}/role"),
    ("PATCH", "/api/auth/users/{eleve_id}/statut"),
    ("GET", "/api/auth/statistiques"),
    ("POST", "/api/catalog/admin/ecoles"),
    ("PUT", "/api/catalog/admin/ecoles/1"),
    ("DELETE", "/api/catalog/admin/ecoles/1"),
    ("POST", "/api/catalog/admin/filieres"),
    ("PUT", "/api/catalog/admin/filieres/1"),
    ("DELETE", "/api/catalog/admin/filieres/1"),
    ("POST", "/api/catalog/admin/filieres/1/formations"),
    ("PUT", "/api/catalog/admin/formations/1"),
    ("DELETE", "/api/catalog/admin/formations/1"),
    ("PUT", "/api/catalog/admin/formations/1/critere-admission"),
    ("DELETE", "/api/catalog/admin/formations/1/critere-admission"),
    ("GET", "/api/catalog/admin/statistiques"),
    ("GET", "/api/recommendation/admin/statistiques"),
]

ROUTES_ETUDIANT = [
    ("GET", "/api/profile"),
    ("GET", "/api/profile/releves"),
    ("GET", "/api/recommendation/questionnaire/derniere"),
    ("GET", "/api/recommendation/ponderation"),
    ("GET", "/api/recommendation/recommandations"),
    ("POST", "/api/recommendation/recommandations/apercu"),
]

CHAMPS_STATS_AUTH = [
    "totalUtilisateurs", "etudiants", "admins", "comptesActifs",
    "comptesDesactives", "nouveaux7Jours", "nouveaux30Jours",
]
CHAMPS_STATS_CATALOGUE = [
    "totalEcoles", "ecolesPubliques", "ecolesPrivees", "totalFilieres",
    "totalFormations", "formationsAvecCritere", "repartitionVilles",
    "repartitionDomaines",
]
CHAMPS_STATS_RECO = [
    "totalSoumissions", "utilisateursAyantSoumis", "soumissions7Jours",
    "soumissions30Jours", "ponderationsPersonnalisees", "derniereSoumission",
]


def sql_litteral(valeur: str) -> str:
    return "'" + valeur.replace("'", "''") + "'"


def prefixes_docker() -> list[list[str]]:
    """Commandes candidates pour joindre Docker (natif ou via WSL sous Windows)."""
    prefixes: list[list[str]] = []
    if shutil.which("docker"):
        prefixes.append(["docker"])
    if os.name == "nt" and shutil.which("wsl"):
        distro = os.environ.get("E2E_WSL_DISTRO", DEFAULT_WSL_DISTRO)
        prefixes.append(["wsl", "-d", distro, "--", "docker"])
    return prefixes


def psql(sql: str, conteneur: str, base: str = "auth_db") -> tuple[bool, str]:
    """Execute une requete SQL via le conteneur PostgreSQL de dev."""
    commande_psql = [
        "exec", conteneur, "psql", "-v", "ON_ERROR_STOP=1", "-U", "postgres",
        "-d", base, "-c", sql,
    ]
    erreurs: list[str] = []
    prefixes = prefixes_docker()
    if not prefixes:
        return False, "ni 'docker' ni 'wsl' introuvable dans le PATH"
    for prefixe in prefixes:
        commande = prefixe + commande_psql
        try:
            resultat = subprocess.run(
                commande, capture_output=True, text=True, timeout=30, check=False,
            )
        except (OSError, subprocess.TimeoutExpired) as exc:
            erreurs.append(f"{' '.join(commande)}: {exc}")
            continue
        if resultat.returncode == 0:
            return True, ""
        erreurs.append((resultat.stderr or resultat.stdout).strip())
    return False, " | ".join(erreurs)


class ClientApi:
    def __init__(self, base_url: str, timeout: int = 20):
        self.base = base_url.rstrip("/")
        self.timeout = timeout

    def requete(
        self,
        methode: str,
        chemin: str,
        corps: Any = None,
        jeton: str | None = None,
        corps_brut: str | None = None,
    ) -> tuple[int, Any, str]:
        if corps_brut is not None:
            donnees = corps_brut.encode("utf-8")
        else:
            donnees = json.dumps(corps).encode("utf-8") if corps is not None else None
        requete = urllib.request.Request(self.base + chemin, data=donnees, method=methode)
        if donnees is not None:
            requete.add_header("Content-Type", "application/json")
        if jeton:
            requete.add_header("Authorization", f"Bearer {jeton}")
        try:
            with urllib.request.urlopen(requete, timeout=self.timeout) as reponse:
                brut = reponse.read().decode("utf-8")
                return reponse.status, self._parser(brut), brut
        except urllib.error.HTTPError as erreur:
            brut = erreur.read().decode("utf-8")
            return erreur.code, self._parser(brut), brut

    @staticmethod
    def _parser(brut: str) -> Any:
        if not brut:
            return None
        try:
            return json.loads(brut)
        except ValueError:
            return brut


def code_probleme(corps: Any) -> str | None:
    return corps.get("code") if isinstance(corps, dict) else None


def corps_route(chemin: str) -> Any:
    if chemin.endswith("/role"):
        return {"role": "ADMIN"}
    if chemin.endswith("/statut"):
        return {"actif": False}
    if chemin.endswith("/apercu"):
        return {
            "academique": 40, "domaine": 30, "contraintes": 20,
            "objectifs": 5, "alternance": 5,
        }
    return None


def est_date_iso(valeur: Any) -> bool:
    if valeur is None:
        return True
    if not isinstance(valeur, str):
        return False
    try:
        datetime.fromisoformat(valeur.replace("Z", "+00:00"))
        return True
    except ValueError:
        return False


class ScenarioAdmin:
    def __init__(self, api: ClientApi, args: argparse.Namespace):
        self.api = api
        self.args = args
        self.suffixe = uuid.uuid4().hex[:10]
        self.admin_email = args.admin_email or f"e2e.admin.{self.suffixe}@example.com"
        self.admin_password = args.admin_password or PASSWORD_ADMIN
        self.admin_preexistant = bool(args.admin_email and args.admin_password)
        self.eleve_email = f"e2e.eleve.{self.suffixe}@example.com"
        self.eleve_password = PASSWORD_ELEVE
        self.admins_crees: list[str] = []
        self.emails_crees: list[str] = []
        self.token_admin = ""
        self.admin_id = ""
        self.token_eleve = ""
        self.eleve_id = ""
        self.ecole_id: int | None = None
        self.filiere_id: int | None = None
        self.formation_id: int | None = None
        self.nombre_pass: int = 0
        self.echecs: list[str] = []
        self.avertissements: list[str] = []

    # --- Restitution ---------------------------------------------------------

    def check(self, label: str, condition: bool, detail: str = "") -> bool:
        if condition:
            self.nombre_pass += 1
            print(f"PASS {label}")
        else:
            self.echecs.append(label)
            print(f"FAIL {label}" + (f" | {detail}" if detail else ""))
        return bool(condition)

    def warn(self, message: str) -> None:
        self.avertissements.append(message)
        print(f"WARN {message}")

    # --- Preparation ---------------------------------------------------------

    def attendre_stack(self) -> bool:
        echeance = time.monotonic() + self.args.wait_seconds
        dernier_etat = ""
        while time.monotonic() < echeance:
            try:
                statuts = {
                    "catalog": self.api.requete("GET", "/api/catalog/ecoles")[0],
                    "auth": self.api.requete("GET", "/api/auth/config")[0],
                    "profile": self.api.requete("GET", "/api/profile")[0],
                    "recommendation": self.api.requete(
                        "GET", "/api/recommendation/admin/statistiques")[0],
                }
            except (OSError, urllib.error.URLError) as exc:
                dernier_etat = str(exc)
            else:
                if statuts["catalog"] == 200 and statuts["auth"] == 200 \
                        and statuts["profile"] == 401 and statuts["recommendation"] == 401:
                    return True
                dernier_etat = str(statuts)
            time.sleep(2)
        self.check(
            f"stack prete sur {self.api.base} (catalog, auth, profile, recommendation)",
            False,
            f"dernier etat : {dernier_etat}",
        )
        return False

    def promouvoir_admin(self) -> bool:
        liste = ", ".join(sql_litteral(email) for email in self.admins_crees)
        sql = (
            f"UPDATE users SET role='ADMIN', actif=true "
            f"WHERE email IN ({liste});"
        )
        return psql(sql, self.args.postgres_container)

    def creer_comptes(self) -> None:
        if not self.admin_preexistant:
            s, corps, brut = self.api.requete("POST", "/api/auth/register", {
                "email": self.admin_email,
                "password": self.admin_password,
                "name": "Admin E2E",
            })
            if self.check("register admin -> 200/201", s in (200, 201), f"{s} {brut[:300]}"):
                self.admins_crees.append(self.admin_email)
                self.emails_crees.append(self.admin_email)

            if self.admins_crees:
                ok, erreur = self.promouvoir_admin()
                self.check(
                    "promotion admin en base (profil de test)",
                    ok,
                    erreur[:400] or "verifiez le conteneur PostgreSQL / Docker",
                )
                if not ok:
                    return

        s, corps, brut = self.api.requete("POST", "/api/auth/register", {
            "email": self.eleve_email,
            "password": self.eleve_password,
            "name": "Eleve E2E",
        })
        if self.check("register etudiant -> 200/201", s in (200, 201), f"{s} {brut[:300]}"):
            self.emails_crees.append(self.eleve_email)

        s, corps, brut = self.api.requete("POST", "/api/auth/login", {
            "email": self.admin_email, "password": self.admin_password,
        })
        if self.check(
            "login admin -> 200 + role ADMIN",
            s == 200 and isinstance(corps, dict) and corps.get("accessToken")
            and corps.get("user", {}).get("role") == "ADMIN",
            f"{s} {brut[:300]}",
        ):
            self.token_admin = corps["accessToken"]
            self.admin_id = corps["user"]["id"]

        s, corps, brut = self.api.requete("POST", "/api/auth/login", {
            "email": self.eleve_email, "password": self.eleve_password,
        })
        if self.check(
            "login etudiant -> 200 + role STUDENT",
            s == 200 and isinstance(corps, dict) and corps.get("accessToken")
            and corps.get("user", {}).get("role") == "STUDENT",
            f"{s} {brut[:300]}",
        ):
            self.token_eleve = corps["accessToken"]
            self.eleve_id = corps["user"]["id"]

    # --- Scenarios -----------------------------------------------------------

    def verifier_acces(self) -> None:
        valeurs = {"eleve_id": self.eleve_id or "00000000-0000-0000-0000-000000000000"}

        for methode, modele in ROUTES_ADMIN:
            chemin = modele.format(**valeurs)
            corps = corps_route(chemin)
            s, _, _ = self.api.requete(methode, chemin, corps)
            self.check(f"sans jeton {methode} {chemin} -> 401", s == 401, f"recu {s}")
            s, _, _ = self.api.requete(methode, chemin, corps, jeton=self.token_eleve)
            self.check(f"STUDENT {methode} {chemin} -> 403", s == 403, f"recu {s}")

        for methode, chemin in ROUTES_ETUDIANT:
            corps = corps_route(chemin)
            s, _, _ = self.api.requete(methode, chemin, corps)
            self.check(f"sans jeton {methode} {chemin} -> 401", s == 401, f"recu {s}")
            s, _, _ = self.api.requete(methode, chemin, corps, jeton=self.token_admin)
            self.check(f"ADMIN {methode} {chemin} -> 403", s == 403, f"recu {s}")

    def verifier_utilisateurs(self) -> None:
        chemin = (
            "/api/auth/users?recherche="
            + urllib.parse.quote(self.eleve_email)
            + "&role=STUDENT&page=0&size=10"
        )
        s, corps, brut = self.api.requete("GET", chemin, jeton=self.token_admin)
        contenu = corps.get("content", []) if isinstance(corps, dict) else []
        self.check(
            "GET /api/auth/users recherche + role + pagination -> 200",
            s == 200 and any(u.get("id") == self.eleve_id for u in contenu),
            f"{s} {brut[:300]}",
        )
        self.check("aucun passwordHash expose", "passwordHash" not in brut, brut[:200])

        s, corps, brut = self.api.requete(
            "GET", f"/api/auth/users/{self.eleve_id}", jeton=self.token_admin,
        )
        self.check(
            "GET /api/auth/users/{id} -> 200",
            s == 200 and isinstance(corps, dict) and corps.get("email") == self.eleve_email,
            f"{s} {brut[:300]}",
        )

    def verifier_catalogue(self) -> None:
        nom_ecole = f"EMSI E2E {self.suffixe}"
        nom_filiere = f"Genie Donnees E2E {self.suffixe}"

        s, ecole, brut = self.api.requete("POST", "/api/catalog/admin/ecoles", {
            "nom": nom_ecole, "statut": "PRIVE", "ville": "Casablanca",
            "typeConcours": "Dossier", "fraisScolaire": 45000,
        }, jeton=self.token_admin)
        if not self.check(
            "POST ecole -> 201",
            s == 201 and isinstance(ecole, dict) and ecole.get("id"),
            f"{s} {brut[:300]}",
        ):
            return
        self.ecole_id = ecole["id"]

        s, filiere, brut = self.api.requete("POST", "/api/catalog/admin/filieres", {
            "nom": nom_filiere, "ecoleId": self.ecole_id, "domaines": ["dev", "ia"],
        }, jeton=self.token_admin)
        if not self.check(
            "POST filiere -> 201",
            s == 201 and isinstance(filiere, dict) and filiere.get("id"),
            f"{s} {brut[:300]}",
        ):
            return
        self.filiere_id = filiere["id"]

        s, formation, brut = self.api.requete(
            "POST", f"/api/catalog/admin/filieres/{self.filiere_id}/formations", {
                "nom": f"Cycle ingenieur E2E {self.suffixe}",
                "niveau": "Cycle ingenieur", "duree": 5, "alternance": True,
            }, jeton=self.token_admin,
        )
        if not self.check(
            "POST formation -> 201",
            s == 201 and isinstance(formation, dict) and formation.get("id"),
            f"{s} {brut[:300]}",
        ):
            return
        self.formation_id = formation["id"]

        chemin_critere = (
            f"/api/catalog/admin/formations/{self.formation_id}/critere-admission"
        )
        s, critere, brut = self.api.requete("PUT", chemin_critere, {
            "moyenneMin": 13.5, "matieresCle": ["Mathematiques", "Physique"],
        }, jeton=self.token_admin)
        self.check(
            "PUT critere d'admission -> 200",
            s == 200 and isinstance(critere, dict),
            f"{s} {brut[:300]}",
        )
        s, critere, brut = self.api.requete("PUT", chemin_critere, {
            "moyenneMin": 14.0, "matieresCle": ["Mathematiques"],
        }, jeton=self.token_admin)
        self.check(
            "PUT critere d'admission (mise a jour) -> 200",
            s == 200 and isinstance(critere, dict) and critere.get("moyenneMin") == 14.0,
            f"{s} {brut[:300]}",
        )

        # Lecture publique : le catalogue ecrit par l'admin est visible sans jeton.
        s, ecole_publique, brut = self.api.requete(
            "GET", f"/api/catalog/ecoles/{self.ecole_id}",
        )
        self.check(
            "GET public detail ecole -> 200",
            s == 200 and isinstance(ecole_publique, dict)
            and ecole_publique.get("nom") == nom_ecole,
            f"{s} {brut[:300]}",
        )
        s, _, brut = self.api.requete("GET", "/api/catalog/filieres/reference")
        self.check(
            "GET /api/catalog/filieres/reference -> 200 contient la filiere",
            s == 200 and nom_filiere in brut,
            f"{s} {brut[:300]}",
        )
        chemin_recherche = (
            "/api/catalog/filieres?recherche=" + urllib.parse.quote(nom_filiere)
        )
        s, _, brut = self.api.requete("GET", chemin_recherche)
        self.check(
            "GET public filieres (recherche) -> 200 contient la filiere",
            s == 200 and nom_filiere in brut,
            f"{s} {brut[:300]}",
        )

        # Un etudiant sans questionnaire doit recevoir le contrat d'erreur attendu.
        s, corps, brut = self.api.requete(
            "GET", "/api/recommendation/recommandations?page=0&size=20",
            jeton=self.token_eleve,
        )
        self.check(
            "GET /api/recommendation/recommandations sans questionnaire -> 404 QUESTIONNAIRE_ABSENT",
            s == 404 and code_probleme(corps) == "QUESTIONNAIRE_ABSENT",
            f"{s} {brut[:300]}",
        )

        # Apres soumission du questionnaire, la nouvelle filiere doit apparaitre
        # dans les recommandations de l'etudiant (integration US30/US34).
        reponses = {
            "niveau": "bachelier", "typeBac": "sm_a", "moyenne": 14.2,
            "matieresFortes": ["maths", "physique"],
            "niveauMaths": 4, "niveauSciences": 4,
            "domainesPreferes": ["dev", "data"],
            "activites": ["programmer", "analyser"],
            "domainesEviter": ["genie_civil"],
            "typeEcole": "prive", "budget": "30_60k",
            "villes": ["Casablanca", "Rabat"],
            "metierVise": "developpeur", "apresDiplome": "emploi",
            "international": 3, "theoriePratique": 2, "importanceStages": 5,
            "alternance": "oui",
        }
        s, corps, brut = self.api.requete(
            "POST", "/api/recommendation/questionnaire", {"answers": reponses},
            jeton=self.token_eleve,
        )
        self.check(
            "POST /api/recommendation/questionnaire -> 200/201",
            s in (200, 201), f"{s} {brut[:300]}",
        )
        s, corps, brut = self.api.requete(
            "GET", "/api/recommendation/recommandations?page=0&size=50",
            jeton=self.token_eleve,
        )
        ids_filieres = (
            [item.get("filiereId") for item in corps.get("items", [])]
            if isinstance(corps, dict) else []
        )
        self.check(
            "GET recommandations apres questionnaire contient la nouvelle filiere",
            s == 200 and self.filiere_id in ids_filieres,
            f"{s} {brut[:300]}",
        )

    def verifier_entrees_invalides(self) -> None:
        """Aucune entree invalide ne doit produire 500 (durcissement etape 12)."""
        s, corps, brut = self.api.requete(
            "GET", "/api/auth/users/pas-un-uuid", jeton=self.token_admin,
        )
        self.check(
            "GET /api/auth/users/{id non UUID} -> 400 IDENTIFIANT_INVALIDE",
            s == 400 and code_probleme(corps) == "IDENTIFIANT_INVALIDE",
            f"{s} {brut[:200]}",
        )
        s, corps, brut = self.api.requete(
            "GET", "/api/auth/users?role=INCONNU", jeton=self.token_admin,
        )
        self.check(
            "GET /api/auth/users?role=INCONNU -> 400 PARAMETRE_INVALIDE",
            s == 400 and code_probleme(corps) == "PARAMETRE_INVALIDE",
            f"{s} {brut[:200]}",
        )
        s, corps, brut = self.api.requete(
            "GET", "/api/auth/users?page=-1", jeton=self.token_admin,
        )
        self.check(
            "GET /api/auth/users?page=-1 -> 400 PARAMETRE_INVALIDE",
            s == 400 and code_probleme(corps) == "PARAMETRE_INVALIDE",
            f"{s} {brut[:200]}",
        )
        s, corps, brut = self.api.requete(
            "PATCH", f"/api/auth/users/{self.eleve_id}/role", {},
            jeton=self.token_admin,
        )
        self.check(
            "PATCH role sans champ role -> 400 CORPS_INVALIDE",
            s == 400 and code_probleme(corps) == "CORPS_INVALIDE",
            f"{s} {brut[:200]}",
        )
        s, corps, brut = self.api.requete(
            "PATCH", f"/api/auth/users/{self.eleve_id}/role",
            jeton=self.token_admin, corps_brut="{",
        )
        self.check(
            "PATCH role JSON malforme -> 400 CORPS_INVALIDE",
            s == 400 and code_probleme(corps) == "CORPS_INVALIDE",
            f"{s} {brut[:200]}",
        )

        s, corps, brut = self.api.requete(
            "DELETE", "/api/catalog/admin/ecoles/pas-un-nombre", jeton=self.token_admin,
        )
        self.check(
            "DELETE ecole id non numerique -> 400 PARAMETRE_INVALIDE",
            s == 400 and code_probleme(corps) == "PARAMETRE_INVALIDE",
            f"{s} {brut[:200]}",
        )
        s, corps, brut = self.api.requete(
            "DELETE", "/api/catalog/admin/formations/pas-un-nombre", jeton=self.token_admin,
        )
        self.check(
            "DELETE formation id non numerique -> 400 PARAMETRE_INVALIDE",
            s == 400 and code_probleme(corps) == "PARAMETRE_INVALIDE",
            f"{s} {brut[:200]}",
        )
        s, corps, brut = self.api.requete(
            "POST", "/api/catalog/admin/ecoles", jeton=self.token_admin, corps_brut="{",
        )
        self.check(
            "POST ecole JSON malforme -> 400 CORPS_INVALIDE",
            s == 400 and code_probleme(corps) == "CORPS_INVALIDE",
            f"{s} {brut[:200]}",
        )
        s, corps, brut = self.api.requete(
            "POST", "/api/catalog/admin/ecoles", {}, jeton=self.token_admin,
        )
        self.check(
            "POST ecole corps vide -> 400 (jamais 500)",
            s == 400, f"{s} {brut[:200]}",
        )
        if self.ecole_id:
            s, corps, brut = self.api.requete(
                "POST", "/api/catalog/admin/filieres", {
                    "nom": "Filiere invalide", "ecoleId": self.ecole_id,
                    "domaines": [],
                }, jeton=self.token_admin,
            )
            self.check(
                "POST filiere sans domaine -> 400 CORPS_INVALIDE",
                s == 400 and code_probleme(corps) == "CORPS_INVALIDE",
                f"{s} {brut[:200]}",
            )
            s, corps, brut = self.api.requete(
                "POST", "/api/catalog/admin/filieres", {
                    "nom": "Filiere invalide", "ecoleId": self.ecole_id,
                    "domaines": None,
                }, jeton=self.token_admin,
            )
            self.check(
                "POST filiere domaines nuls -> 400 CORPS_INVALIDE",
                s == 400 and code_probleme(corps) == "CORPS_INVALIDE",
                f"{s} {brut[:200]}",
            )
        if self.formation_id:
            s, corps, brut = self.api.requete(
                "PUT", f"/api/catalog/admin/formations/{self.formation_id}/critere-admission", {
                    "moyenneMin": 25, "matieresCle": ["Mathematiques"],
                }, jeton=self.token_admin,
            )
            self.check(
                "PUT critere moyenne hors bornes -> 400 (jamais 500)",
                s == 400, f"{s} {brut[:200]}",
            )

    def verifier_suppressions_protegees(self) -> None:
        if not (self.ecole_id and self.filiere_id and self.formation_id):
            return

        s, corps, brut = self.api.requete(
            "DELETE", f"/api/catalog/admin/ecoles/{self.ecole_id}", jeton=self.token_admin,
        )
        self.check(
            "DELETE ecole avec filiere -> 409 ECOLE_NON_VIDE",
            s == 409 and code_probleme(corps) == "ECOLE_NON_VIDE",
            f"{s} {brut[:300]}",
        )
        s, corps, brut = self.api.requete(
            "DELETE", f"/api/catalog/admin/filieres/{self.filiere_id}", jeton=self.token_admin,
        )
        self.check(
            "DELETE filiere avec formation -> 409 FILIERE_NON_VIDE",
            s == 409 and code_probleme(corps) == "FILIERE_NON_VIDE",
            f"{s} {brut[:300]}",
        )

        s, _, brut = self.api.requete(
            "DELETE", f"/api/catalog/admin/formations/{self.formation_id}",
            jeton=self.token_admin,
        )
        self.check("DELETE formation -> 204", s == 204, f"{s} {brut[:300]}")
        if s == 204:
            self.formation_id = None

        s, _, brut = self.api.requete(
            "DELETE", f"/api/catalog/admin/filieres/{self.filiere_id}", jeton=self.token_admin,
        )
        self.check("DELETE filiere -> 204", s == 204, f"{s} {brut[:300]}")
        if s == 204:
            self.filiere_id = None

        s, _, brut = self.api.requete(
            "DELETE", f"/api/catalog/admin/ecoles/{self.ecole_id}", jeton=self.token_admin,
        )
        self.check("DELETE ecole -> 204", s == 204, f"{s} {brut[:300]}")
        if s == 204:
            ecole_supprimee = self.ecole_id
            self.ecole_id = None
            s, _, brut = self.api.requete("GET", f"/api/catalog/ecoles/{ecole_supprimee}")
            self.check("ecole supprimee -> 404", s == 404, f"{s} {brut[:300]}")

    def verifier_cycle_utilisateur(self) -> None:
        s, corps, brut = self.api.requete(
            "PATCH", f"/api/auth/users/{self.admin_id}/role", {"role": "STUDENT"},
            jeton=self.token_admin,
        )
        self.check(
            "auto-retrogradation admin -> 400 AUTO_MODIFICATION_INTERDITE",
            s == 400 and code_probleme(corps) == "AUTO_MODIFICATION_INTERDITE",
            f"{s} {brut[:300]}",
        )
        s, corps, brut = self.api.requete(
            "PATCH", f"/api/auth/users/{self.admin_id}/statut", {"actif": False},
            jeton=self.token_admin,
        )
        self.check(
            "auto-desactivation admin -> 400 AUTO_MODIFICATION_INTERDITE",
            s == 400 and code_probleme(corps) == "AUTO_MODIFICATION_INTERDITE",
            f"{s} {brut[:300]}",
        )

        s, corps, brut = self.api.requete(
            "PATCH", f"/api/auth/users/{self.eleve_id}/role", {"role": "ADMIN"},
            jeton=self.token_admin,
        )
        self.check(
            "PATCH role etudiant -> ADMIN 200",
            s == 200 and isinstance(corps, dict) and corps.get("role") == "ADMIN",
            f"{s} {brut[:300]}",
        )
        s, corps, brut = self.api.requete(
            "PATCH", f"/api/auth/users/{self.eleve_id}/role", {"role": "STUDENT"},
            jeton=self.token_admin,
        )
        self.check(
            "PATCH role etudiant -> STUDENT 200",
            s == 200 and isinstance(corps, dict) and corps.get("role") == "STUDENT",
            f"{s} {brut[:300]}",
        )

        s, corps, brut = self.api.requete(
            "PATCH", f"/api/auth/users/{self.eleve_id}/statut", {"actif": False},
            jeton=self.token_admin,
        )
        self.check(
            "PATCH statut etudiant -> desactive 200",
            s == 200 and isinstance(corps, dict) and corps.get("actif") is False,
            f"{s} {brut[:300]}",
        )
        s, corps, brut = self.api.requete("POST", "/api/auth/login", {
            "email": self.eleve_email, "password": self.eleve_password,
        })
        self.check(
            "login compte desactive -> 403 COMPTE_DESACTIVE",
            s == 403 and code_probleme(corps) == "COMPTE_DESACTIVE",
            f"{s} {brut[:300]}",
        )
        s, corps, brut = self.api.requete(
            "PATCH", f"/api/auth/users/{self.eleve_id}/statut", {"actif": True},
            jeton=self.token_admin,
        )
        self.check(
            "PATCH statut etudiant -> reactive 200",
            s == 200 and isinstance(corps, dict) and corps.get("actif") is True,
            f"{s} {brut[:300]}",
        )
        s, corps, brut = self.api.requete("POST", "/api/auth/login", {
            "email": self.eleve_email, "password": self.eleve_password,
        })
        self.check(
            "login apres reactivation -> 200",
            s == 200 and isinstance(corps, dict) and bool(corps.get("accessToken")),
            f"{s} {brut[:300]}",
        )
        if s == 200 and isinstance(corps, dict):
            self.token_eleve = corps["accessToken"]

    def verifier_statistiques(self) -> None:
        # --- Utilisateurs ----------------------------------------------------
        s, stats, brut = self.api.requete(
            "GET", "/api/auth/statistiques", jeton=self.token_admin,
        )
        self.check("GET /api/auth/statistiques -> 200", s == 200, f"{s} {brut[:300]}")
        if isinstance(stats, dict):
            self.check(
                "stats auth : champs complets",
                all(champ in stats for champ in CHAMPS_STATS_AUTH), brut[:300],
            )
            self.check(
                "stats auth : etudiants + admins = total",
                stats.get("etudiants", 0) + stats.get("admins", 0)
                == stats.get("totalUtilisateurs"),
                brut[:300],
            )
            self.check(
                "stats auth : actifs + desactives = total",
                stats.get("comptesActifs", 0) + stats.get("comptesDesactives", 0)
                == stats.get("totalUtilisateurs"),
                brut[:300],
            )
            self.check(
                "stats auth : nouveaux7Jours <= nouveaux30Jours <= total",
                0 <= stats.get("nouveaux7Jours", -1) <= stats.get("nouveaux30Jours", -1)
                <= stats.get("totalUtilisateurs", -1),
                brut[:300],
            )
            print("  stats auth:", json.dumps(stats, ensure_ascii=False))

        # --- Catalogue -------------------------------------------------------
        s, stats, brut = self.api.requete(
            "GET", "/api/catalog/admin/statistiques", jeton=self.token_admin,
        )
        self.check(
            "GET /api/catalog/admin/statistiques -> 200", s == 200, f"{s} {brut[:300]}",
        )
        if isinstance(stats, dict):
            self.check(
                "stats catalogue : champs complets",
                all(champ in stats for champ in CHAMPS_STATS_CATALOGUE), brut[:300],
            )
            self.check(
                "stats catalogue : publiques + privees = total ecoles",
                stats.get("ecolesPubliques", 0) + stats.get("ecolesPrivees", 0)
                == stats.get("totalEcoles"),
                brut[:300],
            )
            self.check(
                "stats catalogue : formations avec critere <= total formations",
                0 <= stats.get("formationsAvecCritere", -1)
                <= stats.get("totalFormations", -1),
                brut[:300],
            )
            villes = stats.get("repartitionVilles", [])
            self.check(
                "stats catalogue : repartitionVilles coherente",
                isinstance(villes, list)
                and all(isinstance(v, dict) and isinstance(v.get("ecoles"), int)
                        and v.get("ecoles", 0) >= 0 for v in villes)
                and sum(v.get("ecoles", 0) for v in villes)
                == stats.get("totalEcoles", -1),
                brut[:400],
            )
            domaines = stats.get("repartitionDomaines", [])
            self.check(
                "stats catalogue : repartitionDomaines coherente",
                isinstance(domaines, list)
                and all(isinstance(d, dict) and isinstance(d.get("filieres"), int)
                        and d.get("filieres", 0) >= 0 for d in domaines),
                brut[:400],
            )
            print("  stats catalogue:", json.dumps(stats, ensure_ascii=False))

        # --- Activite questionnaire -----------------------------------------
        s, stats, brut = self.api.requete(
            "GET", "/api/recommendation/admin/statistiques", jeton=self.token_admin,
        )
        self.check(
            "GET /api/recommendation/admin/statistiques -> 200",
            s == 200, f"{s} {brut[:300]}",
        )
        if isinstance(stats, dict):
            self.check(
                "stats recommandation : champs complets",
                all(champ in stats for champ in CHAMPS_STATS_RECO), brut[:300],
            )
            self.check(
                "stats recommandation : compteurs coherents",
                all(isinstance(stats.get(champ), int) and stats.get(champ) >= 0
                    for champ in CHAMPS_STATS_RECO[:-1])
                and stats.get("utilisateursAyantSoumis", 0)
                <= stats.get("totalSoumissions", -1)
                and stats.get("soumissions7Jours", -1)
                <= stats.get("soumissions30Jours", -1)
                <= stats.get("totalSoumissions", -1),
                brut[:300],
            )
            self.check(
                "stats recommandation : derniereSoumission ISO ou null",
                est_date_iso(stats.get("derniereSoumission")), brut[:300],
            )
            print("  stats recommandation:", json.dumps(stats, ensure_ascii=False))

    def verifier_endpoints_publics(self) -> None:
        for chemin in (
            "/api/catalog/ecoles",
            "/api/catalog/filieres",
            "/api/catalog/filieres/reference",
        ):
            s, _, _ = self.api.requete("GET", chemin)
            self.check(f"GET public {chemin} -> 200", s == 200, str(s))

    # --- Nettoyage -----------------------------------------------------------

    def nettoyer_catalogue(self) -> None:
        if not self.token_admin:
            return
        for chemin, identifiant in (
            (f"/api/catalog/admin/formations/{self.formation_id}", self.formation_id),
            (f"/api/catalog/admin/filieres/{self.filiere_id}", self.filiere_id),
            (f"/api/catalog/admin/ecoles/{self.ecole_id}", self.ecole_id),
        ):
            if identifiant:
                self.api.requete("DELETE", chemin, jeton=self.token_admin)
        self.formation_id = self.filiere_id = self.ecole_id = None

    def nettoyer_comptes(self) -> None:
        if not self.emails_crees or self.args.no_cleanup:
            return
        liste = ", ".join(sql_litteral(email) for email in self.emails_crees)
        sous_requete = f"(SELECT id FROM users WHERE email IN ({liste}))"
        identifiants = []
        if self.eleve_email in self.emails_crees and self.eleve_id:
            identifiants.append(self.eleve_id)
        if self.admin_email in self.emails_crees and self.admin_id:
            identifiants.append(self.admin_id)
        if identifiants:
            ids_sql = ", ".join(sql_litteral(identifiant) for identifiant in identifiants)
            sql_recommandation = (
                f"DELETE FROM questionnaire_submission WHERE user_id IN ({ids_sql}); "
                f"DELETE FROM ponderation_utilisateur WHERE user_id IN ({ids_sql});"
            )
            ok_reco, erreur_reco = psql(
                sql_recommandation, self.args.postgres_container, "recommendation_db",
            )
            if not ok_reco:
                self.warn(f"nettoyage recommandation E2E partiel : {erreur_reco[:300]}")
        sql = (
            "BEGIN; "
            f"DELETE FROM refresh_token WHERE user_id IN {sous_requete}; "
            f"DELETE FROM password_reset_tokens WHERE user_id IN {sous_requete}; "
            f"DELETE FROM users WHERE email IN ({liste}); "
            "COMMIT;"
        )
        ok, erreur = psql(sql, self.args.postgres_container)
        if ok:
            print(f"  comptes de test supprimes ({len(self.emails_crees)})")
        else:
            self.warn(
                "nettoyage des comptes E2E impossible "
                f"({', '.join(self.emails_crees)}) : {erreur[:300]}"
            )

    def nettoyer(self) -> None:
        print("\nNettoyage :")
        self.nettoyer_catalogue()
        self.nettoyer_comptes()

    # --- Execution -----------------------------------------------------------

    def executer(self) -> int:
        if not self.attendre_stack():
            return 1
        print(f"Stack prete sur {self.api.base} ; suffixe E2E {self.suffixe}\n")
        try:
            self.creer_comptes()
            if not (self.token_admin and self.token_eleve):
                print("Arret : comptes de test ou jetons indisponibles.")
                return 1
            self.verifier_acces()
            self.verifier_utilisateurs()
            self.verifier_catalogue()
            self.verifier_entrees_invalides()
            self.verifier_suppressions_protegees()
            self.verifier_cycle_utilisateur()
            self.verifier_statistiques()
            self.verifier_endpoints_publics()
        finally:
            self.nettoyer()

        print(
            f"\nRESUME: {self.nombre_pass} PASS, {len(self.echecs)} ECHEC(S), "
            f"{len(self.avertissements)} WARNING(S)"
        )
        if self.echecs:
            print("Echecs :", self.echecs)
        return 0 if not self.echecs else 1


def parser_arguments() -> argparse.Namespace:
    parser = argparse.ArgumentParser(
        description="Test E2E admin via la gateway (US30, US33, US34).",
    )
    parser.add_argument(
        "--base-url", default=os.environ.get("E2E_BASE_URL", DEFAULT_BASE_URL),
        help=f"URL de la gateway (defaut : {DEFAULT_BASE_URL})",
    )
    parser.add_argument(
        "--admin-email", default=os.environ.get("E2E_ADMIN_EMAIL", ""),
        help="Admin preexistant (evite la creation/promotion SQL si fourni avec le mot de passe)",
    )
    parser.add_argument(
        "--admin-password", default=os.environ.get("E2E_ADMIN_PASSWORD", ""),
        help="Mot de passe de l'admin preexistant",
    )
    parser.add_argument(
        "--postgres-container",
        default=os.environ.get("E2E_POSTGRES_CONTAINER", DEFAULT_POSTGRES_CONTAINER),
        help="Conteneur PostgreSQL de dev (defaut : %(default)s)",
    )
    parser.add_argument(
        "--wait-seconds", type=int,
        default=int(os.environ.get("E2E_WAIT_SECONDS", "180")),
        help="Attente maximale de la stack en secondes (defaut : 180)",
    )
    parser.add_argument(
        "--no-cleanup", action="store_true",
        default=os.environ.get("E2E_CLEANUP", "1") in ("0", "false", "False"),
        help="Conserver les comptes E2E crees (le catalogue est toujours nettoye)",
    )
    return parser.parse_args()


def main() -> int:
    if hasattr(sys.stdout, "reconfigure"):
        sys.stdout.reconfigure(encoding="utf-8", errors="replace")
    args = parser_arguments()
    if bool(args.admin_email) != bool(args.admin_password):
        print(
            "Fournissez E2E_ADMIN_EMAIL et E2E_ADMIN_PASSWORD ensemble, "
            "ou aucun des deux pour creer un admin de test."
        )
        return 2
    api = ClientApi(args.base_url)
    return ScenarioAdmin(api, args).executer()


if __name__ == "__main__":
    sys.exit(main())
