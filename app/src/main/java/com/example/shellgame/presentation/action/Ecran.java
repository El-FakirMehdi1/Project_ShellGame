package com.example.shellgame.presentation.action;

import android.app.Activity;
import android.view.View;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import com.example.shellgame.R;
import com.example.shellgame.model.Joueur;
import com.example.shellgame.model.StatutPartie;

final class Ecran {
    static void afficher(Activity activity, int xml) {
        activity.setContentView(xml);
        View racine = activity.findViewById(R.id.racine);
        ViewCompat.setOnApplyWindowInsetsListener(racine, (vue, insets) -> {
            androidx.core.graphics.Insets bords = insets.getInsets(WindowInsetsCompat.Type.systemBars()
                    | WindowInsetsCompat.Type.displayCutout() | WindowInsetsCompat.Type.ime());
            vue.setPadding(bords.left, bords.top, bords.right, bords.bottom);
            return insets;
        });
    }

    static String profil(Activity activity, Joueur joueur) {
        return activity.getString(R.string.profil, joueur.getNom(), joueur.getNiveauActuel(), joueur.getId());
    }

    static int libelle(StatutPartie statut) {
        switch (statut) {
            case GAGNEE: return R.string.victoire;
            case PERDUE: return R.string.defaite;
            case ABANDONNEE: return R.string.abandonnee;
            default: return R.string.melange;
        }
    }
}
