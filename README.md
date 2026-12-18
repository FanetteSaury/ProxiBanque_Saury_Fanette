# ProxiBanque

> **Note pour le professeur**
>
> Ce README reprend l'analyse que j'avais rédigée sur papier, reformulée par Claude (IA), y compris le diagramme de classes UML. Claude a aussi ajouté les informations de version (Java, Spring Boot, Hibernate, H2, Lombok, Maven).

API REST de gestion bancaire pour les conseillers de ProxiBanque, en **architecture en couches** avec Spring Boot.

Projet de synthèse JEE / Spring Boot, EPITA S7.

## Lancer le projet

Prérequis : Java 21.

```bash
./mvnw spring-boot:run
```

- API : `http://localhost:8080`
- Console H2 : `http://localhost:8080/h2-console` (JDBC URL `jdbc:h2:mem:proxibanque`, user `sa`, mot de passe vide)

La base est en mémoire et rechargée à chaque démarrage depuis `src/main/resources/data.sql`.

## Stack

| Élément | Version |
|---|---|
| Java | 21 |
| Spring Boot | 4.2.1 (Web MVC, Data JPA, Validation) |
| Spring Framework | 7.1.1 |
| Hibernate ORM | 7.4.18 |
| H2 (base en mémoire) | 2.5.252 |
| Lombok | 1.18.48 |
| Maven (wrapper) | 3.10.2 |

## Architecture en couches

Chaque couche n'appelle que la couche du dessous, toujours par une interface.

```
controller   ClientController, CompteController          HTTP, DTO uniquement
    ↓
service      ClientService, CompteService (interfaces)   règles métier, transactions
             + ...Implementation
    ↓        mapper (ClientMapper, CompteMapper)         entité ⇄ DTO
repository   ClientRepository, CompteRepository,         Spring Data JPA
             ConseillerRepository
    ↓
base H2
```

## Diagramme de classes

En **vert**, ce qui est implémenté. En blanc, ce qui est modélisé mais pas encore codé.

```mermaid
classDiagram
    direction TB

    class Employe {
        <<abstract>>
        Long id
        String nom
        String prenom
    }
    class Gerant
    class Agence {
        String id
        LocalDate dateCreation
    }
    class Conseiller {
        Long id
        String nom
        String prenom
    }
    class Client {
        Long id
        String nom
        String prenom
        String adresse
        String codePostal
        String ville
        String telephone
        boolean actif
    }
    class SimulationCredit {
        BigDecimal montant
        int dureeMois
        BigDecimal taux
        mensualite() BigDecimal
    }
    class Virement {
        Long id
        BigDecimal montant
        LocalDateTime date
    }
    class Compte {
        <<abstract>>
        Long id
        String numero
        BigDecimal solde
        LocalDate dateOuverture
        getSoldeMinimum() BigDecimal
    }
    class CompteCourant {
        BigDecimal decouvertAutorise
        getSoldeMinimum() BigDecimal
    }
    class CompteEpargne {
        BigDecimal tauxRemuneration
        getSoldeMinimum() BigDecimal
    }
    class Carte {
        Long id
        String numero
        boolean active
    }
    class TypeCarte {
        <<enumeration>>
        VISA_ELECTRON
        VISA_PREMIER
    }

    Employe <|-- Gerant
    Gerant "1" -- "1" Agence : dirige
    Agence "1" o-- "*" Conseiller
    Employe <|-- Conseiller
    Conseiller "1" <-- "0..10" Client : conseiller
    Client ..> SimulationCredit
    Client "1" *-- "0..2" Compte : un courant, un épargne max
    Virement --> "2" Compte : source et cible
    Compte <|-- CompteCourant
    Compte <|-- CompteEpargne
    CompteCourant "1" o-- "*" Carte
    Carte --> TypeCarte

    style Conseiller fill:#c8f7c5,stroke:#2e7d32
    style Client fill:#c8f7c5,stroke:#2e7d32
    style Compte fill:#c8f7c5,stroke:#2e7d32
    style CompteCourant fill:#c8f7c5,stroke:#2e7d32
    style CompteEpargne fill:#c8f7c5,stroke:#2e7d32
    style Carte fill:#c8f7c5,stroke:#2e7d32
    style TypeCarte fill:#c8f7c5,stroke:#2e7d32
```

