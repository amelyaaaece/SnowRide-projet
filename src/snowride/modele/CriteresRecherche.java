package snowride.modele;

import java.util.HashSet;

/** Les préférences d'une recherche : niveau maximum, types exclus, critère à minimiser. */
public class CriteresRecherche {
    private NiveauPiste niveauMax = NiveauPiste.NOIRE;
    private HashSet<TypePiste> typesPisteExclus = new HashSet<TypePiste>();
    private HashSet<TypeRemontee> typesRemonteeExclus = new HashSet<TypeRemontee>();
    private Objectif objectif = Objectif.DUREE;
    /** Poids du score multicritère : score = a x durée + b x (1 si remontée). */
    private double poidsDuree = 1;
    private double poidsRemontee = 5;

    public CriteresRecherche() { }

    public CriteresRecherche(NiveauPiste niveauMax) { this.niveauMax = niveauMax; }

    /** @return vrai si l'usager a le droit d'emprunter ce tronçon (ouvert et compatible avec ses critères) */
    public boolean autorise(Troncon t) {
        if (!t.estOuvert()) {
            return false;
        }
        if (t instanceof Piste) {
            Piste p = (Piste) t;
            return p.getNiveau().estAuPlus(niveauMax) && !typesPisteExclus.contains(p.getType());
        }
        Remontee r = (Remontee) t;
        return !typesRemonteeExclus.contains(r.getType());
    }

    public NiveauPiste getNiveauMax() { return niveauMax; }
    public void setNiveauMax(NiveauPiste n) { niveauMax = n; }
    public void exclure(TypePiste t) { typesPisteExclus.add(t); }
    public void exclure(TypeRemontee t) { typesRemonteeExclus.add(t); }
    public HashSet<TypePiste> getTypesPisteExclus() { return typesPisteExclus; }
    public HashSet<TypeRemontee> getTypesRemonteeExclus() { return typesRemonteeExclus; }
    public Objectif getObjectif() { return objectif; }
    public void setObjectif(Objectif o) { objectif = o; }
    public double getPoidsDuree() { return poidsDuree; }
    public double getPoidsRemontee() { return poidsRemontee; }
    public void setPoidsMulticritere(double a, double b) { poidsDuree = a; poidsRemontee = b; }

    /** @return vrai si l'usager a restreint quelque chose (niveau ou types) */
    public boolean aDesRestrictions() {
        return niveauMax != NiveauPiste.NOIRE || !typesPisteExclus.isEmpty() || !typesRemonteeExclus.isEmpty();
    }
}
