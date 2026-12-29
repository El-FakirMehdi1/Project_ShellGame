package com.example.shellgame.presentation.action;

import android.app.Activity;
import android.view.View;
import android.widget.*;
import com.example.shellgame.R;
import com.example.shellgame.model.*;
import java.util.List;

import java.text.DateFormat;

public final class HistoriqueAction {
    public interface Listener {
        void retour();
    }

    private final Activity activity;

    public HistoriqueAction(Activity activity, Listener listener) {
        this.activity = activity;
        Ecran.afficher(activity, R.layout.activity_historique);
        activity.findViewById(R.id.retour).setOnClickListener(v -> listener.retour());
    }

    public void afficher(Joueur joueur, List<Partie> historique) {
        TextView profil = activity.findViewById(R.id.profil);
        profil.setText(joueur.getNom());
        LinearLayout liste = activity.findViewById(R.id.liste);
        liste.removeAllViews();
        DateFormat format = DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT, java.util.Locale.FRANCE);
        int victoires = 0;
        for (Partie partie : historique) {
            if (partie.getStatus() == StatutPartie.GAGNEE) victoires++;
            View ligne = activity.getLayoutInflater().inflate(R.layout.item_partie, liste, false);
            TextView etat = ligne.findViewById(R.id.etat);
            ImageView sceau = ligne.findViewById(R.id.sceau);
            int libelle;
            switch (partie.getStatus()) {
                case GAGNEE:
                    libelle = R.string.gagne;
                    sceau.setImageResource(R.drawable.icone_trophee);
                    etat.setTextColor(0xFFFFDC87);
                    break;
                case PERDUE:
                    libelle = R.string.perdu;
                    sceau.setImageResource(R.drawable.icone_manque);
                    etat.setTextColor(0xFFFFB4AD);
                    break;
                default:
                    libelle = R.string.abandonnee;
                    sceau.setImageResource(R.drawable.icone_arret);
            }
            etat.setText(activity.getString(R.string.details, partie.getNiveau().getNiveau(),
                    activity.getString(libelle)));
            TextView date = ligne.findViewById(R.id.date);
            date.setText(format.format(partie.getDateDebut()));
            int liens = 0;
            int essais = 0;
            for (Verre verre : partie.getVerres()) {
                liens += verre.getRotations().size();
                essais += verre.getTentatives().size();
            }
            TextView stats = ligne.findViewById(R.id.stats);
            stats.setText(activity.getString(R.string.stats, liens / 2, essais));
            liste.addView(ligne);
        }
        TextView bilan = activity.findViewById(R.id.bilan);
        bilan.setText(historique.isEmpty() ? activity.getString(R.string.vide)
                : activity.getString(R.string.victoires, victoires, historique.size()));
    }
}
