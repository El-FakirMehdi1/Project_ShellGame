package com.example.shellgame.presentation.action;

import android.app.Activity;
import android.view.View;
import android.widget.*;
import com.example.shellgame.R;
import com.example.shellgame.model.*;
import java.util.List;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import java.util.ArrayList;

public final class JeuAction {
    public interface Listener {
        void choisir(Verre verre);
        void rejouer();
        void quitter();
        void finEchange();
    }

    private final Activity activity;
    private final Listener listener;
    private final LinearLayout plateau;
    private final TextView consigne;
    private final TextView info;
    private final TextView resultat;
    private final Button quitter;
    private final ProgressBar avance;
    private final ImageView embleme;
    private final List<View> cases = new ArrayList<>();
    private ValueAnimator animation;

    public JeuAction(Activity activity, Listener listener) {
        this.activity = activity;
        this.listener = listener;
        Ecran.afficher(activity, R.layout.activity_jeu);
        plateau = activity.findViewById(R.id.plateau);
        consigne = activity.findViewById(R.id.consigne);
        info = activity.findViewById(R.id.info);
        resultat = activity.findViewById(R.id.resultat);
        quitter = activity.findViewById(R.id.quitter);
        avance = activity.findViewById(R.id.avance);
        embleme = activity.findViewById(R.id.embleme);
        quitter.setOnClickListener(v -> listener.quitter());
        activity.findViewById(R.id.rejouer).setOnClickListener(v -> listener.rejouer());
        activity.findViewById(R.id.rejouer).setVisibility(View.GONE);
    }

    public void installer(Partie partie) {
        TextView profil = activity.findViewById(R.id.profil);
        profil.setText(activity.getString(R.string.progression, partie.getJoueur().getNom(),
                partie.getNiveau().getNiveau()));
        plateau.removeAllViews();
        embleme.setVisibility(View.GONE);
        avance.setVisibility(View.INVISIBLE);
        avance.setMax(partie.getNiveau().getNbrRotation() * 100);
        avance.setProgress(0);
        consigne.setTextColor(0xFFFFF3CF);
        cases.clear();
        for (int i = 0; i < partie.getVerres().size(); i++) {
            View caseJeu = activity.getLayoutInflater().inflate(R.layout.item_verre, plateau, false);
            caseJeu.setContentDescription(activity.getString(R.string.position, i + 1));
            caseJeu.setEnabled(false);
            TextView repere = caseJeu.findViewById(R.id.repere);
            repere.setText(String.valueOf(i + 1));
            plateau.addView(caseJeu);
            cases.add(caseJeu);
        }
        quitter.setText(R.string.abandon);
        resultat.setText("");
        activity.findViewById(R.id.rejouer).setVisibility(View.GONE);
        info.setText(R.string.souvenir);
    }

    private void montrer(Partie partie) {
        int index = partie.getVerres().indexOf(partie.getVerrePiece());
        View cible = cases.get(index);
        View piece = cible.findViewById(R.id.piece);
        piece.setVisibility(View.VISIBLE);
        piece.setScaleX(0.35f);
        piece.setScaleY(0.35f);
        piece.animate().scaleX(1).scaleY(1).setDuration(340)
                .setInterpolator(new android.view.animation.OvershootInterpolator()).start();
        float hauteur = activity.getResources().getDimension(R.dimen.piece);
        cible.findViewById(R.id.verre).animate().translationY(-hauteur).rotation(-6)
                .setDuration(285).setInterpolator(new android.view.animation.DecelerateInterpolator()).start();
        resultat.setText(activity.getString(R.string.revele, index + 1));
    }

    public void memoriser(Partie partie) {
        consigne.setText(R.string.memo);
        montrer(partie);
    }

    public void cacher() {
        for (View vue : cases) {
            View piece = vue.findViewById(R.id.piece);
            piece.animate().cancel();
            piece.setVisibility(View.INVISIBLE);
            vue.findViewById(R.id.verre).animate().translationY(0).rotation(0).setDuration(125).start();
        }
        resultat.setText("");
        consigne.setText(R.string.melange);
    }

