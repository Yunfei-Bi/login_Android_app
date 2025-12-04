package com.example.login.data.room;

import androidx.annotation.Nullable;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
        tableName = "users",
        indices = {
                @Index(value = {"username"}, unique = true),
                @Index(value = {"phone"}, unique = true)
        }
)
public class UserEntity {

    @PrimaryKey(autoGenerate = true)
    private long id;

    @ColumnInfo(name = "username")
    private String username;

    @ColumnInfo(name = "password")
    private String password;

    @ColumnInfo(name = "phone")
    private String phone;

    @Nullable
    @ColumnInfo(name = "avatar_path")
    private String avatarPath;

    public UserEntity(String username, String password, String phone, @Nullable String avatarPath) {
        this.username = username;
        this.password = password;
        this.phone = phone;
        this.avatarPath = avatarPath;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }

    public String getPhone() {
        return phone;
    }

    @Nullable
    public String getAvatarPath() {
        return avatarPath;
    }

    public void setAvatarPath(@Nullable String avatarPath) {
        this.avatarPath = avatarPath;
    }
}

