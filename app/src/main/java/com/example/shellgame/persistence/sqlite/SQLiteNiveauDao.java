package com.example.shellgame.persistence.sqlite;

import android.content.ContentValues;
import android.database.Cursor;
import com.example.shellgame.model.*;
import com.example.shellgame.persistence.dao.NiveauDao;
import com.example.shellgame.persistence.database.ShellGameDatabaseHelper;
import java.util.*;

public final class SQLiteNiveauDao extends BaseDao implements NiveauDao {
    public SQLiteNiveauDao(ShellGameDatabaseHelper helper) {
        super(helper);
    }

    static Niveau lire(Cursor c) {
        return new Niveau(c.getInt(0), c.getInt(1), c.getInt(2), c.getInt(3), c.getInt(4));
    }

    @Override
    public List<Niveau> tous() {
        List<Niveau> niveaux = new ArrayList<>();
        try (Cursor c = db().rawQuery("SELECT niveau,nbr_verre,speed,nbr_rotation,nbr_tentative "
                + "FROM niveau ORDER BY niveau", null)) {
            while (c.moveToNext()) niveaux.add(lire(c));
        }
        return niveaux;
    }
}
