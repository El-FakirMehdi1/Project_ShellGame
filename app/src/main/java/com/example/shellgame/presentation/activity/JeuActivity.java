package com.example.shellgame.presentation.activity;

import android.os.Bundle;
import com.example.shellgame.model.*;
import com.example.shellgame.presentation.action.*;

import android.os.Handler;
import android.os.Looper;
import java.util.ArrayList;
import java.util.List;

public final class JeuActivity extends Controleur implements JeuAction.Listener {
    // Conservée uniquement pendant une recréation de configuration, jamais sur disque.
    private static final class Session {
        Partie partie;
        boolean introduction = true;
        boolean dernierNiveau;
        int restants;
        int essais;
        int premier;
        int second;
        int ordre;
        boolean animationEnAttente;
    }

    private Session session;
    private JeuAction action;
    private final Handler horloge = new Handler(Looper.getMainLooper());
    private boolean attente;

    @Override
    protected void onCreate(Bundle etat) {
        super.onCreate(etat);
        action = new JeuAction(this, this);
        session = (Session) getLastCustomNonConfigurationInstance();
        if (session == null) {
            if (etat != null) {
                finish();
                return;
            }
            session = new Session();
        }
    }

    @Override
    protected void onStart() {
        super.onStart();
        if (isFinishing()) return;
        // Cette barrière attend aussi une éventuelle écriture de l'ancienne Activity.
        charger(session);
    }

    private void charger(Session cible) {
        long id = getIntent().getLongExtra(JOUEUR, -1);
        attente = true;
        executer(() -> {
            if (cible.partie == null) {
                cible.partie = service.demarrer(id);
                cible.dernierNiveau = cible.partie.getNiveau().getNiveau() == service.niveaux().size();
            }
            cible.restants = service.rotationsRestantes(cible.partie);
            cible.essais = service.tentativesRestantes(cible.partie);
        }, () -> {
            attente = false;
            action.installer(cible.partie);
            if (cible.introduction) {
                action.memoriser(cible.partie);
                horloge.postDelayed(() -> {
                    cible.introduction = false;
                    action.cacher();
                    avancer();
                }, 1800);
            } else {
                action.cacher();
                if (cible.animationEnAttente) {
                    horloge.postDelayed(() -> animer(), 150);
                } else {
                    avancer();
                }
            }
        });
    }

    private void avancer() {
        Partie partie = session.partie;
        if (partie.getStatus() != StatutPartie.EN_COURS) {
            action.terminer(partie, session.dernierNiveau);
        } else if (session.restants > 0) {
            Session cible = session;
            executer(() -> {
                List<Verre> avant = new ArrayList<>(partie.getVerres());
                Rotation rotation = service.echanger(partie);
                cible.premier = avant.indexOf(rotation.getVerres().get(0));
                cible.second = avant.indexOf(rotation.getVerres().get(1));
                cible.ordre = rotation.getOrder();
                cible.restants = service.rotationsRestantes(partie);
                cible.animationEnAttente = true;
            }, () -> animer());
        } else {
            action.proposer(partie, session.essais);
        }
    }

    private void animer() {
        action.animer(session.premier, session.second, session.ordre, session.partie.getNiveau());
    }

    @Override
    public void finEchange() {
        session.animationEnAttente = false;
        avancer();
    }

    @Override
    public void choisir(Verre verre) {
        Session cible = session;
        executer(() -> {
            service.choisir(cible.partie, verre);
            cible.essais = service.tentativesRestantes(cible.partie);
        }, () -> avancer());
    }

    @Override
    public void rejouer() {
        if (attente) return;
        session = new Session();
        charger(session);
    }

    @Override
    public void quitter() {
        finish();
    }

    @Override
    public Object onRetainCustomNonConfigurationInstance() {
        return session;
    }

    @Override
    protected void onStop() {
        horloge.removeCallbacksAndMessages(null);
        action.arreter();
        if (!isChangingConfigurations() && session != null) {
            Session ancienne = session;
            file.execute(() -> {
                if (ancienne.partie != null) {
                    try {
                        service.abandonner(ancienne.partie);
                    } catch (RuntimeException erreur) {
                        android.util.Log.e("ShellGame", "Abandon à récupérer au démarrage", erreur);
                    }
                }
            });
            session = null;
            finish();
        }
        super.onStop();
    }
}