    public void animer(int gauche, int droite, int ordre, Niveau niveau) {
        info.setText(activity.getString(R.string.compteur, ordre, niveau.getNbrRotation()));
        avance.setVisibility(View.VISIBLE);
        View a = cases.get(gauche);
        View b = cases.get(droite);
        float distance = b.getLeft() - a.getLeft();
        float hauteur = a.getHeight() * 0.26f;
        a.setTranslationZ(-1);
        b.setTranslationZ(1);
        animation = ValueAnimator.ofFloat(0f, 1f);
        animation.setDuration(niveau.getSpeed());
        animation.addUpdateListener(anim -> {
            float fraction = (float) anim.getAnimatedValue();
            float courbe = (float) Math.sin(Math.PI * fraction);
            float arc = courbe * hauteur;
            avance.setProgress((ordre - 1) * 100 + Math.round(fraction * 100));
            a.setScaleX(1 - courbe * 0.15f);
            a.setScaleY(a.getScaleX());
            b.setScaleX(1 + courbe * 0.08f);
            b.setScaleY(b.getScaleX());
            a.setRotation(6 * courbe);
            b.setRotation(-6 * courbe);
            a.setTranslationX(distance * fraction);
            b.setTranslationX(-distance * fraction);
            a.setTranslationY(-arc);
            b.setTranslationY(arc);
        });
        animation.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator fin) {
                // Les deux dessins sont identiques. Le modèle porte les nouvelles identités.
                a.setTranslationX(0);
                b.setTranslationX(0);
                a.setTranslationY(0);
                b.setTranslationY(0);
                a.setTranslationZ(0);
                b.setTranslationZ(0);
                listener.finEchange();
            }
        });
        animation.start();
    }

    public void arreter() {
        if (animation != null) {
            animation.removeAllListeners();
            animation.cancel();
        }
    }

    public void proposer(Partie partie, int restants) {
        avance.setVisibility(View.INVISIBLE);
        consigne.setText(R.string.choix);
        info.setText(activity.getString(R.string.essais, restants));
        for (int i = 0; i < cases.size(); i++) {
            Verre verre = partie.getVerres().get(i);
            View vue = cases.get(i);
            vue.setEnabled(true);
            View repere = vue.findViewById(R.id.repere);
            repere.setVisibility(View.VISIBLE);
            repere.setAlpha(0);
            repere.animate().alpha(1).setDuration(175).start();
            vue.setOnClickListener(v -> {
                bloquer();
                listener.choisir(verre);
            });
        }
    }

    private void bloquer() {
        for (View vue : cases) vue.setEnabled(false);
    }

    public void terminer(Partie partie, boolean dernier) {
        bloquer();
        avance.setVisibility(View.GONE);
        embleme.setVisibility(View.VISIBLE);
        embleme.setScaleX(0);
        embleme.setScaleY(0);
        embleme.animate().scaleX(1).scaleY(1).setDuration(440)
                .setInterpolator(new android.view.animation.OvershootInterpolator()).start();
        for (int i = 0; i < cases.size(); i++) {
            View vue = cases.get(i);
            Verre verre = partie.getVerres().get(i);
            View repere = vue.findViewById(R.id.repere);
            repere.setVisibility(View.VISIBLE);
            if (verre == partie.getVerrePiece()) {
                repere.setBackgroundResource(R.drawable.blason);
                ((TextView) repere).setTextColor(0xFF4D230B);
            } else if (!verre.getTentatives().isEmpty()) {
                vue.findViewById(R.id.verre).animate().alpha(0.65f).setDuration(250).start();
                repere.setBackgroundResource(R.drawable.icone_manque);
                ((TextView) repere).setText("");
            }
        }
        montrer(partie);
        consigne.setText(Ecran.libelle(partie.getStatus()));
        if (partie.getStatus() == StatutPartie.GAGNEE) {
            embleme.setImageResource(R.drawable.icone_trophee);
            consigne.setTextColor(0xFFFFDF84);
            info.setText(dernier ? activity.getString(R.string.fin)
                    : activity.getString(R.string.suite, partie.getJoueur().getNiveauActuel()));
        } else {
            embleme.setImageResource(R.drawable.icone_manque);
            consigne.setTextColor(0xFFFFBBB2);
            info.setText(activity.getString(R.string.niveau, partie.getNiveau().getNiveau()));
        }
        quitter.setText(R.string.retour);
        activity.findViewById(R.id.rejouer).setVisibility(View.VISIBLE);
    }
}
