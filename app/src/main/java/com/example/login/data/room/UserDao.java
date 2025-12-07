package com.example.login.data.room;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

@Dao
public interface UserDao {

    @Insert(onConflict = OnConflictStrategy.ABORT)
    long insert(UserEntity entity);

    @Query("SELECT * FROM users WHERE username = :username LIMIT 1")
    UserEntity findByUsername(String username);

    @Query("SELECT * FROM users WHERE phone = :phone LIMIT 1")
    UserEntity findByPhone(String phone);

    @Query("SELECT * FROM users")
    java.util.List<UserEntity> getAllUsers();

    @Query("SELECT * FROM users WHERE id = :id LIMIT 1")
    UserEntity findById(long id);

    @Query("UPDATE users SET password = :newPassword WHERE phone = :phone")
    int updatePasswordByPhone(String phone, String newPassword);

    @Query("UPDATE users SET avatar_path = :avatarPath WHERE username = :username")
    int updateAvatarPath(String username, String avatarPath);
}

