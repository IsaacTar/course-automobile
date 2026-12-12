package course.metier;

import course.modele.Course;
import course.modele.EtatCourse;
import course.modele.Participation;
import course.modele.Voiture;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Logique métier : une opération par fonctionnalité du menu (domaines D1 à D4).
 * Applique les règles qui concernent plusieurs classes à la fois.
 */
public class GestionCourses {

    // Recherche rapide par identifiant ; l'ordre d'ajout est conservé pour l'affichage.
    private final Map<String, Voiture> voitures = new LinkedHashMap<>();
    private Course course; // une seule course à la fois (0..1)
    private final MoteurSimulation moteur = new MoteurSimulation();

    // ------------------------------------------------------------ D1 – Gestion des voitures

    /**
     * Ajoute une voiture au parc (EF-01).
     *
     * @throws IllegalArgumentException identifiant déjà utilisé ou donnée invalide
     */
    public void ajouterVoiture(String id, String nom, String marque, double vitesse) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("L'identifiant ne peut pas être vide.");
        }
        if (rechercherVoiture(id) != null) {
            throw new IllegalArgumentException("L'identifiant " + id.trim() + " est déjà utilisé.");
        }
        Voiture v = new Voiture(id, nom, marque, vitesse);
        voitures.put(v.getId(), v);
    }

    /** @return les voitures, dans l'ordre d'ajout */
    public List<Voiture> listerVoitures() {
        return new ArrayList<>(voitures.values());
    }

    /** @return la voiture, ou null si aucune voiture n'a cet identifiant */
    public Voiture rechercherVoiture(String id) {
        return id == null ? null : voitures.get(id.trim());
    }

    /**
     * Modifie une voiture (EF-02).
     *
     * @throws IllegalArgumentException voiture inconnue ou donnée invalide
     * @throws IllegalStateException    voiture inscrite à une course non terminée
     */
    public void modifierVoiture(String id, String nom, String marque, double vitesse) {
        Voiture v = voitureExistante(id);
        verifierNonEngagee(v);
        v.modifier(nom, marque, vitesse);
    }

    /**
     * Supprime une voiture (EF-02).
     *
     * @throws IllegalArgumentException voiture inconnue
     * @throws IllegalStateException    voiture inscrite à une course non terminée
     */
    public void supprimerVoiture(String id) {
        Voiture v = voitureExistante(id);
        verifierNonEngagee(v);
        voitures.remove(v.getId());
    }

    /** @return vrai si la voiture est inscrite à une course non terminée */
    public boolean estEngagee(Voiture v) {
        return course != null && course.getEtat() != EtatCourse.TERMINEE && course.estInscrite(v);
    }

    // ------------------------------------------------------------ D2 – Configuration de course

    /**
     * Crée et configure la course (EF-03). Elle remplace la précédente et ses résultats,
     * seulement si toute la configuration est valide.
     *
     * @param idsVoitures identifiants des voitures participantes
     * @throws IllegalArgumentException donnée invalide, voiture inconnue, doublon ou moins de 2 voitures
     */
    public void configurerCourse(String id, String nom, double distance, List<String> idsVoitures) {
        List<Voiture> participants = new ArrayList<>();
        for (String idVoiture : idsVoitures) {
            participants.add(voitureExistante(idVoiture));
        }
        course = new Course(id, nom, distance, participants); // valide tout avant de remplacer
    }

    /** @return la course actuelle, ou null si aucune course n'a été créée */
    public Course getCourse() { return course; }

    // ------------------------------------------------------------ D3 – Simulation

    /**
     * Démarre la course (EF-04).
     *
     * @throws IllegalStateException aucune course, ou course déjà terminée
     */
    public void demarrerCourse() {
        if (course == null) {
            throw new IllegalStateException("Veuillez d'abord créer une course (option 6).");
        }
        course.demarrer();
    }

    /**
     * Joue un tour de la course en cours, grâce au moteur de simulation.
     *
     * @return les voitures arrivées pendant ce tour
     */
    public List<Participation> jouerTour() {
        if (course == null) {
            throw new IllegalStateException("Veuillez d'abord créer une course (option 6).");
        }
        return moteur.jouerTour(course);
    }

    /** @return vrai si la course actuelle est terminée */
    public boolean estCourseTerminee() {
        return course != null && course.getEtat() == EtatCourse.TERMINEE;
    }

    // ------------------------------------------------------------ D4 – Résultats

    /**
     * Classement de la dernière course (EF-05).
     *
     * @throws IllegalStateException si aucune course n'est terminée
     */
    public List<Participation> getResultats() {
        if (!estCourseTerminee()) {
            throw new IllegalStateException("Aucun résultat disponible.");
        }
        return course.getClassement();
    }

    // ------------------------------------------------------------ Règles internes

    private Voiture voitureExistante(String id) {
        Voiture v = rechercherVoiture(id);
        if (v == null) {
            throw new IllegalArgumentException("Aucune voiture avec l'identifiant " + id + ".");
        }
        return v;
    }

    /** Une voiture inscrite à une course non terminée ne peut être ni modifiée ni supprimée. */
    private void verifierNonEngagee(Voiture v) {
        if (estEngagee(v)) {
            throw new IllegalStateException("La voiture " + v.getId() + " est inscrite à la course « "
                    + course.getNom() + " », qui n'est pas terminée : modification et suppression interdites.");
        }
    }
}
