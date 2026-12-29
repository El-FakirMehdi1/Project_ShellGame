package com.example.shellgame.application;

import android.content.Context;
import com.example.shellgame.persistence.database.ShellGameDatabaseHelper;
import com.example.shellgame.persistence.sqlite.*;

final class AppContainer {
    final SQLiteJoueurDao joueurs;
    final SQLiteNiveauDao niveaux;
    final SQLitePartieDao parties;
    final SQLiteVerreDao verres;
    final SQLiteRotationDao rotations;
    final SQLiteTentativeDao tentatives;
    final SQLiteTransactionDao transaction;

    AppContainer(Context contexte) {
        ShellGameDatabaseHelper base = new ShellGameDatabaseHelper(contexte);
        joueurs = new SQLiteJoueurDao(base);
        niveaux = new SQLiteNiveauDao(base);
        parties = new SQLitePartieDao(base);
        verres = new SQLiteVerreDao(base);
        rotations = new SQLiteRotationDao(base);
        tentatives = new SQLiteTentativeDao(base);
        transaction = new SQLiteTransactionDao(base);
    }
}
