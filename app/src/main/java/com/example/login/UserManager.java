package com.example.login;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public final class UserManager {
    public static final String FIXED_SMS_CODE = "123456";

    private static final UserManager INSTANCE = new UserManager();

    private final Map<String, User> userByUsername = new HashMap<>();

    private final Map<String, User> userByPhone = new HashMap<>();

    public enum RegisterResult {
        SUCCESS,
        DUP_USERNAME,
        DUP_PHONE
    }

    private UserManager() {
        // 初始化几个演示账号
        registerUser("demo", "123456", "13800000000");
        registerUser("xiaoming", "password", "13900000000");
    }

    public static UserManager getInstance() {
        return INSTANCE;
    }

    public RegisterResult registerUser(String username, String password, String phone) {
        if (userByUsername.containsKey(username)) {
            return RegisterResult.DUP_USERNAME;
        }

        if (userByPhone.containsKey(phone)) {
            return RegisterResult.DUP_PHONE;
        }

        User user = new User(username, password, phone);
        userByUsername.put(username, user);
        userByPhone.put(phone, user);
        return RegisterResult.SUCCESS;
    }

    public boolean verifyUsernamePassword(String username, String password) {
        User user = userByUsername.get(username);
        return user != null && user.password.equals(password);
    }

    public boolean verifyPhoneCode(String phone, String code) {
        return userByPhone.containsKey(phone) && FIXED_SMS_CODE.equals(code);
    }

    public boolean hasPhone(String phone) {
        return userByPhone.containsKey(phone);
    }

    public void updaetPasswordByPhone(String phone, String newPassword) {
        User user = userByPhone.get(phone);
        if (user == null) {
            return ;
        }
        user.password = newPassword;
    }

    public User findByUsername(String username) {
        return userByUsername.get(username);
    }

    public User findByPhone(String phone) {
        return userByPhone.get(phone);
    }

    public Map<String, User> snapshotUsers() {
        return Collections.unmodifiableMap(userByUsername);
    }

    public static final class User {
        public final String username;
        public String password;
        public final String phone;

        private User(String username, String password, String phone) {
            this.username = username;
            this.password = password;
            this.phone = phone;
        }
    }
}
