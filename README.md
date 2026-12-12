# Course automobile – Partie 1 (Java 17)

Mini-projet transversal L3 MIAGE – Nour Achour, Isaac Tarbouriech.
Le code suit les diagrammes UML de l'exercice 2 et les exigences EF-01 à EF-06 de l'exercice 1.

## Organisation

```
src/course/
├── console/Menu.java              interface console + main
├── metier/GestionCourses.java     règles de gestion (une méthode par option du menu)
├── metier/MoteurSimulation.java   joue un tour de course
├── modele/Voiture.java
├── modele/Course.java             état PRETE / EN_COURS / TERMINEE, classement
├── modele/Participation.java      distance et tour d'arrivée d'une voiture dans une course
└── modele/EtatCourse.java
```

## Compiler

```
javac --release 17 -encoding UTF-8 -d bin $(find src -name "*.java")
```

Sous Windows (PowerShell) :

```
javac --release 17 -encoding UTF-8 -d bin (Get-ChildItem -Recurse src -Filter *.java).FullName
```

## Lancer

Menu interactif :

```
java -cp bin course.console.Menu
```

Mode automatique (aucune saisie, 4 voitures, course de 100 km) :

```
java -cp bin course.console.Menu --auto
```

Si les accents s'affichent mal : `java -Dstdout.encoding=UTF-8 -cp bin course.console.Menu`.

## Menu

1. Ajouter une voiture
2. Afficher les voitures
3. Rechercher une voiture
4. Modifier une voiture
5. Supprimer une voiture
6. Créer et configurer une course
7. Démarrer une course
8. Consulter les résultats
0. Quitter
