package com.example.shellgame.persistence.sqlite;

import android.content.ContentValues;
import android.database.Cursor;
import com.example.shellgame.model.*;
import com.example.shellgame.persistence.dao.TentativeDao;
import com.example.shellgame.persistence.database.ShellGameDatabaseHelper;
import java.util.*;

public final class SQLiteTentativeDao extends BaseDao implements TentativeDao {
    public SQLiteTentativeDao(ShellGameDatabaseHelper helper) {
        super(helper);
    }

    @Override
    public long inserer(Tentative essai) {
        ContentValues valeurs = new ContentValues();
        valeurs.put("partie", essai.getVerre().getPartie().getId());
        valeurs.put("numero", essai.getNumero());
        valeurs.put("date", essai.getDate().getTime());
        valeurs.put("choix", essai.getVerre().getNum());
        return db().insertOrThrow("tentative", null, valeurs);
    }

    @Override
    public void charger(Partie partie) {
        try (Cursor c = db().rawQuery("SELECT id,numero,date,choix FROM tentative WHERE partie=? ORDER BY numero",
                cle(partie.getId()))) {
            while (c.moveToNext()) {
                for (Verre verre : partie.getVerres()) {
                    if (verre.getNum() == c.getInt(3)) {
                        Tentative essai = new Tentative(c.getInt(1), new Date(c.getLong(2)), verre);
                        essai.setId(c.getLong(0));
                    }
                }
            }
        }
    }
}
