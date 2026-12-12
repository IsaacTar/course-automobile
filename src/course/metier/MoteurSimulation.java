package course.metier;

import course.modele.Course;
import course.modele.Participation;

import java.util.ArrayList;
import java.util.List;

/**
 * Le moteur de simulation (exercice 1) : un objet interne, pas un acteur.
 * Il fait progresser les voitures tour par tour et détecte les arrivées.
 * <p>
 * Version séquentielle de la partie 1 ; la partie 2 pourra le remplacer par
 * une version à threads sans toucher au reste du programme.
 */
public class MoteurSimulation {

    /**
     * Joue un tour : chaque voiture non arrivée avance de sa vitesse.
     * Si toutes les voitures sont arrivées, la course passe à l'état TERMINEE.
     *
     * @param course une course à l'état EN_COURS
     * @return les participations qui ont franchi la ligne pendant ce tour
     */
    public List<Participation> jouerTour(Course course) {
        int numTour = course.incrementerTour();
        List<Participation> arrivees = new ArrayList<>();
        for (Participation p : course.getParticipations()) {
            if (!p.estArrivee()) {
                p.avancer(course.getDistanceTotale(), numTour);
                if (p.estArrivee()) {
                    arrivees.add(p);
                }
            }
        }
        if (course.toutesArrivees()) {
            course.terminer();
        }
        return arrivees;
    }
}
