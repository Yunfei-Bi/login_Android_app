package com.example.login.data.room;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

@Database(
        entities = {UserEntity.class},
        version = 1,
        exportSchema = false
)
public abstract class LoginDatabase extends RoomDatabase {

    private static volatile LoginDatabase INSTANCE;

    public abstract UserDao userDao();

    public static LoginDatabase getInstance(Context context) {
        if (INSTANCE == null) {
            synchronized (LoginDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(
                                    context.getApplicationContext(),
                                    LoginDatabase.class,
                                    "login-demo-db"
                            )
                            .fallbackToDestructiveMigration()
                            .build();
                }
            }
        }
        return INSTANCE;
    }
}

