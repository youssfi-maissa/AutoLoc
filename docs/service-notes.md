# Atelier 4 — Couche Service, IoC et injection

Les services sont dans `tn.esprit.autoloc.service`. Ils utilisent les entités du package `tn.esprit.autoloc.entites` et les interfaces Spring Data du package `tn.esprit.autoloc.repository`. Chaque implémentation est un bean `@Service` sans état métier ; son repository est un champ `final` généré par `@RequiredArgsConstructor`.

## A. Modes d'injection comparés

| Critère | Injection par constructeur (`@RequiredArgsConstructor`) | Injection par attribut (`@Autowired`) |
|---|---|---|
| Champ `final` possible | Oui | Non |
| Dépendance visible dans la signature de la classe | Oui, via le constructeur généré | Non |
| Utilisation hors conteneur sans dépendance nulle | Oui, si le repository est fourni au constructeur | Non, le champ reste non injecté |
| Signalement SonarQube for IDE (S6813) | Non, c'est le mode recommandé | Oui, l'injection directe par attribut est à éviter |

Tous les services AutoLoc conservent l'injection par constructeur.

## B. Services et dépendances

| Service | Dépendance injectée | Mode | Justification |
|---|---|---|---|
| `AgenceServiceImpl` | `IAgenceRepository` | Constructeur | Dépend de l'abstraction Repository ; service sans état. |
| `ClientServiceImpl` | `IClientRepository` | Constructeur | Dépend de l'abstraction Repository ; service sans état. |
| `ContratServiceImpl` | `IContratRepository` | Constructeur | Dépend de l'abstraction Repository ; service sans état. |
| `EmployeServiceImpl` | `IEmployeRepository` | Constructeur | Dépend de l'abstraction Repository ; service sans état. |
| `EquipementServiceImpl` | `IEquipementRepository` | Constructeur | Dépend de l'abstraction Repository ; service sans état. |
| `MaintenanceServiceImpl` | `IMaintenanceRepository` | Constructeur | Dépend de l'abstraction Repository ; service sans état. |
| `PaiementServiceImpl` | `IPaiementRepository` | Constructeur | Lecture seule ; les écritures passent par le contrat. |
| `ReservationServiceImpl` | `IReservationRepository` | Constructeur | Dépend de l'abstraction Repository ; service sans état. |
| `VehiculeServiceImpl` | `IVehiculeRepository` | Constructeur | Dépend de l'abstraction Repository ; service sans état. |

Les méthodes `create` refusent une entité portant déjà un identifiant. Les méthodes `update` chargent d'abord l'entité existante et ne recopient que les attributs modifiables ; les collections d'associations ne sont pas remplacées. Une ressource absente provoque `ResourceNotFoundException`. Les règles de validation métier lèvent `IllegalArgumentException`. Le modèle actuel ne possède ni quantité pour `Equipement`, ni coût pour `Maintenance` : aucune validation de ces attributs inexistants n'est possible. La maintenance valide ses dates.

## C. Diagnostic des erreurs du conteneur

| Message | Cause probable | Correction |
|---|---|---|
| `IContratService` introuvable au constructeur de `ContratController` | `ContratServiceImpl` n'est pas annoté `@Service` (ou l'annotation est absente), ou la classe est en dehors des packages scannés par `AutolocApplication`. | Ajouter `@Service` à l'implémentation et la placer sous `tn.esprit.autoloc`, par exemple dans `tn.esprit.autoloc.service`. Vérifier qu'elle implémente bien `IContratService`. |
| Deux beans `emailNotificateur` et `smsNotificateur` sont candidats | Plusieurs beans correspondent au même type attendu. | Annoter l'implémentation par défaut `@Primary`, ou annoter le paramètre du constructeur consommateur `@Qualifier("emailNotificateur")` (ou le bean voulu). |
| Cycle entre `clientServiceImpl` et `reservationServiceImpl` | Chacun requiert l'autre au constructeur, donc aucun ne peut être construit en premier. | Supprimer la dépendance circulaire par conception : déplacer la logique partagée dans un service tiers, ou faire porter une opération à un seul service et fournir à l'autre une dépendance à sens unique. L'injection constructeur rend le cycle explicite plutôt que de masquer un bean partiellement initialisé. |

## D. Anomalies SonarQube for IDE et corrections

| Règle / anomalie | Explication | Correction dans le projet |
|---|---|---|
| S6813 — injection par attribut | L'injection par champ masque les dépendances et empêche de rendre le champ `final`. | Les implémentations utilisent `@RequiredArgsConstructor` et un champ `final` de type interface Repository. |
| S112 — exception générique | Lever `RuntimeException` ne communique pas précisément l'erreur métier. | La recherche d'un identifiant absent lève `ResourceNotFoundException`, dédiée à cette situation. |
| État mutable dans un service singleton | Des données de requête conservées dans des champs pourraient être partagées entre requêtes concurrentes. | Les services ne conservent que leur dépendance Repository, qui est `final` ; les données sont locales aux méthodes. |

Le plugin SonarQube for IDE s'exécute dans IntelliJ IDEA ; la vérification des règles effectives est à faire depuis le panneau d'analyse de l'IDE.

## E. Questions de compréhension

1. **Où est le `new` de `ContratServiceImpl` et qui l'exécute ?** Il n'est pas écrit dans le code applicatif : le conteneur Spring crée l'instance détectée grâce à `@Service` et résout son constructeur.
2. **Pourquoi un contrôleur dépend-il de `IContratService` plutôt que de `ContratServiceImpl` ?** L'interface découple le contrôleur de l'implémentation et facilite son remplacement et son test.
3. **Pourquoi un service singleton reste-t-il sans état ?** Une même instance sert plusieurs requêtes concurrentes. Stocker le contrat courant dans un champ pourrait faire lire ou modifier à une requête les données d'une autre.
4. **Pourquoi `update` charge-t-il l'existant avant `save` ?** Pour ne modifier que les champs prévus, garder l'identifiant et préserver les associations/collections existantes, plutôt que d'écraser des valeurs absentes de l'objet reçu.
5. **`@Component` et `@Bean` ? `@Primary` et `@Qualifier` ? Pourquoi le paiement est-il en lecture seule ?** `@Component` marque une classe détectée par scan ; `@Bean` déclare explicitement une instance depuis une méthode de configuration. `@Primary` choisit par défaut parmi plusieurs beans d'un type ; `@Qualifier` choisit explicitement le candidat à un point d'injection. `IPaiementService` n'expose que la lecture car les paiements sont créés et gérés dans le contexte d'un contrat.
