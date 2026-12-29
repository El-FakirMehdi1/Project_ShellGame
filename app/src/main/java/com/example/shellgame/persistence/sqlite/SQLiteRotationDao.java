package com.example.shellgame.persistence.sqlite;

import android.content.ContentValues;
import android.database.Cursor;
import com.example.shellgame.model.*;
import com.example.shellgame.persistence.dao.RotationDao;
import com.example.shellgame.persistence.database.ShellGameDatabaseHelper;
import java.util.*;

public final class SQLiteRotationDao extends BaseDao implements RotationDao {
    public SQLiteRotationDao(ShellGameDatabaseHelper helper) {
        super(helper);
    }

    @Override
    public void inserer(Rotation rotation) {
        Verre a = rotation.getVerres().get(0);
        ContentValues valeurs = new ContentValues();
        valeurs.put("partie", a.getPartie().getId());
        valeurs.put("ordre", rotation.getOrder());
        valeurs.put("a", a.getNum());
        valeurs.put("b", rotation.getVerres().get(1).getNum());
        db().insertOrThrow("rotation", null, valeurs);
    }

    @Override
    public void charger(Partie partie) {
        List<Verre> ordre = new ArrayList<>(partie.getVerres());
        try (Cursor c = db().rawQuery("SELECT ordre,a,b FROM rotation WHERE partie=? ORDER BY ordre",
                cle(partie.getId()))) {
            while (c.moveToNext()) {
                Verre a = partie.getVerres().get(c.getInt(1) - 1);
                Verre b = partie.getVerres().get(c.getInt(2) - 1);
                new Rotation(c.getInt(0), a, b);
                Collections.swap(ordre, ordre.indexOf(a), ordre.indexOf(b));
            }
        }
        partie.setVerres(ordre);
    }
}
