# Gestion des absences et documents administratifs d'un établissement scolaire
## 1. Présentation du projet

Ce projet a été réalisé dans le cadre de mon stage au sein d'un établissement scolaire. Il répond à une demande du directeur, qui souhaitait faciliter et automatiser la préparation des documents administratifs liés aux absences des enseignants, auparavant remplis manuellement.

L'application a donc été conçue pour répondre aux besoins réels de l'établissement, en simplifiant la gestion des absences et la génération des documents administratifs.

## 2. Fonctionnalités principales

- **Authentification** : accès à l'application à travers une fenêtre de connexion.
- **Gestion des employés** : ajout, modification, suppression, recherche et consultation des employés.
- **Gestion des absences** : enregistrement, consultation, suppression et suivi de la reprise du travail.
- **Tableau de bord** : affichage des statistiques concernant les employés et les absences.
- **Génération de documents** : choix d'un modèle, sélection d'un employé et remplissage des informations nécessaires.
- **Historique des documents** : consultation et gestion des documents générés.
- **Exportation et impression** : affichage des documents et exportation au format PNG, ainsi que leur impression.

## 3. Technologies utilisées

- Java : langage de programmation.
- Java Swing : développement de l'interface graphique.
- JDBC : communication entre l'application Java et la base de données.
- MySQL : système de gestion de base de données.
- WampServer : environnement local de développement et d'exécution de MySQL.
- phpMyAdmin : administration de la base de données.

## 4. Architecture de l'application

Le projet adopte une architecture MVC associée au patron de conception DAO.

### 4.1. Architecture MVC

**Model (modele)**

Contient les classes représentant les données et les objets métier de l'application.

Exemples :
- `Personne`
- `Employe`
- `Enseignant`
- `Administratif`
- `Absence`
- `DocumentGenere`
- `ModeleDocument`

**View (vue)**

Contient les interfaces graphiques développées avec Java Swing.

Exemples :
- `FenetreConnexion`
- `FenetrePrincipale`
- `PanelTableauBord`
- `PanelAbsences`
- `PanelDocuments`
- `DialogAbsence`

**Controller (controleur)**

Gère les interactions entre les vues et les données. Il reçoit les actions de l'utilisateur et fait appel aux DAO pour effectuer les opérations nécessaires.

Exemples :
- `AuthControleur`
- `EmployeControleur`
- `AbsenceControleur`
- `DocumentControleur`

### 4.2. Patron DAO (Data Access Object)

Le patron DAO permet de séparer l'accès à la base de données du reste de l'application.

Les interfaces définissent les opérations disponibles, tandis que leurs implémentations réalisent les traitements.

Interfaces :
- `EmployeDAO`
- `AbsenceDAO`
- `DocumentDAO`

Implémentations :
- `EmployeDAOJdbc`
- `AbsenceDAOJdbc`
- `DocumentDAOJdbc`
- `EmployeDAOMemoire`

Les classes JDBC utilisent `Connection`, `PreparedStatement` et `ResultSet` pour communiquer avec MySQL.

La classe `Connexion` centralise les paramètres et l'ouverture de la connexion à la base de données.

## 5. Concepts de programmation orientée objet utilisés

### 5.1. Encapsulation

Les attributs des classes métier sont déclarés privés (`private`). Leur accès et leur modification sont assurés par des méthodes comme les getters et les setters.

Exemple : `Employe`, `Personne`.

### 5.2. Héritage

La classe `Employe` hérite de la classe abstraite `Personne`.

Les classes `Enseignant` et `Administratif` héritent de `Employe` et ajoutent leurs propres attributs et comportements.

### 5.3. Classes abstraites

Deux classes abstraites sont utilisées :

- `Personne` : représente les informations communes à une personne et définit la méthode abstraite `getRole()`.
- `Employe` : représente les informations communes aux employés de l'établissement.

Ces classes servent de base aux classes concrètes.

