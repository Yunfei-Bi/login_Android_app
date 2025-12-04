package com.example.login.data.sqlite;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.text.TextUtils;

import com.example.login.UserManager;
import com.example.login.data.UserRecord;

import java.util.ArrayList;
import java.util.List;

final class LegacyUserDao {

    private final LegacyLoginDbHelper dbHelper;

    LegacyUserDao(LegacyLoginDbHelper dbHelper) {
        this.dbHelper = dbHelper;
    }

    UserManager.RegisterResult insertUser(String username, String password, String phone) {
        if (findByUsername(username) != null) {
            return UserManager.RegisterResult.DUP_USERNAME;
        }
        if (findByPhone(phone) != null) {
            return UserManager.RegisterResult.DUP_PHONE;
        }
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("username", username);
        values.put("password", password);
        values.put("phone", phone);
        long row = db.insert("users", null, values);
        return row == -1 ? UserManager.RegisterResult.DUP_USERNAME : UserManager.RegisterResult.SUCCESS;
    }

    UserRecord findByUsername(String username) {
        if (TextUtils.isEmpty(username)) {
            return null;
        }
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        try (Cursor cursor = db.query(
                "users",
                null,
                "username = ?",
                new String[]{username},
                null,
                null,
                null,
                "1"
        )) {
            if (cursor != null && cursor.moveToFirst()) {
                return toUserRecord(cursor);
            }
        }
        return null;
    }

    UserRecord findByPhone(String phone) {
        if (TextUtils.isEmpty(phone)) {
            return null;
        }
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        try (Cursor cursor = db.query(
                "users",
                null,
                "phone = ?",
                new String[]{phone},
                null,
                null,
                null,
                "1"
        )) {
            if (cursor != null && cursor.moveToFirst()) {
                return toUserRecord(cursor);
            }
        }
        return null;
    }

    boolean updatePasswordByPhone(String phone, String newPassword) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("password", newPassword);
        int rows = db.update("users", values, "phone = ?", new String[]{phone});
        return rows > 0;
    }

    boolean updateAvatarPath(String username, String avatarPath) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("avatar_path", avatarPath);
        int rows = db.update("users", values, "username = ?", new String[]{username});
        return rows > 0;
    }

    void seedDemoUsers(List<UserRecord> demoUsers) {
        if (demoUsers == null || demoUsers.isEmpty()) {
            return;
        }
        for (UserRecord record : new ArrayList<>(demoUsers)) {
            if (findByUsername(record.getUsername()) != null) {
                continue;
            }
            if (findByPhone(record.getPhone()) != null) {
                continue;
            }
            SQLiteDatabase db = dbHelper.getWritableDatabase();
            ContentValues values = new ContentValues();
            values.put("username", record.getUsername());
            values.put("password", record.getPassword());
            values.put("phone", record.getPhone());
            values.put("avatar_path", record.getAvatarPath());
            db.insert("users", null, values);
        }
    }

    private static UserRecord toUserRecord(Cursor cursor) {
        long id = cursor.getLong(cursor.getColumnIndexOrThrow("_id"));
        String username = cursor.getString(cursor.getColumnIndexOrThrow("username"));
        String password = cursor.getString(cursor.getColumnIndexOrThrow("password"));
        String phone = cursor.getString(cursor.getColumnIndexOrThrow("phone"));
        String avatarPath = cursor.getString(cursor.getColumnIndexOrThrow("avatar_path"));
        return new UserRecord(id, username, password, phone, avatarPath);
    }
}

