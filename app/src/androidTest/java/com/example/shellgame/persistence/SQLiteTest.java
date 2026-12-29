package com.example.shellgame.persistence;

import android.content.Context;
import android.database.sqlite.SQLiteConstraintException;
import androidx.test.platform.app.InstrumentationRegistry;
import com.example.shellgame.persistence.database.ShellGameDatabaseHelper;
import com.example.shellgame.persistence.sqlite.*;
import com.example.shellgame.model.*;
import java.util.Date;
import org.junit.*;
import static org.junit.Assert.*;

public class SQLiteTest {
    private final Context contexte = InstrumentationRegistry.getInstrumentation().getTargetContext();
    private final ShellGameDatabaseHelper base = new ShellGameDatabaseHelper(contexte, null);
    private final SQLiteTransactionDao transaction = new SQLiteTransactionDao(base);
    private final SQLiteJoueurDao joueurs = new SQLiteJoueurDao(base);

    @After
    public void fermer() {
        base.close();
    }

    @Test
    public void niveauxEtAnnulation() {
        assertEquals(5, new SQLiteNiveauDao(base).tous().size());
        try {
            transaction.executer(() -> {
                joueurs.inserer(new Joueur("Test", 1));
                base.getWritableDatabase().execSQL("INSERT INTO joueur VALUES (42,'Test',8)");
            });
            fail("Clé étrangère attendue");
        } catch (SQLiteConstraintException attendu) {
            assertTrue(joueurs.tous().isEmpty());
        }
    }

    @Test
    public void deuxPartiesEtContraintesComposites() {
        android.database.sqlite.SQLiteDatabase db = base.getWritableDatabase();
        db.execSQL("INSERT INTO joueur VALUES(1,'Test',1)");
        transaction.executer(() -> {
            for (int id = 1; id <= 2; id++) {
                db.execSQL("INSERT INTO partie VALUES(?,1,?,0,'EN_COURS',1)", new Object[]{id, id});
                for (int num = 1; num <= id + 1; num++) {
                    db.execSQL("INSERT INTO verre VALUES(?,?)", new Object[]{id, num});
                }
            }
        });
        db.execSQL("INSERT INTO rotation VALUES(2,1,1,3)");
        refuser(db, "INSERT INTO rotation VALUES(1,1,1,3)");
        refuser(db, "INSERT INTO rotation VALUES(1,1,1,1)");
        refuser(db, "INSERT INTO verre VALUES(1,3)");
        refuser(db, "INSERT INTO tentative VALUES(1,1,1,0,3)");
        db.execSQL("INSERT INTO tentative VALUES(1,1,1,0,2)");
        refuser(db, "INSERT INTO tentative VALUES(2,1,1,0,1)");
        db.execSQL("DELETE FROM partie WHERE id=1");
        try (android.database.Cursor c = db.rawQuery("SELECT count(*) FROM verre", null)) {
            assertTrue(c.moveToFirst());
            assertEquals(3, c.getInt(0));
        }
        try (android.database.Cursor c = db.rawQuery("PRAGMA foreign_key_check", null)) {
            assertFalse(c.moveToFirst());
        }
    }

    private void refuser(android.database.sqlite.SQLiteDatabase db, String sql) {
        try {
            db.execSQL(sql);
            fail("Violation acceptée : " + sql);
        } catch (SQLiteConstraintException attendu) {
            assertNotNull(attendu.getMessage());
        }
    }

    @Test
    public void compositionEtRelecture() {
        Joueur j = new Joueur("Sam", 1);
        j.setId(joueurs.inserer(j));
        Partie p = new Partie(j, new SQLiteNiveauDao(base).tous().get(0), new Date(), 1);
        SQLitePartieDao parties = new SQLitePartieDao(base);
        SQLiteVerreDao verres = new SQLiteVerreDao(base);
        SQLiteRotationDao rotations = new SQLiteRotationDao(base);
        SQLiteTentativeDao essais = new SQLiteTentativeDao(base);
        transaction.executer(() -> {
            p.setId(parties.inserer(p));
            for (Verre v : p.getVerres()) verres.inserer(v);
        });
        Rotation r = new Rotation(1, p.getVerres().get(0), p.getVerres().get(1));
        rotations.inserer(r);
        essais.inserer(new Tentative(1, new Date(), p.getVerrePiece()));
        parties.abandonnerEnCours();
        Partie copie = parties.historique(joueurs.trouver(j.getId())).get(0);
        verres.chargerOrdre(copie);
        rotations.charger(copie);
        essais.charger(copie);
        assertEquals(StatutPartie.ABANDONNEE, copie.getStatus());
        assertSame(copie.getVerrePiece(), copie.getVerres().get(1));
        assertEquals(1, copie.getVerrePiece().getTentatives().size());
        try {
            rotations.inserer(r);
            fail("Ordre dupliqué");
        } catch (SQLiteConstraintException attendu) {
            assertEquals(1, copie.getVerrePiece().getRotations().size());
        }
    }
}