### 5.4. Interfaces

Les interfaces définissent des contrats que les classes doivent respecter.

Exemples :
- Les interfaces DAO définissent les opérations d'accès aux données.
- `Actualisable` définit la méthode `actualiser()`, utilisée par plusieurs panneaux de l'interface graphique.

### 5.5. Polymorphisme

Le polymorphisme est utilisé à travers les références de type `Employe`, qui peuvent représenter des objets `Enseignant` ou `Administratif`.

Il est également utilisé avec les interfaces DAO : une même interface peut être associée à différentes implémentations, comme `EmployeDAOJdbc` et `EmployeDAOMemoire`.

### 5.6. Redéfinition des méthodes

Les classes `Enseignant` et `Administratif` redéfinissent notamment les méthodes `getRole()` et `toString()` à l'aide de `@Override`.

## 6. Structure du projet

```text
projetPOO/
│
├── src/
│   ├── controleur/
│   │   ├── AbsenceControleur.java
│   │   ├── AuthControleur.java
│   │   ├── Controleurs.java
│   │   ├── DocumentControleur.java
│   │   └── EmployeControleur.java
│   │
│   ├── dao/
│   │   ├── AbsenceDAO.java
│   │   ├── AbsenceDAOJdbc.java
│   │   ├── Connexion.java
│   │   ├── DocumentDAO.java
│   │   ├── DocumentDAOJdbc.java
│   │   ├── EmployeDAO.java
│   │   ├── EmployeDAOJdbc.java
│   │   └── EmployeDAOMemoire.java
│   │
│   ├── design/
│   │   ├── Actualisable.java
│   │   ├── Animation.java
│   │   ├── BoutonArrondi.java
│   │   ├── Icones.java
│   │   ├── PanelCarte.java
│   │   ├── PanelDegrade.java
│   │   └── Theme.java
│   │
│   ├── modele/
│   │   ├── Absence.java
│   │   ├── Administratif.java
│   │   ├── Document.java
│   │   ├── DocumentGenere.java
│   │   ├── Employe.java
│   │   ├── Enseignant.java
│   │   ├── Etablissement.java
│   │   ├── ModeleDocument.java
│   │   ├── Modeles.java
│   │   └── Personne.java
│   │
│   ├── ressources/
│   ├── images/
│   │
│   ├── vue/
│   │   ├── DialogAbsence.java
│   │   ├── FenetreConnexion.java
│   │   ├── FenetrePrincipale.java
│   │   ├── FeuilleDocument.java
│   │   ├── ImpressionDocument.java
│   │   ├── PanelAbsences.java
│   │   ├── PanelDocuments.java
│   │   └── PanelTableauBord.java
│   │
│   └── Main.java
│
├── lib/
└── .vscode/
```

### Rôle des dossiers

- `modele/` : classes métier et représentation des données.
- `vue/` : interfaces graphiques et affichage des documents.
- `controleur/` : coordination des actions de l'utilisateur.
- `dao/` : interfaces et implémentations d'accès aux données.
- `design/` : composants graphiques personnalisés, thèmes et actualisation des panneaux.
- `ressources/` et `images/` : ressources graphiques utilisées par l'application.
- `Main.java` : point d'entrée de l'application et initialisation des composants.

## 7. Connexion et lancement

L'application utilise une base de données MySQL locale.

Paramètres de connexion définis dans `dao/Connexion.java` :
- URL : `jdbc:mysql://localhost:3306/ecole`
- Utilisateur par défaut : `root`
- Mot de passe par défaut : vide.

Pour lancer l'application :

1. Installer et démarrer WampServer.
2. Créer et préparer la base de données `ecole` à partir du script SQL du projet.
3. Vérifier les paramètres de connexion dans `Connexion.java`.
4. Vérifier la présence du pilote JDBC MySQL dans le projet.
5. Compiler et exécuter `Main.java`.


