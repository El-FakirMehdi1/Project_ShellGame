package com.example.shellgame.model;

import java.util.*;

public class Verre {
    private int num;

    private Partie partie;
    private final List<Tentative> tentatives = new ArrayList<>();
    private final List<Rotation> rotations = new ArrayList<>();

    public Verre() {
    }

    public Verre(Partie partie, int num) {
        setNum(num);
        setPartie(partie);
    }

    public Partie getPartie() {
        return partie;
    }

    public void setPartie(Partie partie) {
        Objects.requireNonNull(partie);
        if (this.partie == partie) return;
        if (this.partie != null || partie.getNiveau() != null || num < 1 || num > 5
                || num != partie.getVerres().size() + 1) {
            throw new IllegalArgumentException("Composition invalide");
        }
        this.partie = partie;
        partie.ajouterVerre(this);
    }

    public Partie getPartiePiece() {
        return partie != null && partie.getVerrePiece() == this ? partie : null;
    }

    public List<Tentative> getTentatives() {
        return Collections.unmodifiableList(tentatives);
    }

    public List<Rotation> getRotations() {
        return Collections.unmodifiableList(rotations);
    }

    void ajouterTentative(Tentative tentative) {
        tentatives.add(tentative);
    }

    void retirerTentative(Tentative tentative) {
        tentatives.remove(tentative);
    }

    void ajouterRotation(Rotation rotation) {
        rotations.add(rotation);
    }

    void retirerRotation(Rotation rotation) {
        rotations.remove(rotation);
    }

    public int getNum() {
        return num;
    }

    public void setNum(int num) {
        if (num < 1) {
            throw new IllegalArgumentException("Valeur invalide : num");
        }
        if (num > 5 || (partie != null && this.num != num)) {
            throw new IllegalArgumentException("Numéro de verre invalide ou déjà fixé");
        }
        this.num = num;
    }
}
