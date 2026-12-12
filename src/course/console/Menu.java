package course.console;

import course.metier.GestionCourses;
import course.modele.Course;
import course.modele.Participation;
import course.modele.Voiture;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;

/**
 * Interface console : affiche le menu, lit les saisies de façon sûre et affiche les résultats.
 * Elle ne contient aucune règle métier : elle appelle {@link GestionCourses}.
 * <p>
 * Lancement : {@code java -cp bin course.console.Menu} (menu)
 * ou {@code java -cp bin course.console.Menu --auto} (mode automatique, sans saisie).
 */
public class Menu {

    private final GestionCourses gestion;
    private final Scanner scanner;

    /** Crée l'interface console reliée à la logique métier. */
    public Menu(GestionCourses gestion) {
        this.gestion = gestion;
        this.scanner = new Scanner(System.in);
    }

    /** Point d'entrée : menu interactif, ou mode automatique avec l'argument --auto. */
    public static void main(String[] args) {
        Menu menu = new Menu(new GestionCourses());
        if (args.length > 0 && args[0].equals("--auto")) {
            menu.lancerModeAutomatique();
        } else {
            menu.lancer();
        }
    }

    // ======================================================================== Menu principal

    /** Affiche le menu et traite les choix jusqu'à « 0. Quitter ». */
    public void lancer() {
        int choix;
        do {
            afficherMenu();
            choix = lireEntier("Votre choix : ");
            switch (choix) {
                case 1: ajouterVoiture(); break;
                case 2: afficherVoitures(); break;
                case 3: rechercherVoiture(); break;
                case 4: modifierVoiture(); break;
                case 5: supprimerVoiture(); break;
                case 6: creerEtConfigurerCourse(); break;
                case 7: demarrerCourse(); break;
                case 8: afficherResultats(); break;
                case 0: System.out.println("Au revoir !"); break;
                default: System.out.println("Erreur : choix invalide. Tapez un nombre entre 0 et 8.");
            }
        } while (choix != 0);
    }

    private void afficherMenu() {
        System.out.println();
        System.out.println("=========================================");
        System.out.println("     GESTION DE COURSES AUTOMOBILES");
        System.out.println("=========================================");
        System.out.println("1. Ajouter une voiture");
        System.out.println("2. Afficher les voitures");
        System.out.println("3. Rechercher une voiture");
        System.out.println("4. Modifier une voiture");
        System.out.println("5. Supprimer une voiture");
        System.out.println("6. Créer et configurer une course");
        System.out.println("7. Démarrer une course");
        System.out.println("8. Consulter les résultats");
        System.out.println("0. Quitter");
        System.out.println("=========================================");
    }

    // ======================================================================== D1 – Voitures

    private void ajouterVoiture() {
        System.out.println("--- Ajouter une voiture ---");
        String id = lireTexte("Identifiant : ");
        if (gestion.rechercherVoiture(id) != null) {
            System.out.println("Erreur : l'identifiant " + id + " est déjà utilisé.");
            return;
        }
        String nom = lireTexte("Nom : ");
        String marque = lireTexte("Marque : ");
        double vitesse = lireReelPositif("Vitesse (km/tour) : ");
        try {
            gestion.ajouterVoiture(id, nom, marque, vitesse);
            System.out.println("Voiture " + id + " ajoutée avec succès.");
        } catch (IllegalArgumentException e) {
            System.out.println("Erreur : " + e.getMessage());
        }
    }

    private void afficherVoitures() {
        List<Voiture> liste = gestion.listerVoitures();
        if (liste.isEmpty()) {
            System.out.println("Aucune voiture enregistrée.");
            return;
        }
        System.out.println("--- " + liste.size() + " voiture(s) enregistrée(s) ---");
        for (Voiture v : liste) {
            System.out.println(decrire(v) + (gestion.estEngagee(v) ? "   (inscrite à la course actuelle)" : ""));
        }
    }

    private void rechercherVoiture() {
        String id = lireTexte("Identifiant recherché : ");
        Voiture v = gestion.rechercherVoiture(id);
        if (v == null) {
            System.out.println("Aucune voiture avec l'identifiant " + id + ".");
        } else {
            System.out.println("Voiture trouvée : " + decrire(v));
        }
    }

    private void modifierVoiture() {
        String id = lireTexte("Identifiant de la voiture à modifier : ");
        Voiture v = gestion.rechercherVoiture(id);
        if (v == null) {
            System.out.println("Erreur : aucune voiture avec l'identifiant " + id + ".");
            return;
        }
        if (gestion.estEngagee(v)) {
            System.out.println("Erreur : la voiture " + id
                    + " est inscrite à une course non terminée. Modification interdite.");
            return;
        }
        System.out.println("Actuellement : " + decrire(v) + "   (laisser vide pour garder la valeur)");
        String nom = lireTexteOuDefaut("Nouveau nom : ", v.getNom());
        String marque = lireTexteOuDefaut("Nouvelle marque : ", v.getMarque());
        double vitesse = lireReelPositifOuDefaut("Nouvelle vitesse (km/tour) : ", v.getVitesse());
        try {
            gestion.modifierVoiture(id, nom, marque, vitesse);
            System.out.println("Voiture modifiée : " + decrire(v));
        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println("Erreur : " + e.getMessage());
        }
    }

