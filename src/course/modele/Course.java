package course.modele;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * Une course : sa configuration (distance, participants), son état et son classement.
 * <p>
 * Une course est créée déjà configurée (état {@link EtatCourse#PRETE}) : le constructeur
 * refuse une distance invalide, moins de deux voitures ou une voiture en double
 * (scénario 1 de l'exercice 1).
 */
public class Course {

    /** Nombre minimum de voitures pour qu'une course existe. */
    public static final int MIN_PARTICIPANTS = 2;

    private final String id;
    private final String nom;
    private final double distanceTotale;
    private int nbTours;
    private EtatCourse etat;
    private final List<Participation> participations = new ArrayList<>();

    /**
     * Crée une course prête à démarrer.
     *
     * @throws IllegalArgumentException si une donnée est invalide, s'il y a moins de deux
     *                                  voitures ou si une voiture apparaît deux fois
     */
    public Course(String id, String nom, double distanceTotale, List<Voiture> voitures) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("L'identifiant de la course ne peut pas être vide.");
        }
        if (nom == null || nom.isBlank()) {
            throw new IllegalArgumentException("Le nom de la course ne peut pas être vide.");
        }
        if (distanceTotale <= 0) {
            throw new IllegalArgumentException("La distance doit être strictement positive.");
        }
        if (voitures == null || voitures.size() < MIN_PARTICIPANTS) {
            throw new IllegalArgumentException("Il faut au moins " + MIN_PARTICIPANTS + " voitures.");
        }
        this.id = id.trim();
        this.nom = nom.trim();
        this.distanceTotale = distanceTotale;
        for (Voiture v : voitures) {
            if (estInscrite(v)) {
                throw new IllegalArgumentException("La voiture " + v.getId() + " est sélectionnée deux fois.");
            }
            participations.add(new Participation(v));
        }
        this.etat = EtatCourse.PRETE;
    }

    /**
     * Démarre la course : remet les distances à zéro et passe à l'état EN_COURS.
     *
     * @throws IllegalStateException si la course n'est pas à l'état PRETE
     */
    public void demarrer() {
        if (etat == EtatCourse.TERMINEE) {
            throw new IllegalStateException("Cette course est déjà terminée : consultez les résultats"
                    + " (option 8) ou créez une nouvelle course (option 6).");
        }
        if (etat == EtatCourse.EN_COURS) {
            throw new IllegalStateException("Cette course est déjà en cours.");
        }
        for (Participation p : participations) {
            p.reinitialiser();
        }
        nbTours = 0;
        etat = EtatCourse.EN_COURS;
    }

    /**
     * Passe au tour suivant.
     *
     * @return le numéro du nouveau tour
     * @throws IllegalStateException si la course n'est pas en cours
     */
    public int incrementerTour() {
        if (etat != EtatCourse.EN_COURS) {
            throw new IllegalStateException("La course n'est pas en cours.");
        }
        nbTours++;
        return nbTours;
    }

    /** Passe la course à l'état TERMINEE (appelé quand toutes les voitures sont arrivées). */
    public void terminer() {
        etat = EtatCourse.TERMINEE;
    }

    /** @return vrai si cette voiture participe à la course */
    public boolean estInscrite(Voiture v) {
        for (Participation p : participations) {
            if (p.getVoiture() == v) {
                return true;
            }
        }
        return false;
    }

    /** @return vrai si toutes les voitures ont franchi la ligne d'arrivée */
    public boolean toutesArrivees() {
        for (Participation p : participations) {
            if (!p.estArrivee()) {
                return false;
            }
        }
        return true;
    }

    /**
     * Classement : tour d'arrivée croissant, puis temps théorique (distance ÷ vitesse)
     * croissant, puis identifiant de la voiture.
     *
     * @return une nouvelle liste triée (la liste interne n'est pas modifiée)
     */
    public List<Participation> getClassement() {
        List<Participation> classement = new ArrayList<>(participations);
        classement.sort(Comparator
                .comparingInt(Participation::getTourArrivee)
                .thenComparingDouble(p -> p.tempsTheorique(distanceTotale))
                .thenComparing(p -> p.getVoiture().getId()));
        return classement;
    }

    public EtatCourse getEtat() { return etat; }

    /** @return les participations, en lecture seule */
    public List<Participation> getParticipations() {
        return Collections.unmodifiableList(participations);
    }

    public String getId() { return id; }

    public String getNom() { return nom; }

    public double getDistanceTotale() { return distanceTotale; }

    public int getNbTours() { return nbTours; }
}
