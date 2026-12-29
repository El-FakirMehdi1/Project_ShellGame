package com.example.shellgame.persistence.sqlite;

import android.content.ContentValues;
import android.database.Cursor;
import com.example.shellgame.model.*;
import com.example.shellgame.persistence.dao.TransactionDao;
import com.example.shellgame.persistence.database.ShellGameDatabaseHelper;
import java.util.*;

public final class SQLiteTransactionDao extends BaseDao implements TransactionDao {
    public SQLiteTransactionDao(ShellGameDatabaseHelper helper) {
        super(helper);
    }

    @Override
    public void executer(Runnable travail) {
        android.database.sqlite.SQLiteDatabase base = db();
        base.beginTransaction();
        try {
            travail.run();
            base.setTransactionSuccessful();
        } finally {
            base.endTransaction();
        }
    }
}
