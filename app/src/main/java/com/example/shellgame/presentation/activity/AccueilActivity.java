package com.example.shellgame.presentation.activity;

import android.os.Bundle;
import com.example.shellgame.model.*;
import com.example.shellgame.presentation.action.*;

import android.content.Intent;
import java.util.List;

public final class AccueilActivity extends Controleur implements AccueilAction.Listener {
    private AccueilAction action;
    private List<Niveau> catalogue;
    private List<Joueur> joueurs;
    private long selection = -1;
    private boolean creation;

    @Override
    protected void onCreate(Bundle etat) {
        super.onCreate(etat);
        if (etat != null) selection = etat.getLong(JOUEUR);
        action = new AccueilAction(this, this);
    }

    @Override
    protected void onStart() {
        super.onStart();
        creation = false;
        executer(() -> {
            catalogue = service.niveaux();
            joueurs = service.joueurs();
        }, () -> action.afficher(joueurs, selection, this));
    }

    @Override
    public void creer(String nom) {
        if (creation) return;
        if (nom.trim().isEmpty()) {
            action.nomRequis();
            return;
        }
        creation = true;
        executer(() -> {
            Joueur nouveau = service.creerJoueur(nom);
            joueurs = service.joueurs();
            selection = nouveau.getId();
        }, () -> {
            creation = false;
            action.afficher(joueurs, selection, this);
        });
    }

    @Override
    public void selectionner(Joueur joueur) {
        selection = joueur.getId();
        action.progression(joueur, catalogue);
    }

    @Override
    public void jouer() {
        startActivity(new Intent(this, JeuActivity.class).putExtra(JOUEUR, selection));
    }

    @Override
    public void historique() {
        startActivity(new Intent(this, HistoriqueActivity.class).putExtra(JOUEUR, selection));
    }

    @Override
    protected void onSaveInstanceState(Bundle etat) {
        etat.putLong(JOUEUR, selection);
        super.onSaveInstanceState(etat);
    }
}
