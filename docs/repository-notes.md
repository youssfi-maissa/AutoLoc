# Couche Repository

Les repositories sont regroupés dans `tn.esprit.autoloc.repository`. Ils relient Spring Data JPA aux neuf entités persistantes du package `tn.esprit.autoloc.entites` : `Agence`, `Client`, `Contrat`, `Employe`, `Equipement`, `Maintenance`, `Paiement`, `Reservation` et `Vehicule`.

Chaque interface étend `JpaRepository<TEntity, Long>`. `JpaRepository` hérite de `CrudRepository` : les méthodes `save()`, `findById()` et `deleteById()` sont donc disponibles, ainsi que les opérations de tri et de pagination. Les clés primaires de ces neuf entités sont toutes de type `Long`.

Au démarrage, le scan Spring Boot à partir du package `tn.esprit.autoloc` inclut le package `tn.esprit.autoloc.repository`. Spring Data JPA doit détecter neuf interfaces Repository.

Pour vérifier dans IntelliJ IDEA :

1. Configurer un JDK compatible avec Java 17 et les identifiants de la base MySQL (via `DB_URL`, `DB_USERNAME` et `DB_PASSWORD` ou `application.properties`).
2. Lancer `AutolocApplication` et vérifier dans les logs le message `Found 9 JPA repository interfaces`.
3. Installer SonarQube for IDE depuis les plugins IntelliJ IDEA, puis lancer l'analyse sur les fichiers du projet et traiter les anomalies signalées.
