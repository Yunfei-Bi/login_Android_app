package com.example.login.data;

import androidx.annotation.Nullable;

import com.example.login.data.room.UserEntity;

/**
 * 统一的用户数据结构，供不同存储实现复用。
 */
public final class UserRecord {
    private final long id;
    private final String username;
    private final String password;
    private final String phone;
    @Nullable
    private final String avatarPath;

    public UserRecord(long id,
                      String username,
                      String password,
                      String phone,
                      @Nullable String avatarPath) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.phone = phone;
        this.avatarPath = avatarPath;
    }

    public static UserRecord fromEntity(UserEntity entity) {
        if (entity == null) {
            return null;
        }
        return new UserRecord(
                entity.getId(),
                entity.getUsername(),
                entity.getPassword(),
                entity.getPhone(),
                entity.getAvatarPath()
        );
    }

    public long getId() {
        return id;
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
}

