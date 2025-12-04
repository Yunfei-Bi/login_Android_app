package com.example.login;

import android.content.Context;

import com.example.login.data.UserRecord;
import com.example.login.data.UserRepository;
import com.example.login.data.room.RoomUserRepository;
import com.example.login.data.sqlite.LegacyUserRepository;

import java.util.Arrays;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public final class UserManager {
    public static final String FIXED_SMS_CODE = "123456";

    public enum RegisterResult {
        SUCCESS,
        DUP_USERNAME,
        DUP_PHONE
    }

    public enum StorageBackend {
        ROOM,
        SQLITE
    }

    private static volatile UserManager INSTANCE;

    private final ExecutorService diskExecutor = Executors.newSingleThreadExecutor();
    private final UserRepository roomRepository;
    private final UserRepository legacyRepository;
    private UserRepository activeRepository;
    private StorageBackend currentBackend = StorageBackend.ROOM;

    private UserManager(Context context) {
        Context appContext = context.getApplicationContext();
        this.roomRepository = new RoomUserRepository(appContext);
        this.legacyRepository = new LegacyUserRepository(appContext);
        this.activeRepository = roomRepository;
    }

    public static void init(Context context) {
        if (INSTANCE == null) {
            synchronized (UserManager.class) {
                if (INSTANCE == null) {
                    INSTANCE = new UserManager(context);
                }
            }
        }
    }

    public static UserManager getInstance() {
        if (INSTANCE == null) {
            throw new IllegalStateException("UserManager not initialized");
        }
        return INSTANCE;
    }

    public ExecutorService getDiskExecutor() {
        return diskExecutor;
    }

    public void switchBackend(StorageBackend backend) {
        if (backend == StorageBackend.SQLITE && legacyRepository == null) {
            throw new IllegalStateException("Legacy SQLite repository is not ready");
        }
        if (backend == StorageBackend.ROOM) {
            activeRepository = roomRepository;
        } else {
            activeRepository = legacyRepository;
        }
        currentBackend = backend;
    }

    public StorageBackend getCurrentBackend() {
        return currentBackend;
    }

    public RegisterResult registerUser(String username, String password, String phone) {
        return activeRepository.registerUser(username, password, phone);
    }

    public boolean verifyUsernamePassword(String username, String password) {
        UserRecord record = activeRepository.findByUsername(username);
        return record != null && password.equals(record.getPassword());
    }

    public boolean verifyPhoneCode(String phone, String code) {
        return activeRepository.findByPhone(phone) != null && FIXED_SMS_CODE.equals(code);
    }

    public boolean hasPhone(String phone) {
        return activeRepository.findByPhone(phone) != null;
    }

    public boolean updatePasswordByPhone(String phone, String newPassword) {
        return activeRepository.updatePasswordByPhone(phone, newPassword);
    }

    public boolean updateAvatarPath(String username, String avatarPath) {
        return activeRepository.updateAvatarPath(username, avatarPath);
    }

    public UserRecord findByUsername(String username) {
        return activeRepository.findByUsername(username);
    }

    public UserRecord findByPhone(String phone) {
        return activeRepository.findByPhone(phone);
    }

    public static void seedDemoData() {
        UserManager manager = getInstance();
        List<UserRecord> demos = Arrays.asList(
                new UserRecord(0, "demo", "123456", "13800000000", null),
                new UserRecord(0, "xiaoming", "password", "13900000000", null)
        );
        manager.roomRepository.seedDemoUsers(demos);
        if (manager.legacyRepository != null) {
            manager.legacyRepository.seedDemoUsers(demos);
        }
    }
}
