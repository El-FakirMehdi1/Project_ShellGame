package com.example.shellgame.presentation.activity;

import android.os.Bundle;
import com.example.shellgame.model.*;
import com.example.shellgame.presentation.action.*;

import java.util.List;

public final class HistoriqueActivity extends Controleur implements HistoriqueAction.Listener {
    private HistoriqueAction action;
    private List<Partie> parties;
    private Joueur joueur;

    @Override
    protected void onCreate(Bundle etat) {
        super.onCreate(etat);
        action = new HistoriqueAction(this, this);
    }

    @Override
    protected void onStart() {
        super.onStart();
        long id = getIntent().getLongExtra(JOUEUR, -1);
        executer(() -> {
            parties = service.historique(id);
            for (Joueur profil : service.joueurs()) {
                if (profil.getId() == id) joueur = profil;
            }
        }, () -> action.afficher(joueur, parties));
    }

    @Override
    public void retour() {
        finish();
    }
}
