package com.example.shellgame.persistence.database;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public final class ShellGameDatabaseHelper extends SQLiteOpenHelper {
    public ShellGameDatabaseHelper(Context context) {
        this(context, "shellgame.db");
    }

    public ShellGameDatabaseHelper(Context context, String nom) {
        super(context, nom, null, 1);
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE niveau (niveau INTEGER PRIMARY KEY CHECK(niveau BETWEEN 1 AND 5), "
                + "nbr_verre INTEGER NOT NULL CHECK(nbr_verre BETWEEN 2 AND 5), "
                + "speed INTEGER NOT NULL CHECK(speed>0), nbr_rotation INTEGER NOT NULL CHECK(nbr_rotation>=0), "
                + "nbr_tentative INTEGER NOT NULL CHECK(nbr_tentative>0))");
        db.execSQL("INSERT INTO niveau VALUES (1,2,1000,3,1),(2,3,850,5,1),(3,4,700,7,1),"
                + "(4,5,550,9,1),(5,5,400,12,1)");
        db.execSQL("CREATE TABLE joueur (id INTEGER PRIMARY KEY, nom TEXT NOT NULL CHECK(length(trim(nom))>0), "
                + "niveau_actuel INTEGER NOT NULL REFERENCES niveau(niveau))");

        // La cible ne peut être vérifiée qu'après insertion des verres.
        db.execSQL("CREATE TABLE partie (id INTEGER PRIMARY KEY, joueur INTEGER NOT NULL REFERENCES joueur(id), "
                + "niveau INTEGER NOT NULL REFERENCES niveau(niveau), date_debut INTEGER NOT NULL, "
                + "status TEXT NOT NULL CHECK(status IN ('EN_COURS','GAGNEE','PERDUE','ABANDONNEE')), "
                + "verre_piece INTEGER NOT NULL, FOREIGN KEY(id,verre_piece) REFERENCES verre(partie,num) "
                + "DEFERRABLE INITIALLY DEFERRED)");
        db.execSQL("CREATE INDEX historique ON partie(joueur,date_debut DESC,id DESC)");
        db.execSQL("CREATE TABLE verre (partie INTEGER NOT NULL REFERENCES partie(id) ON DELETE CASCADE, "
                + "num INTEGER NOT NULL CHECK(num BETWEEN 1 AND 5), PRIMARY KEY(partie,num))");
        db.execSQL("CREATE TRIGGER borne BEFORE INSERT ON verre WHEN NEW.num > "
                + "(SELECT nbr_verre FROM niveau JOIN partie USING(niveau) WHERE partie.id=NEW.partie) "
                + "BEGIN SELECT RAISE(ABORT,'Verre hors niveau'); END");
        db.execSQL("CREATE TABLE rotation (partie INTEGER NOT NULL, ordre INTEGER NOT NULL CHECK(ordre>0), "
                + "a INTEGER NOT NULL,b INTEGER NOT NULL CHECK(a<>b), PRIMARY KEY(partie,ordre), "
                + "FOREIGN KEY(partie,a) REFERENCES verre(partie,num) ON DELETE CASCADE, "
                + "FOREIGN KEY(partie,b) REFERENCES verre(partie,num) ON DELETE CASCADE)");
        db.execSQL("CREATE TABLE tentative (id INTEGER PRIMARY KEY, partie INTEGER NOT NULL, "
                + "numero INTEGER NOT NULL CHECK(numero>0), date INTEGER NOT NULL, choix INTEGER NOT NULL, "
                + "UNIQUE(partie,numero), FOREIGN KEY(partie,choix) REFERENCES verre(partie,num) ON DELETE CASCADE)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int ancienne, int nouvelle) {
        throw new IllegalStateException("Migration à définir pour la version " + nouvelle);
    }
}
