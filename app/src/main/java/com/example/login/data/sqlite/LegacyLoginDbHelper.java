package com.example.login.data.sqlite;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

/**
 * 原生 SQLiteOpenHelper，用于演示不依赖 Room 的实现。
 */
public final class LegacyLoginDbHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "legacy-login-demo.db";
    private static final int DB_VERSION = 1;

    public LegacyLoginDbHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(
                "CREATE TABLE IF NOT EXISTS users (" +
                        "_id INTEGER PRIMARY KEY AUTOINCREMENT," +
                        "username TEXT NOT NULL UNIQUE," +
                        "password TEXT NOT NULL," +
                        "phone TEXT NOT NULL UNIQUE," +
                        "avatar_path TEXT" +
                        ")"
        );
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS users");
        onCreate(db);
    }
}

