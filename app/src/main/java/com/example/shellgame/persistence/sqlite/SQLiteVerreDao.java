package com.example.shellgame.persistence.sqlite;

import android.content.ContentValues;
import android.database.Cursor;
import com.example.shellgame.model.*;
import com.example.shellgame.persistence.dao.VerreDao;
import com.example.shellgame.persistence.database.ShellGameDatabaseHelper;
import java.util.*;

public final class SQLiteVerreDao extends BaseDao implements VerreDao {
    public SQLiteVerreDao(ShellGameDatabaseHelper helper) {
        super(helper);
    }

    @Override
    public void inserer(Verre verre) {
        ContentValues valeurs = new ContentValues();
        valeurs.put("partie", verre.getPartie().getId());
        valeurs.put("num", verre.getNum());
        db().insertOrThrow("verre", null, valeurs);
    }

    @Override
    public void chargerOrdre(Partie partie) {
        List<Verre> ordre = new ArrayList<>();
        try (Cursor c = db().rawQuery("SELECT num FROM verre WHERE partie=? ORDER BY num", cle(partie.getId()))) {
            while (c.moveToNext()) ordre.add(partie.getVerres().get(c.getInt(0) - 1));
        }
        partie.setVerres(ordre);
    }
}
