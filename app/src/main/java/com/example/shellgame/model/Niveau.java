package com.example.shellgame.model;

import java.util.*;

public class Niveau {
    private int niveau;
    private int nbrVerre;
    private int speed;
    private int nbrRotation;
    private int nbrTentative;

    private final List<Partie> parties = new ArrayList<>();

    public List<Partie> getParties() {
        return Collections.unmodifiableList(parties);
    }

    void ajouterPartie(Partie partie) {
        parties.add(partie);
    }

    void retirerPartie(Partie partie) {
        parties.remove(partie);
    }

    public Niveau() {
    }

    public Niveau(int niveau, int nbrVerre, int speed, int nbrRotation, int nbrTentative) {
        setNiveau(niveau);
        setNbrVerre(nbrVerre);
        setSpeed(speed);
        setNbrRotation(nbrRotation);
        setNbrTentative(nbrTentative);
    }

    public int getNiveau() {
        return niveau;
    }

    public void setNiveau(int niveau) {
        if (niveau < 1 || niveau > 5) {
            throw new IllegalArgumentException("Valeur invalide : niveau");
        }
        this.niveau = niveau;
    }

    public int getNbrVerre() {
        return nbrVerre;
    }

    public void setNbrVerre(int nbrVerre) {
        if (nbrVerre < 2 || nbrVerre > 5) {
            throw new IllegalArgumentException("Valeur invalide : nbrVerre");
        }
        if (!parties.isEmpty() && this.nbrVerre != nbrVerre) {
            throw new IllegalStateException("Des parties utilisent déjà ce nombre de verres");
        }
        this.nbrVerre = nbrVerre;
    }

    public int getSpeed() {
        return speed;
    }

    public void setSpeed(int speed) {
        if (speed < 1) {
            throw new IllegalArgumentException("Valeur invalide : speed");
        }
        this.speed = speed;
    }

    public int getNbrRotation() {
        return nbrRotation;
    }

    public void setNbrRotation(int nbrRotation) {
        if (nbrRotation < 0) {
            throw new IllegalArgumentException("Valeur invalide : nbrRotation");
        }
        this.nbrRotation = nbrRotation;
    }

    public int getNbrTentative() {
        return nbrTentative;
    }

    public void setNbrTentative(int nbrTentative) {
        if (nbrTentative < 1) {
            throw new IllegalArgumentException("Valeur invalide : nbrTentative");
        }
        this.nbrTentative = nbrTentative;
    }
}
