package com.example.login.data.sqlite;

import android.content.Context;

import com.example.login.UserManager;
import com.example.login.data.UserRecord;
import com.example.login.data.UserRepository;

import java.util.List;

/**
 * 使用原生 SQLite 的用户仓库实现。
 */
public final class LegacyUserRepository implements UserRepository {

    private final LegacyUserDao userDao;

    public LegacyUserRepository(Context context) {
        LegacyLoginDbHelper helper = new LegacyLoginDbHelper(context.getApplicationContext());
        this.userDao = new LegacyUserDao(helper);
    }

    @Override
    public UserManager.RegisterResult registerUser(String username, String password, String phone) {
        return userDao.insertUser(username, password, phone);
    }

    @Override
    public UserRecord findByUsername(String username) {
        return userDao.findByUsername(username);
    }

    @Override
    public UserRecord findByPhone(String phone) {
        return userDao.findByPhone(phone);
    }

    @Override
    public boolean updatePasswordByPhone(String phone, String newPassword) {
        return userDao.updatePasswordByPhone(phone, newPassword);
    }

    @Override
    public boolean updateAvatarPath(String username, String avatarPath) {
        return userDao.updateAvatarPath(username, avatarPath);
    }

    @Override
    public void seedDemoUsers(List<UserRecord> demoUsers) {
        userDao.seedDemoUsers(demoUsers);
    }
}

