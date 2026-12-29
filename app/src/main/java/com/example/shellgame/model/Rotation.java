package com.example.shellgame.model;

import java.util.*;

public class Rotation {
    private int order;

    private List<Verre> verres = Collections.emptyList();

    public Rotation() {
    }

    public Rotation(int order, Verre premier, Verre second) {
        setOrder(order);
        setVerres(Arrays.asList(premier, second));
    }

    public List<Verre> getVerres() {
        return verres;
    }

    public void setVerres(List<Verre> choix) {
        if (order < 1) throw new IllegalStateException("Ordre requis");
        if (choix.size() != 2 || choix.get(0) == choix.get(1)
                || choix.get(0).getPartie() != choix.get(1).getPartie()) {
            throw new IllegalArgumentException("Deux verres distincts de la même partie requis");
        }
        verifierOrdre(choix.get(0).getPartie(), order);
        List<Verre> copie = new ArrayList<>(choix);
        for (Verre ancien : verres) {
            ancien.retirerRotation(this);
        }
        verres = Collections.unmodifiableList(copie);
        for (Verre verre : verres) {
            verre.ajouterRotation(this);
        }
    }

    private void verifierOrdre(Partie partie, int valeur) {
        partie.valider();
        for (Verre verre : partie.getVerres()) {
            for (Rotation autre : verre.getRotations()) {
                if (autre != this && autre.order == valeur) {
                    throw new IllegalArgumentException("Ordre déjà utilisé dans la partie");
                }
            }
        }
    }

    public int getOrder() {
        return order;
    }

    public void setOrder(int order) {
        if (order < 1) {
            throw new IllegalArgumentException("Valeur invalide : order");
        }
        if (!verres.isEmpty()) verifierOrdre(verres.get(0).getPartie(), order);
        this.order = order;
    }
}
