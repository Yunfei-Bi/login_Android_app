package com.example.login.data;

import com.example.login.UserManager;

import java.util.List;

/**
 * 用户数据访问的统一接口，兼容 Room 与原生 SQLite 两套实现。
 */
public interface UserRepository {

    UserManager.RegisterResult registerUser(String username, String password, String phone);

    UserRecord findByUsername(String username);

    UserRecord findByPhone(String phone);

    boolean updatePasswordByPhone(String phone, String newPassword);

    boolean updateAvatarPath(String username, String avatarPath);

    void seedDemoUsers(List<UserRecord> demoUsers);
}