Dans le code, `Conseiller` est une entité autonome : l'héritage `Employe` et l'`Agence` ne sont pas encore implémentés.

## Fonctionnalités implémentées

| Fonctionnalité | Endpoint | Règles |
|---|---|---|
| Lister les clients d'un conseiller | `GET /clients?conseillerId=1` | seulement les clients actifs |
| Lire un client | `GET /clients/{id}` | 404 si absent ou supprimé |
| Créer un client | `POST /clients` | 10 clients actifs max par conseiller (422), nom et prénom obligatoires (400), réponse 201 |
| Modifier un client | `PUT /clients/{id}` | coordonnées seulement, le conseiller ne change pas |
| Supprimer un client | `DELETE /clients/{id}` | comptes supprimés, cartes désactivées, client gardé inactif, réponse 204 |
| Lire un compte | `GET /comptes/{numero}` | renvoie le type et le solde minimum |
| Virement compte à compte | `POST /comptes/virements` | montant positif, source différente de la cible, solde minimum respecté (422), transactionnel |

Exemple de virement :

```bash
curl -i -X POST localhost:8080/comptes/virements \
  -H 'Content-Type: application/json' \
  -d '{"source":"3KLMNO009012","cible":"1ABCDE001234","montant":500}'
```

### Le polymorphisme des comptes

`Compte` est abstrait et déclare `getSoldeMinimum()`.

- `CompteCourant` renvoie `-decouvertAutorise` (-1000 par défaut).
- `CompteEpargne` renvoie 0, il ne peut jamais être négatif.

Le virement compare le nouveau solde à `getSoldeMinimum()` sans jamais tester le type du compte. En base, les deux types partagent la table `compte` (`SINGLE_TABLE`), distingués par la colonne `type_compte`.

### Données de test

| Client | Ville | Compte courant | Compte épargne |
|---|---|---|---|
| Fanette Saury | Paris | `1ABCDE001234`, -1000 €, découvert épuisé | `3KLMNO009012`, 11 475 € |
| Bob Bobi | New York | `2FGHIJ005678`, 2 500 € | aucun |

Conseillère : Grace Augustine (id 1).

## Fonctionnalités souhaitées

Par ordre de priorité :

1. **Audit des clients à surveiller** : lister les comptes courants qui utilisent plus de 80 % de leur découvert, pour que le conseiller anticipe.
2. **Contrôle du conseiller sur les virements** : n'autoriser un virement que depuis un compte d'un de ses clients. Aujourd'hui, tout compte peut être débité.
3. **Historique des virements** : enregistrer chaque virement (entité `Virement`) et le consulter par compte.
4. **Simulation de crédit** consommation et immobilier : calcul de la mensualité.
5. **Agence, gérant et employés** : rattacher les conseillers à une agence (identifiant de 5 caractères, date de création) dirigée par un gérant.
6. **Gestion des cartes** : créer, activer et désactiver une carte Visa Electron ou Premier.
7. **Gestion des erreurs centralisée** : un `@RestControllerAdvice` au format Problem Details, au lieu des `ResponseStatusException`.
8. **Tests** : tests du repository (`@DataJpaTest`) et du controller (`@WebMvcTest` avec un service mocké).

Hors périmètre, sur consigne : la gestion de patrimoine des clients fortunés.

## Choix de conception

- **DTO en entrée et en sortie** : le controller ne manipule jamais d'entité JPA. `ClientCreateDto` est validé et ne contient que ce que l'utilisateur a le droit de fournir.
- **Mapper manuel** (`@Component`) à la place de MapStruct, pour garder le projet simple.
- **Clé technique et clé métier** : `id` généré par la base, `numero` unique pour le compte, exposé dans l'API.
- **Suppression logique** du client (`actif = false`), pour respecter la règle « comptes supprimés, cartes désactivées ».
- **Cartes rattachées au compte courant**, sans cascade de suppression : à la suppression du compte, elles restent en base, désactivées.
- **`BigDecimal`** pour les montants, jamais `double`.
