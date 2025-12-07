package com.example.login.provider;

import android.content.ContentResolver;
import android.content.Context;
import android.database.Cursor;
import android.net.Uri;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.login.data.UserRecord;

import java.util.ArrayList;
import java.util.List;

/**
 * ContentResolver辅助类，用于从其他应用的ContentProvider读取用户数据
 */
public class UserDataReader {

    private final ContentResolver contentResolver;
    private final String authority;

    /**
     * 构造函数
     *
     * @param context  上下文
     * @param authority 目标ContentProvider的authority
     */
    public UserDataReader(@NonNull Context context, @NonNull String authority) {
        this.contentResolver = context.getContentResolver();
        this.authority = authority;
    }

    /**
     * 从指定authority的ContentProvider读取所有用户数据
     *
     * @return 用户列表（不含密码）
     */
    @NonNull
    public List<UserRecord> getAllUsers() {
        List<UserRecord> users = new ArrayList<>();
        Uri uri = Uri.parse("content://" + authority + "/users");

        try (Cursor cursor = contentResolver.query(
                uri,
                null,
                null,
                null,
                null
        )) {
            if (cursor != null) {
                while (cursor.moveToNext()) {
                    UserRecord user = cursorToUserRecord(cursor);
                    if (user != null) {
                        users.add(user);
                    }
                }
            }
        } catch (Exception e) {
            // 处理异常，返回空列表
            e.printStackTrace();
        }

        return users;
    }

    /**
     * 根据ID从指定authority的ContentProvider读取用户数据
     *
     * @param id 用户ID
     * @return 用户记录（不含密码），如果不存在则返回null
     */
    @Nullable
    public UserRecord getUserById(long id) {
        Uri uri = Uri.parse("content://" + authority + "/users/" + id);

        try (Cursor cursor = contentResolver.query(
                uri,
                null,
                null,
                null,
                null
        )) {
            if (cursor != null && cursor.moveToFirst()) {
                return cursorToUserRecord(cursor);
            }
        } catch (Exception e) {
            // 处理异常
            e.printStackTrace();
        }

        return null;
    }

    /**
     * 将Cursor转换为UserRecord（不含密码）
     * 支持多种列名变体以提高兼容性
     *
     * @param cursor 数据库游标
     * @return UserRecord对象，如果转换失败则返回null
     */
    @Nullable
    private UserRecord cursorToUserRecord(@NonNull Cursor cursor) {
        try {
            // 尝试多种可能的列名
            int idIndex = findColumnIndex(cursor, "_id", "id", UserProviderContract.Users.COLUMN_ID);
            int usernameIndex = findColumnIndex(cursor, "username", "user_name", UserProviderContract.Users.COLUMN_USERNAME);
            int phoneIndex = findColumnIndex(cursor, "phone", "phone_number", UserProviderContract.Users.COLUMN_PHONE);
            int avatarPathIndex = findColumnIndex(cursor, "avatar_path", "avatar", "avatarPath", UserProviderContract.Users.COLUMN_AVATAR_PATH);

            if (idIndex == -1 || usernameIndex == -1 || phoneIndex == -1) {
                return null;
            }

            long id = cursor.getLong(idIndex);
            String username = cursor.getString(usernameIndex);
            String phone = cursor.getString(phoneIndex);
            String avatarPath = avatarPathIndex != -1 && !cursor.isNull(avatarPathIndex)
                    ? cursor.getString(avatarPathIndex)
                    : null;

            // 创建UserRecord，密码设为空字符串（因为ContentProvider不提供密码）
            return new UserRecord(id, username, "", phone, avatarPath);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * 尝试查找列索引，支持多个可能的列名
     *
     * @param cursor 游标
     * @param columnNames 可能的列名列表
     * @return 列索引，如果找不到则返回-1
     */
    private int findColumnIndex(@NonNull Cursor cursor, String... columnNames) {
        for (String columnName : columnNames) {
            int index = cursor.getColumnIndex(columnName);
            if (index != -1) {
                return index;
            }
        }
        return -1;
    }

    /**
     * 检查指定的ContentProvider是否可用
     *
     * @return 如果ContentProvider可用则返回true
     */
    public boolean isProviderAvailable() {
        Uri uri = Uri.parse("content://" + authority + "/users");
        try (Cursor cursor = contentResolver.query(uri, null, null, null, null)) {
            return cursor != null;
        } catch (Exception e) {
            return false;
        }
    }
}

