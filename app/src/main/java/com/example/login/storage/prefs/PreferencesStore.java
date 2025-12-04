package com.example.login.storage.prefs;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.annotation.Nullable;

/**
 * 统一管理登录偏好设置的 SharedPreferences。
 */
public final class PreferencesStore {

    private static final String PREF_NAME = "login_demo_prefs";
    private static final String KEY_REMEMBER_USERNAME = "remember_username";
    private static final String KEY_LAST_USERNAME = "last_username";
    private static final String KEY_AUTO_LOGIN = "auto_login";
    private static final String KEY_LOGIN_TOKEN = "login_token";
    private static final String KEY_REMEMBER_PASSWORD = "remember_password";
    private static final String KEY_LAST_PASSWORD = "last_password";

    private static volatile PreferencesStore INSTANCE;
    private final SharedPreferences preferences;

    private PreferencesStore(Context context) {
        preferences = context.getApplicationContext()
                .getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public static PreferencesStore getInstance(Context context) {
        if (INSTANCE == null) {
            synchronized (PreferencesStore.class) {
                if (INSTANCE == null) {
                    INSTANCE = new PreferencesStore(context);
                }
            }
        }
        return INSTANCE;
    }

    public boolean isRememberUsername() {
        return preferences.getBoolean(KEY_REMEMBER_USERNAME, false);
    }

    public void setRememberUsername(boolean remember) {
        preferences.edit().putBoolean(KEY_REMEMBER_USERNAME, remember).apply();
        if (!remember) {
            clearLastUsername();
        }
    }

    public void setLastUsername(String username) {
        preferences.edit().putString(KEY_LAST_USERNAME, username).apply();
    }

    public void clearLastUsername() {
        preferences.edit().remove(KEY_LAST_USERNAME).apply();
    }

    @Nullable
    public String getLastUsername() {
        return preferences.getString(KEY_LAST_USERNAME, "");
    }

    public boolean isAutoLogin() {
        return preferences.getBoolean(KEY_AUTO_LOGIN, false);
    }

    public void setAutoLogin(boolean autoLogin) {
        preferences.edit().putBoolean(KEY_AUTO_LOGIN, autoLogin).apply();
        if (!autoLogin) {
            clearLoginToken();
        }
    }

    public void setLoginToken(String token) {
        preferences.edit().putString(KEY_LOGIN_TOKEN, token).apply();
    }

    public void clearLoginToken() {
        preferences.edit().remove(KEY_LOGIN_TOKEN).apply();
    }

    @Nullable
    public String getLoginToken() {
        return preferences.getString(KEY_LOGIN_TOKEN, "");
    }

    public boolean isRememberPassword() {
        return preferences.getBoolean(KEY_REMEMBER_PASSWORD, false);
    }

    public void setRememberPassword(boolean rememberPassword) {
        preferences.edit().putBoolean(KEY_REMEMBER_PASSWORD, rememberPassword).apply();
        if (!rememberPassword) {
            clearLastPassword();
        }
    }

    public void setLastPassword(String password) {
        preferences.edit().putString(KEY_LAST_PASSWORD, password).apply();
    }

    @Nullable
    public String getLastPassword() {
        return preferences.getString(KEY_LAST_PASSWORD, "");
    }

    public void clearLastPassword() {
        preferences.edit().remove(KEY_LAST_PASSWORD).apply();
    }
}

