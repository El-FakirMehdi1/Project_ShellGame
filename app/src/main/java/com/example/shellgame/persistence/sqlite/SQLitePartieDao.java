package com.example.shellgame.persistence.sqlite;

import android.content.ContentValues;
import android.database.Cursor;
import com.example.shellgame.model.*;
import com.example.shellgame.persistence.dao.PartieDao;
import com.example.shellgame.persistence.database.ShellGameDatabaseHelper;
import java.util.*;

public final class SQLitePartieDao extends BaseDao implements PartieDao {
    public SQLitePartieDao(ShellGameDatabaseHelper helper) {
        super(helper);
    }

    @Override
    public long inserer(Partie partie) {
        partie.valider();
        ContentValues valeurs = new ContentValues();
        valeurs.put("joueur", partie.getJoueur().getId());
        valeurs.put("niveau", partie.getNiveau().getNiveau());
        valeurs.put("date_debut", partie.getDateDebut().getTime());
        valeurs.put("status", partie.getStatus().name());
        valeurs.put("verre_piece", partie.getVerrePiece().getNum());
        return db().insertOrThrow("partie", null, valeurs);
    }

    @Override
    public void cloturer(Partie partie) {
        ContentValues valeurs = new ContentValues();
        valeurs.put("status", partie.getStatus().name());
        if (db().update("partie", valeurs, "id=? AND status='EN_COURS'", cle(partie.getId())) != 1) {
            throw new IllegalStateException("Partie absente ou terminée");
        }
    }

    @Override
    public void abandonnerEnCours() {
        db().execSQL("UPDATE partie SET status='ABANDONNEE' WHERE status='EN_COURS'");
    }

    @Override
    public List<Partie> historique(Joueur joueur) {
        List<Partie> resultat = new ArrayList<>();
        try (Cursor c = db().rawQuery("SELECT niveau,nbr_verre,speed,nbr_rotation,nbr_tentative,"
                + "id,date_debut,verre_piece,status FROM partie JOIN niveau USING(niveau) "
                + "WHERE joueur=? AND status<>'EN_COURS' ORDER BY date_debut DESC,id DESC", cle(joueur.getId()))) {
            while (c.moveToNext()) {
                Partie partie = new Partie(joueur, SQLiteNiveauDao.lire(c), new Date(c.getLong(6)), c.getInt(7));
                partie.setId(c.getLong(5));
                partie.setStatus(StatutPartie.valueOf(c.getString(8)));
                resultat.add(partie);
            }
        }
        return resultat;
    }
}
