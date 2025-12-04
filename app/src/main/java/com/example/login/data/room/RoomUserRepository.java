package com.example.login.data.room;

import android.content.Context;

import androidx.annotation.Nullable;

import com.example.login.UserManager;
import com.example.login.data.UserRecord;
import com.example.login.data.UserRepository;

import java.util.ArrayList;
import java.util.List;

/**
 * 基于 Room 的用户数据访问实现。
 */
public final class RoomUserRepository implements UserRepository {

    private final UserDao userDao;

    public RoomUserRepository(Context context) {
        this.userDao = LoginDatabase.getInstance(context).userDao();
    }

    @Override
    public UserManager.RegisterResult registerUser(String username, String password, String phone) {
        if (userDao.findByUsername(username) != null) {
            return UserManager.RegisterResult.DUP_USERNAME;
        }
        if (userDao.findByPhone(phone) != null) {
            return UserManager.RegisterResult.DUP_PHONE;
        }
        userDao.insert(new UserEntity(username, password, phone, null));
        return UserManager.RegisterResult.SUCCESS;
    }

    @Override
    public UserRecord findByUsername(String username) {
        return UserRecord.fromEntity(userDao.findByUsername(username));
    }

    @Override
    public UserRecord findByPhone(String phone) {
        return UserRecord.fromEntity(userDao.findByPhone(phone));
    }

    @Override
    public boolean updatePasswordByPhone(String phone, String newPassword) {
        return userDao.updatePasswordByPhone(phone, newPassword) > 0;
    }

    @Override
    public boolean updateAvatarPath(String username, String avatarPath) {
        return userDao.updateAvatarPath(username, avatarPath) > 0;
    }

    @Override
    public void seedDemoUsers(List<UserRecord> demoUsers) {
        if (demoUsers == null || demoUsers.isEmpty()) {
            return;
        }
        for (UserRecord record : new ArrayList<>(demoUsers)) {
            if (userDao.findByUsername(record.getUsername()) != null) {
                continue;
            }
            if (userDao.findByPhone(record.getPhone()) != null) {
                continue;
            }
            UserEntity entity = new UserEntity(
                    record.getUsername(),
                    record.getPassword(),
                    record.getPhone(),
                    record.getAvatarPath()
            );
            userDao.insert(entity);
        }
    }
}