    private void supprimerVoiture() {
        String id = lireTexte("Identifiant de la voiture à supprimer : ");
        try {
            gestion.supprimerVoiture(id);
            System.out.println("Voiture " + id + " supprimée.");
        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println("Erreur : " + e.getMessage());
        }
    }

    // ======================================================================== D2 – Course (scénario 1)

    private void creerEtConfigurerCourse() {
        System.out.println("--- Créer et configurer une course ---");
        if (gestion.listerVoitures().size() < Course.MIN_PARTICIPANTS) {
            System.out.println("Erreur : il faut au moins " + Course.MIN_PARTICIPANTS
                    + " voitures enregistrées pour configurer une course (option 1).");
            return;
        }
        if (gestion.getCourse() != null) { // E5
            System.out.println("Information : la nouvelle course remplacera la course « "
                    + gestion.getCourse().getNom() + " » et ses résultats.");
        }
        String id = lireTexte("Identifiant de la course : ");
        String nom = lireTexte("Nom de la course : ");
        double distance = lireReelPositif("Distance totale (km) : "); // E1

        afficherVoitures();
        System.out.println("Sélectionnez les participants un par un (laisser vide pour valider).");
        List<String> selection = new ArrayList<>();
        while (true) {
            String idVoiture = lireLigne("Identifiant de la voiture : ").trim();
            if (idVoiture.isEmpty()) {
                if (selection.size() >= Course.MIN_PARTICIPANTS) {
                    break;
                }
                System.out.println("Erreur : configuration refusée, il faut au moins " // E4
                        + Course.MIN_PARTICIPANTS + " voitures (actuellement " + selection.size()
                        + "). Complétez la sélection.");
            } else if (gestion.rechercherVoiture(idVoiture) == null) {
                System.out.println("Erreur : aucune voiture avec l'identifiant " + idVoiture + "."); // E3
            } else if (selection.contains(gestion.rechercherVoiture(idVoiture).getId())) {
                System.out.println("Erreur : la voiture " + idVoiture + " est déjà sélectionnée."); // E2
            } else {
                selection.add(gestion.rechercherVoiture(idVoiture).getId());
                System.out.println("Voiture " + idVoiture + " sélectionnée (" + selection.size() + ").");
            }
        }
        try {
            gestion.configurerCourse(id, nom, distance, selection);
        } catch (IllegalArgumentException e) {
            System.out.println("Erreur : " + e.getMessage() + " La course n'a pas été créée.");
            return;
        }
        afficherCourse();
        System.out.println("La course est prête.");
    }

    private void afficherCourse() {
        Course c = gestion.getCourse();
        System.out.println("--- Course " + c.getId() + " : " + c.getNom() + " ---");
        System.out.println("Distance : " + km(c.getDistanceTotale()) + " km");
        System.out.println("Participants (" + c.getParticipations().size() + ") :");
        for (Participation p : c.getParticipations()) {
            System.out.println("  " + decrire(p.getVoiture()));
        }
    }

    // ======================================================================== D3 – Simulation (scénario 2)

    private void demarrerCourse() {
        try {
            gestion.demarrerCourse();
        } catch (IllegalStateException e) {
            System.out.println("Erreur : " + e.getMessage());
            return;
        }
        simuler();
    }

    /** Fait tourner la course jusqu'à l'arrivée de toutes les voitures, puis affiche le classement. */
    private void simuler() {
        System.out.println();
        System.out.println("=============== DÉPART ===============");
        afficherCourse();
        while (!gestion.estCourseTerminee()) {
            List<Participation> arrivees = gestion.jouerTour();
            afficherProgression(arrivees);
        }
        afficherResultats();
    }

    private void afficherProgression(List<Participation> arrivees) {
        Course c = gestion.getCourse();
        System.out.println("--- Tour " + c.getNbTours() + " ---");
        for (Participation p : c.getParticipations()) {
            System.out.println("[" + p.getVoiture().getNom() + "] "
                    + km(p.getDistanceParcourue()) + " / " + km(c.getDistanceTotale()) + " km");
        }
        for (Participation p : arrivees) {
            System.out.println(p.getVoiture().getNom() + " franchit la ligne d'arrivée !");
        }
    }

    // ======================================================================== D4 – Résultats

