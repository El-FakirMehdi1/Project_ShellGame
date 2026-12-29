package com.example.shellgame.presentation.action;

import android.app.Activity;
import android.view.View;
import android.widget.*;
import com.example.shellgame.R;
import com.example.shellgame.model.*;
import java.util.List;

import java.util.ArrayList;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;

public final class AccueilAction {
    public interface Listener {
        void creer(String nom);
        void selectionner(Joueur joueur);
        void jouer();
        void historique();
    }

    private final Activity activity;
    private final Spinner joueurs;
    private final EditText nom;
    private final LinearLayout niveaux;

    public AccueilAction(Activity activity, Listener listener) {
        this.activity = activity;
        Ecran.afficher(activity, R.layout.activity_accueil);
        View tasse = activity.findViewById(R.id.flottant);
        android.animation.ObjectAnimator vol = android.animation.ObjectAnimator.ofFloat(tasse,
                View.TRANSLATION_Y, 0, 7 * activity.getResources().getDisplayMetrics().density);
        vol.setDuration(1850);
        vol.setRepeatMode(android.animation.ValueAnimator.REVERSE);
        vol.setRepeatCount(android.animation.ValueAnimator.INFINITE);
        tasse.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
            @Override
            public void onViewAttachedToWindow(View v) {
                vol.start();
            }

            @Override
            public void onViewDetachedFromWindow(View v) {
                vol.cancel();
            }
        });
        joueurs = activity.findViewById(R.id.joueurs);
        nom = activity.findViewById(R.id.nom);
        nom.setOnEditorActionListener((champ, action, evenement) -> {
            if (action != EditorInfo.IME_ACTION_DONE) return false;
            listener.creer(nom.getText().toString());
            return true;
        });
        niveaux = activity.findViewById(R.id.niveaux);
        activity.findViewById(R.id.creer).setOnClickListener(v -> listener.creer(nom.getText().toString()));
        activity.findViewById(R.id.nouveau).setOnClickListener(v -> formulaire(true, true));
        activity.findViewById(R.id.annuler).setOnClickListener(v -> formulaire(false, true));
        activity.findViewById(R.id.jouer).setOnClickListener(v -> listener.jouer());
        activity.findViewById(R.id.historique).setOnClickListener(v -> listener.historique());
        formulaire(true, false);
    }

    private void formulaire(boolean ouvert, boolean profils) {
        if (!ouvert) {
            activity.getSystemService(InputMethodManager.class).hideSoftInputFromWindow(nom.getWindowToken(), 0);
            nom.clearFocus();
        }
        activity.findViewById(R.id.formulaire).setVisibility(ouvert ? View.VISIBLE : View.GONE);
        activity.findViewById(R.id.annuler).setVisibility(profils ? View.VISIBLE : View.GONE);
        for (int id : new int[]{R.id.selection, R.id.progression, R.id.jouer, R.id.historique}) {
            activity.findViewById(id).setVisibility(ouvert ? View.GONE : View.VISIBLE);
        }
    }

    public void afficher(List<Joueur> liste, long selection, Listener listener) {
        formulaire(liste.isEmpty(), !liste.isEmpty());
        if (liste.isEmpty()) return;
        nom.setText("");
        List<String> noms = new ArrayList<>();
        int index = 0;
        for (Joueur joueur : liste) {
            if (joueur.getId() == selection) index = noms.size();
            noms.add(Ecran.profil(activity, joueur));
        }
        joueurs.setOnItemSelectedListener(null);
        joueurs.setAdapter(new ArrayAdapter<>(activity, R.layout.item_joueur, noms));
        joueurs.setSelection(index);
        joueurs.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View vue, int position, long id) {
                listener.selectionner(liste.get(position));
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
        listener.selectionner(liste.get(index));
    }

    public void progression(Joueur joueur, List<Niveau> catalogue) {
        niveaux.removeAllViews();
        for (Niveau n : catalogue) {
            View etape = activity.getLayoutInflater().inflate(R.layout.item_niveau, niveaux, false);
            TextView caseNiveau = etape.findViewById(R.id.pastille);
            ImageView symbole = etape.findViewById(R.id.symbole);
            int numero = n.getNiveau();
            int etat = R.string.bloque;
            if (numero == joueur.getNiveauActuel()) {
                etat = R.string.actuel;
                caseNiveau.setText(String.valueOf(numero));
                caseNiveau.setBackgroundResource(R.drawable.blason);
                TextView position = activity.findViewById(R.id.niveau_actuel);
                position.setText(activity.getString(R.string.parcours, numero, catalogue.size()));
                caseNiveau.setTextColor(activity.getColor(R.color.black));
                TextView config = activity.findViewById(R.id.config);
                config.setText(activity.getString(R.string.config, n.getNbrVerre(), n.getNbrRotation(),
                        n.getSpeed(), n.getNbrTentative()));
            } else if (numero < joueur.getNiveauActuel()) {
                etat = R.string.acquis;
                caseNiveau.setBackgroundResource(R.drawable.menthe);
                symbole.setImageResource(R.drawable.icone_valide);
            } else {
                symbole.setImageResource(R.drawable.icone_cadenas);
            }
            etape.setContentDescription(activity.getString(R.string.niveau_case, numero, activity.getString(etat)));
            niveaux.addView(etape);
        }
    }

    public void nomRequis() {
        nom.setError(activity.getString(R.string.nom_requis));
    }
}
