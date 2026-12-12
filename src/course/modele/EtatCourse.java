package course.modele;

/**
 * Les trois états d'une course, repris des scénarios 1 et 2 de l'exercice 1.
 */
public enum EtatCourse {
    /** Course configurée (au moins deux voitures) : elle peut démarrer. */
    PRETE,
    /** Simulation en cours : les voitures inscrites sont bloquées. */
    EN_COURS,
    /** Toutes les voitures sont arrivées : le classement est consultable. */
    TERMINEE
}