    private void afficherResultats() {
        List<Participation> classement;
        try {
            classement = gestion.getResultats();
        } catch (IllegalStateException e) {
            System.out.println("Erreur : " + e.getMessage()); // E4 du scénario 2
            return;
        }
        Course c = gestion.getCourse();
        System.out.println("============== CLASSEMENT ==============");
        System.out.println("Course : " + c.getNom() + " (" + km(c.getDistanceTotale()) + " km)");
        int rang = 1;
        for (Participation p : classement) {
            System.out.println(rang + ". " + p.getVoiture().getNom() + " [" + p.getVoiture().getId() + "]"
                    + " - distance finale " + km(p.getDistanceParcourue()) + " km"
                    + " - terminée en " + p.getTourArrivee() + " tour(s)");
            rang++;
        }
        Voiture gagnant = classement.get(0).getVoiture();
        System.out.println("Gagnant : " + gagnant.getNom() + " [" + gagnant.getId() + "]");
        System.out.println("Nombre total de tours de la simulation : " + c.getNbTours());
        System.out.println("========================================");
    }

    // ======================================================================== Lanceur automatique

    /**
     * Mode automatique, sans saisie : jeu de voitures et course prédéfinis.
     * Réutilisé par le pipeline Jenkins et le conteneur Docker en partie 3.
     */
    public void lancerModeAutomatique() {
        System.out.println("Mode automatique : jeu de voitures et course prédéfinis.");
        gestion.ajouterVoiture("F1", "Ferrari", "Ferrari", 30);
        gestion.ajouterVoiture("B1", "BMW", "BMW", 26);
        gestion.ajouterVoiture("R1", "Renault", "Renault", 15);
        gestion.ajouterVoiture("A1", "Alpine", "Alpine", 30);
        gestion.configurerCourse("C1", "Grand Prix automatique", 100, List.of("F1", "B1", "R1", "A1"));
        gestion.demarrerCourse();
        simuler();
    }

    // ======================================================================== Saisies sûres (EF-06)

    /** Lit une ligne ; si l'entrée est fermée, quitte proprement. */
    private String lireLigne(String message) {
        System.out.print(message);
        if (!scanner.hasNextLine()) {
            System.out.println();
            System.out.println("Fin de la saisie. Au revoir !");
            System.exit(0);
        }
        return scanner.nextLine();
    }

    private String lireTexte(String message) {
        while (true) {
            String s = lireLigne(message).trim();
            if (!s.isEmpty()) {
                return s;
            }
            System.out.println("Erreur : ce champ ne peut pas être vide.");
        }
    }

    private String lireTexteOuDefaut(String message, String defaut) {
        String s = lireLigne(message).trim();
        return s.isEmpty() ? defaut : s;
    }

    private int lireEntier(String message) {
        while (true) {
            String s = lireLigne(message).trim();
            try {
                return Integer.parseInt(s);
            } catch (NumberFormatException e) {
                System.out.println("Erreur : « " + s + " » n'est pas un nombre entier. Recommencez.");
            }
        }
    }

    /** Redemande tant que la saisie n'est pas un nombre strictement positif. */
    private double lireReelPositif(String message) {
        while (true) {
            Double d = convertirReelPositif(lireLigne(message).trim());
            if (d != null) {
                return d;
            }
        }
    }

    private double lireReelPositifOuDefaut(String message, double defaut) {
        while (true) {
            String s = lireLigne(message).trim();
            if (s.isEmpty()) {
                return defaut;
            }
            Double d = convertirReelPositif(s);
            if (d != null) {
                return d;
            }
        }
    }

    /** Accepte « 12.5 » ou « 12,5 » ; affiche l'erreur et renvoie null si la saisie est invalide. */
    private static Double convertirReelPositif(String s) {
        double d;
        try {
            d = Double.parseDouble(s.replace(',', '.'));
        } catch (NumberFormatException e) {
            System.out.println("Erreur : « " + s + " » n'est pas un nombre. Recommencez.");
            return null;
        }
        if (Double.isNaN(d) || Double.isInfinite(d) || d <= 0) {
            System.out.println("Erreur : la valeur doit être strictement positive. Recommencez.");
            return null;
        }
        return d;
    }

    // ======================================================================== Affichage

    private static String decrire(Voiture v) {
        return "[" + v.getId() + "] " + v.getNom() + " (" + v.getMarque() + ") - "
                + km(v.getVitesse()) + " km/tour";
    }

    /** 100.0 s'affiche « 100 » ; 12.5 s'affiche « 12.5 ». */
    private static String km(double d) {
        if (d == Math.rint(d)) {
            return String.valueOf((long) d);
        }
        return String.format(Locale.ROOT, "%.2f", d).replaceAll("0+$", "").replaceAll("\\.$", "");
    }
}
