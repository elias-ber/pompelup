# Pompelup

Application Android qui aide à trouver la station-service la moins chère autour de soi ou d'une adresse.

Projet réalisé en binôme par **Elias** et **Antoine**.

## Fonctionnalités

- **Carte** : stations dans un rayon de 5 km, avec le prix du carburant choisi. Les moins chères sont en bleu.
- **Fiche station** : prix de tous les carburants, ruptures, services et itinéraire en voiture.
- **Classement** : stations triées par prix ou par distance.
- **Recherche d'adresse** avec suggestions.
- **Compte utilisateur** : inscription, connexion, favoris et gestion du profil.

La carte, le classement et la recherche fonctionnent sans compte et sans notre backend.

## Technologies

| Besoin | Choix |
|---|---|
| Interface | Kotlin, 100 % Jetpack Compose, Material 3 |
| Navigation | Navigation Compose |
| Carte | MapLibre Compose, fonds de carte OpenFreeMap |
| Réseau | Retrofit et Gson |
| Localisation | Google Play Services Location |
| Tests | JUnit, MockK, kotlinx-coroutines-test |

### Sources de données

| Source | Utilisation |
|---|---|
| [data.economie.gouv.fr](https://data.economie.gouv.fr/explore/dataset/prix-des-carburants-en-france-flux-instantane-v2/) | Stations et prix des carburants |
| [Géoplateforme](https://geoservices.ign.fr/documentation/services/services-geoplateforme/geocodage) | Recherche d'adresse |
| [OSRM](https://project-osrm.org/) | Calcul d'itinéraire |
| [pompelup-api](https://github.com/elias-ber/pompelup-api) | Notre backend : comptes et favoris |

Les trois API publiques ne demandent pas de clé.

## Lancer le projet

### 1. L'application

1. Ouvrir le dossier dans Android Studio et attendre la synchronisation Gradle.
2. Lancer l'application sur un **émulateur** (Android 7.0 minimum, API 24).
3. Accepter la localisation, ou chercher une adresse.

### 2. Le backend (pour les comptes et les favoris)

#### a. Installation manuelle
Il faut Node.js et PostgreSQL 13 ou plus récent.

```bash
git clone https://github.com/elias-ber/pompelup-api.git
cd pompelup-api
npm install
createdb -U postgres pompelup
psql -U postgres -d pompelup -f database.sql
```

Copier ensuite `.example.env` en `.env`, adapter `DATABASE_URL` si besoin, puis démarrer le serveur :

```bash
npm start
```

#### b. Installation via Docker

*Suivre les étapes du repo de l'API.*


L'application contacte le backend sur `http://10.0.2.2:3000`, l'adresse de l'ordinateur vue depuis l'émulateur. Sur un vrai téléphone, les comptes et les favoris ne fonctionnent donc pas sans changer `BACKEND_URL` dans `AuthRepository.kt` et `network_security_config.xml`.


## Architecture

L'application suit le modèle **MVVM** :

- **Écrans Compose** : ils affichent l'état et transmettent les actions de l'utilisateur.
- **ViewModels** : ils contiennent la logique et exposent un `UiState` dans un `StateFlow` en lecture seule.
- **Repositories et API** : ils récupèrent les données.

```mermaid
flowchart TD
    subgraph Ecrans["Écrans Compose"]
        UI["Carte · Classement · Favoris<br/>Profil · Connexion · Inscription"]
    end

    subgraph VM["ViewModels"]
        Login["LoginViewModel"]
        SignIn["SignInViewModel"]
        Profile["ProfileViewModel"]
        Ranking["RankingViewModel"]
        Favorites["FavoritesViewModel"]
        Backend["BackendViewModel"]
        Map["MapViewModel"]
        Address["AddressViewModel"]
    end

    subgraph Data["Données"]
        Repos["AuthRepository<br/>UserRepository<br/>StationRepository"]
        Apis["AddressApi<br/>RouteApi"]
    end

    UI -->|actions| VM
    VM -->|UiState| UI
    Backend -.->|état observé| Login
    Backend -.->|état observé| SignIn
    Backend -.->|état observé| Profile
    Backend -.->|état observé| Ranking
    Map -.->|état observé| Ranking
    Backend --> Repos
    Favorites --> Repos
    Map --> Repos
    Map --> Apis
    Address --> Apis
```

| Écran | UiState | Rôle du ViewModel |
|---|---|---|
| Carte | `MapUiState` | Stations, position, itinéraire |
| Classement | `RankingUiState` | Tri et onglet, à partir des stations de la carte |
| Favoris | `FavoritesUiState` | Détail des stations favorites |
| Profil | `ProfileUiState` | Formulaires du profil |
| Connexion | `LoginUiState` | Formulaire de connexion |
| Inscription | `SignInUiState` | Formulaire d'inscription |

Deux états ne correspondent pas à un écran :

- `BackendUiState` : la session, les favoris et les avis, partagés par plusieurs écrans.
- `AddressUiState` : la recherche d'adresse, commune à la Carte et au Classement.

### Organisation du code

```
app/src/main/java/com/example/pompelup/
├── *.kt          Écrans et composants Compose (navigation dans MainScreen.kt)
├── viewmodel/    ViewModels et UiState
├── data/         Repositories et interfaces Retrofit
├── model/        Classes de données
└── ui/theme/     Couleurs, textes et formes
```

### Session

Le backend renvoie un jeton d'accès et un jeton de rafraîchissement (JWT), conservés dans les `SharedPreferences` privées de l'application. Après une réponse 401, les jetons sont renouvelés et la requête est rejouée une fois.

## Tests

Chaque ViewModel a son test unitaire dans `app/src/test/`. Les repositories et les API y sont remplacés par des faux, donc aucun test n'utilise le réseau.

```bash
./gradlew :app:testDebugUnitTest
```

Sous Windows, utiliser `.\gradlew.bat` à la place de `./gradlew`.

## Usage de l'IA

Nous avons utilisé l'IA pour analyser le projet et proposer du code. Voici trois propositions que nous avons refusées.

### 1. Choix de la carte : Google Maps

- **Proposition :** utiliser Google Maps.
- **Notre choix :** MapLibre, avec les fonds de carte OpenFreeMap.
- **Pourquoi :** Google Maps impose un compte de facturation et une clé d'API à gérer, alors que le dépôt ne doit en contenir aucune.

### 2. Affichage des stations : des Painter personnalisés

- **Proposition :** dessiner les marqueurs des stations avec des `Painter` personnalisés.
- **Notre choix :** un composable simple, `StationMarker`, placé sur la carte.
- **Pourquoi :** le code est moins complexe et plus facile à maintenir.

### 3. Navigation entre les écrans : un HorizontalPager

- **Proposition :** passer d'une page à l'autre en balayant l'écran, avec un `HorizontalPager`. Le balayage marchait sur Classement et Profil, mais était désactivé sur la Carte pour éviter les conflits avec ses gestes.
- **Notre choix :** Navigation Compose pour tous les écrans.
- **Pourquoi :** Navigation Compose était demandée.

## Améliorations possibles

- **Changement de distance :** Pouvoir changer la distance de rechrche des stations.
- **Filtrer stations par services** : Pouvoir choisir ses stations avec filtre sur les services.
- **Ajouter un avis sur une station (plus complexe)** : Les routes API des `reviews` sont déjà implémentées, il faudrait ajouter un screen, des composable et un viewmodel ReviewsViewModel.


## Slides du projets

Les slides du projet se trouve dans `docs/slides.pdf`
