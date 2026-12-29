package com.example.shellgame.persistence.sqlite;

import android.database.sqlite.SQLiteDatabase;
import com.example.shellgame.persistence.database.ShellGameDatabaseHelper;

abstract class BaseDao {
    private final ShellGameDatabaseHelper helper;

    BaseDao(ShellGameDatabaseHelper helper) {
        this.helper = helper;
    }

    SQLiteDatabase db() {
        return helper.getWritableDatabase();
    }

    String[] cle(long id) {
        return new String[]{Long.toString(id)};
    }
}
