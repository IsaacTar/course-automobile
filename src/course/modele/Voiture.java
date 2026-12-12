package course.modele;

/**
 * Une voiture du parc : ses caractéristiques permanentes.
 * <p>
 * La distance parcourue n'est pas stockée ici : elle n'a de sens que pendant une course,
 * elle appartient donc à la {@link Participation}.
 */
public class Voiture {

    private final String id;
    private String nom;
    private String marque;
    private double vitesse; // en km par tour

    /**
     * Crée une voiture.
     *
     * @throws IllegalArgumentException si l'identifiant, le nom ou la marque est vide,
     *                                  ou si la vitesse est inférieure ou égale à zéro
     */
    public Voiture(String id, String nom, String marque, double vitesse) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("L'identifiant ne peut pas être vide.");
        }
        this.id = id.trim();
        modifier(nom, marque, vitesse);
    }

    /**
     * Modifie le nom, la marque et la vitesse, avec les mêmes contrôles qu'à la création.
     *
     * @throws IllegalArgumentException si une donnée est invalide
     */
    public void modifier(String nom, String marque, double vitesse) {
        if (nom == null || nom.isBlank()) {
            throw new IllegalArgumentException("Le nom ne peut pas être vide.");
        }
        if (marque == null || marque.isBlank()) {
            throw new IllegalArgumentException("La marque ne peut pas être vide.");
        }
        if (vitesse <= 0) {
            throw new IllegalArgumentException("La vitesse doit être strictement positive.");
        }
        this.nom = nom.trim();
        this.marque = marque.trim();
        this.vitesse = vitesse;
    }

    public String getId() { return id; }

    public String getNom() { return nom; }

    public String getMarque() { return marque; }

    /** @return la vitesse en km par tour */
    public double getVitesse() { return vitesse; }

    @Override
    public String toString() {
        return "[" + id + "] " + nom + " (" + marque + ") - " + vitesse + " km/tour";
    }
}
