package com.example.shellgame.persistence.sqlite;

import android.content.ContentValues;
import android.database.Cursor;
import com.example.shellgame.model.*;
import com.example.shellgame.persistence.dao.JoueurDao;
import com.example.shellgame.persistence.database.ShellGameDatabaseHelper;
import java.util.*;

public final class SQLiteJoueurDao extends BaseDao implements JoueurDao {
    public SQLiteJoueurDao(ShellGameDatabaseHelper helper) {
        super(helper);
    }

    @Override
    public long inserer(Joueur joueur) {
        ContentValues valeurs = new ContentValues();
        valeurs.put("nom", joueur.getNom());
        valeurs.put("niveau_actuel", joueur.getNiveauActuel());
        return db().insertOrThrow("joueur", null, valeurs);
    }

    @Override
    public void actualiser(Joueur joueur) {
        ContentValues valeurs = new ContentValues();
        valeurs.put("niveau_actuel", joueur.getNiveauActuel());
        if (db().update("joueur", valeurs, "id=?", cle(joueur.getId())) != 1) {
            throw new IllegalStateException("Joueur introuvable");
        }
    }

    private Joueur lire(Cursor c) {
        Joueur joueur = new Joueur(c.getString(1), c.getInt(2));
        joueur.setId(c.getLong(0));
        return joueur;
    }

    @Override
    public Joueur trouver(long id) {
        try (Cursor c = db().rawQuery("SELECT id,nom,niveau_actuel FROM joueur WHERE id=?", cle(id))) {
            if (!c.moveToFirst()) throw new IllegalArgumentException("Joueur inconnu");
            return lire(c);
        }
    }

    @Override
    public List<Joueur> tous() {
        List<Joueur> joueurs = new ArrayList<>();
        try (Cursor c = db().rawQuery("SELECT id,nom,niveau_actuel FROM joueur ORDER BY id DESC", null)) {
            while (c.moveToNext()) joueurs.add(lire(c));
        }
        return joueurs;
    }
}
