package course.modele;

/**
 * Classe d'association entre {@link Course} et {@link Voiture} :
 * l'état d'une voiture dans une course (distance parcourue, tour d'arrivée).
 */
public class Participation {

    private final Voiture voiture;
    private double distanceParcourue;
    private int tourArrivee; // 0 = pas encore arrivée

    /** Crée la participation d'une voiture ; sa distance vaut zéro. */
    public Participation(Voiture v) {
        if (v == null) {
            throw new IllegalArgumentException("Une participation concerne une voiture.");
        }
        this.voiture = v;
        reinitialiser();
    }

    /** Remet la distance à zéro et efface le tour d'arrivée (au démarrage de la course). */
    public void reinitialiser() {
        distanceParcourue = 0;
        tourArrivee = 0;
    }

    /**
     * Fait avancer la voiture d'un tour : elle parcourt sa vitesse en km.
     * La distance est plafonnée à la distance totale ; une voiture arrivée ne bouge plus.
     *
     * @param distanceTotale distance de la course, en km
     * @param numTour        numéro du tour joué, mémorisé si la voiture arrive
     */
    public void avancer(double distanceTotale, int numTour) {
        if (estArrivee()) {
            return;
        }
        distanceParcourue = Math.min(distanceParcourue + voiture.getVitesse(), distanceTotale);
        if (distanceParcourue >= distanceTotale) {
            tourArrivee = numTour;
        }
    }

    /** @return vrai si la voiture a franchi la ligne d'arrivée */
    public boolean estArrivee() { return tourArrivee > 0; }

    /**
     * Temps d'arrivée théorique, en tours : distance totale ÷ vitesse.
     * Sert à départager les voitures arrivées au même tour.
     */
    public double tempsTheorique(double distanceTotale) {
        return distanceTotale / voiture.getVitesse();
    }

    public double getDistanceParcourue() { return distanceParcourue; }

    /** @return le tour d'arrivée, ou 0 si la voiture n'est pas arrivée */
    public int getTourArrivee() { return tourArrivee; }

    public Voiture getVoiture() { return voiture; }
}
