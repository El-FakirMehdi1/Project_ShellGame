package com.example.shellgame.model;

import java.util.*;

public class Partie {
    private Long id;
    private StatutPartie status = StatutPartie.EN_COURS;
    private Date dateDebut;

    private Joueur joueur;
    private Niveau niveau;
    private final List<Verre> verres = new ArrayList<>();
    private Verre verrePiece;

    public Partie() {
    }

    public Partie(Joueur joueur, Niveau niveau, Date debut, int numPiece) {
        Objects.requireNonNull(joueur);
        setDateDebut(debut);
        if (numPiece < 1 || numPiece > niveau.getNbrVerre()) {
            throw new IllegalArgumentException("Cible hors partie");
        }
        setNiveau(niveau);
        setVerrePiece(verres.get(numPiece - 1));
        setJoueur(joueur);
    }

    public Joueur getJoueur() {
        return joueur;
    }

    public void setJoueur(Joueur joueur) {
        Objects.requireNonNull(joueur);
        if (this.joueur == joueur) return;
        if (this.joueur != null) this.joueur.retirerPartie(this);
        this.joueur = joueur;
        joueur.ajouterPartie(this);
    }

    public Niveau getNiveau() {
        return niveau;
    }

    public void setNiveau(Niveau niveau) {
        Objects.requireNonNull(niveau);
        if (this.niveau == niveau) return;
        if (niveau.getNbrVerre() < 2 || verres.size() > niveau.getNbrVerre()
                || (this.niveau != null && niveau.getNbrVerre() != verres.size())) {
            throw new IllegalArgumentException("Nombre de verres incompatible");
        }
        while (verres.size() < niveau.getNbrVerre()) {
            new Verre(this, verres.size() + 1);
        }
        if (this.niveau != null) this.niveau.retirerPartie(this);
        this.niveau = niveau;
        niveau.ajouterPartie(this);
    }

    void ajouterVerre(Verre verre) {
        verres.add(verre);
    }

    public List<Verre> getVerres() {
        return Collections.unmodifiableList(verres);
    }

    // La composition est fixe. Seule la permutation des positions est autorisée.
    public void setVerres(List<Verre> ordre) {
        List<Verre> copie = new ArrayList<>(ordre);
        if (copie.size() < 2 || copie.size() > 5 || copie.size() != verres.size()
                || !copie.containsAll(verres)) {
            throw new IllegalArgumentException("Permutation invalide");
        }
        verres.clear();
        verres.addAll(copie);
    }

    public Verre getVerrePiece() {
        return verrePiece;
    }

    public void setVerrePiece(Verre cible) {
        if (!verres.contains(cible)) {
            throw new IllegalArgumentException("Cible hors partie");
        }
        verrePiece = cible;
    }

    public void valider() {
        if (joueur == null || niveau == null || dateDebut == null || status == null
                || verres.size() != niveau.getNbrVerre() || !verres.contains(verrePiece)) {
            throw new IllegalStateException("Partie incomplète");
        }
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public StatutPartie getStatus() {
        return status;
    }

    public void setStatus(StatutPartie status) {
        this.status = Objects.requireNonNull(status);
    }

    public Date getDateDebut() {
        return dateDebut == null ? null : new Date(dateDebut.getTime());
    }

    public void setDateDebut(Date dateDebut) {
        this.dateDebut = new Date(dateDebut.getTime());
    }
}
