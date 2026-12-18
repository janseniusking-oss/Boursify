# BOURSIFY

Plateforme de recherche de bourses d'etudes par pays de destination. Cette premiere tranche livre le catalogue public et ses regles de publication; les autres modules sont decrits dans l'architecture cible ci-dessous.

## Architecture cible

```text
com.boursify
|-- common       configuration, erreurs API, utilitaires
|-- security     authentification, RBAC, journal d'audit
|-- account      comptes, consentements, preferences
|-- country      destinations et navigation du catalogue
|-- scholarship  offres, sources, publication, recherche
|-- profile      profil academique et extraction documentaire consentie
|-- recommendation correspondances explicables, opt-in
|-- application favoris, checklist, depots et suivi
|-- notification evenements, preferences, canaux
|-- admin        moderation, statistiques, liens et sources
```

Le code actuellement livre implemente `country`, `scholarship` et le socle `common`. La separation permet d'ajouter les autres modules sans melanger les responsabilites.

### Modele de donnees cible

| Table | Responsabilite |
|---|---|
| `countries` | Pays de destination, slug, code ISO, visibilite |
| `users`, `user_roles` | Compte, mot de passe hache, roles STUDENT/ADMIN |
| `consents` | Finalite, etat explicite, date et version du consentement |
| `academic_profiles` | Parcours saisi et valide par l'etudiant |
| `documents` | Metadonnees de documents prives; stockage hors web public |
| `scholarships` | Offre, dates, eligibility, financement, source et lien officiel verifies |
| `scholarship_levels`, `scholarship_fields`, `required_documents` | Attributs et pieces requises d'une offre |
| `seat_updates` | Places restantes, source autorisee et date de mise a jour |
| `favorites`, `applications`, `application_documents` | Favoris, checklist, depots et suivi individuel |
| `recommendations` | Score, criteres expliques et date de calcul (non-garanties) |
| `notifications`, `notification_preferences` | Evenements deduplicables et canaux autorises |
| `audit_events`, `scholarship_views`, `official_link_clicks` | Actions sensibles et statistiques |

Les candidatures BOURSIFY sont stockees separement des places communiquees par la source. Une candidature ne modifie jamais le nombre de places.

### Endpoints et services cles

| Endpoint | Acces cible | Fonction |
|---|---|---|
| `GET /api/countries` | Public | Destinations disponibles |
| `GET /api/countries/{slug}/scholarships` | Public | Offres actives du pays, filtres et tri |
| `GET /api/scholarships/{id}` | Public | Detail, source, verifications et informations manquantes |
| `POST /api/auth/register`, `/login`, `/password-reset` | Public | Cycle de compte |
| `GET/PUT /api/me/profile`, `/api/me/preferences` | Etudiant | Profil et opt-in de recommandation |
| `POST /api/me/documents` | Etudiant | Depot prive; extraction apres consentement seulement |
| `GET /api/me/recommendations` | Etudiant opt-in | Suggestions avec explication |
| `GET/POST /api/me/applications`, `/api/me/favorites` | Etudiant | Dossiers, checklist et favoris |
| `GET/PUT /api/me/notifications` | Etudiant | Notifications et preferences |
| `/api/admin/**` | Admin | Moderation, offres, sources, places et statistiques |

Les services principaux sont `ScholarshipCatalogService` (visibilite et filtres), `ScholarshipPublicationValidator` (invariants RG02/03/05), `ScholarshipExpiryService` (RG04), `ConsentService` (RG07/08/11), `RecommendationService` (RG09/10) et `NotificationService` (RG14).

## Version actuelle

- API REST Spring Boot / Spring Data JPA, PostgreSQL en profil `prod` et H2 en memoire pour le demarrage local.
- Catalogue public navigue depuis le pays, filtres niveau/domaine/financement/universite/langue/mots-cles/date, tri echeance/publication/pertinence.
- Les offres brouillons ou expirees ne figurent pas dans la liste ouverte.
- Une offre publiee est refusee sans source et date de verification, ou sans lien officiel verifie.
- Les places restantes sont renvoyees seulement avec une source autorisee et une date de mise a jour.
- Interface responsive en HTML/CSS/JavaScript, servie par Spring Boot.

Les comptes, depots internes, extraction Tika/OCR, recommandations et notifications ne sont pas encore implementes. Aucun document personnel n'est collecte dans cette version.

## Demarrage

Necessite Java 21 et Maven 3.9+.

```powershell
mvn spring-boot:run
```

Ouvrir http://localhost:8080. H2 est utilise par defaut et les pays de destination sont initialises sans offres fictives.

Pour PostgreSQL:

```powershell
$env:SPRING_PROFILES_ACTIVE = "prod"
$env:DB_URL = "jdbc:postgresql://localhost:5432/boursify"
$env:DB_USERNAME = "boursify"
$env:DB_PASSWORD = "change-me"
mvn spring-boot:run
```

Ne pas utiliser les identifiants d'exemple en production. La securite d'administration et l'authentification doivent etre activees avant toute exposition publique avec ecriture.
