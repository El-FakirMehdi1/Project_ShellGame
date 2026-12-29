package com.example.shellgame.model;

import java.util.*;

public class Joueur {
    private Long id;
    private String nom;
    private int niveauActuel;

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

    public Joueur() {
    }

    public Joueur(String nom, int niveauActuel) {
        setNom(nom);
        setNiveauActuel(niveauActuel);
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = Objects.requireNonNull(nom);
    }

    public int getNiveauActuel() {
        return niveauActuel;
    }

    public void setNiveauActuel(int niveauActuel) {
        if (niveauActuel < 1 || niveauActuel > 5) {
            throw new IllegalArgumentException("Valeur invalide : niveauActuel");
        }
        this.niveauActuel = niveauActuel;
    }
}
