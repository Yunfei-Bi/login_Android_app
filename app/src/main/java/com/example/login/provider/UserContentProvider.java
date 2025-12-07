package com.example.login.provider;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.content.UriMatcher;
import android.database.Cursor;
import android.database.MatrixCursor;
import android.net.Uri;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.login.data.room.LoginDatabase;
import com.example.login.data.room.UserEntity;

import java.util.List;

/**
 * 用户数据的ContentProvider实现
 * 向其他应用提供用户数据（不含密码）
 */
public class UserContentProvider extends ContentProvider {

    private static final int URI_MATCH_USERS = 1;
    private static final int URI_MATCH_USER_BY_ID = 2;

    private static final UriMatcher sUriMatcher = new UriMatcher(UriMatcher.NO_MATCH);

    static {
        sUriMatcher.addURI(UserProviderContract.AUTHORITY, UserProviderContract.PATH_USERS, URI_MATCH_USERS);
        sUriMatcher.addURI(UserProviderContract.AUTHORITY, UserProviderContract.PATH_USERS + "/#", URI_MATCH_USER_BY_ID);
    }

    @Override
    public boolean onCreate() {
        return true;
    }

    @Nullable
    @Override
    public Cursor query(@NonNull Uri uri, @Nullable String[] projection, @Nullable String selection,
                        @Nullable String[] selectionArgs, @Nullable String sortOrder) {
        int match = sUriMatcher.match(uri);
        if (getContext() == null) {
            return null;
        }

        LoginDatabase database = LoginDatabase.getInstance(getContext());
        List<UserEntity> users;

        switch (match) {
            case URI_MATCH_USERS:
                // 查询所有用户
                users = database.userDao().getAllUsers();
                break;

            case URI_MATCH_USER_BY_ID:
                // 按ID查询单个用户
                String idString = uri.getLastPathSegment();
                if (idString == null) {
                    return null;
                }
                try {
                    long id = Long.parseLong(idString);
                    UserEntity user = database.userDao().findById(id);
                    if (user == null) {
                        return createEmptyCursor();
                    }
                    users = java.util.Collections.singletonList(user);
                } catch (NumberFormatException e) {
                    return null;
                }
                break;

            default:
                return null;
        }

        // 构建Cursor，不包含密码字段
        return buildCursor(users);
    }

    /**
     * 构建Cursor，只包含安全字段（不含密码）
     */
    private Cursor buildCursor(List<UserEntity> users) {
        String[] columns = UserProviderContract.Users.ALL_COLUMNS;
        MatrixCursor cursor = new MatrixCursor(columns);

        for (UserEntity user : users) {
            Object[] row = new Object[]{
                    user.getId(),
                    user.getUsername(),
                    user.getPhone(),
                    user.getAvatarPath()
            };
            cursor.addRow(row);
        }

        return cursor;
    }

    /**
     * 创建空的Cursor
     */
    private Cursor createEmptyCursor() {
        String[] columns = UserProviderContract.Users.ALL_COLUMNS;
        return new MatrixCursor(columns);
    }

    @Nullable
    @Override
    public String getType(@NonNull Uri uri) {
        int match = sUriMatcher.match(uri);
        switch (match) {
            case URI_MATCH_USERS:
                return UserProviderContract.Users.CONTENT_TYPE;
            case URI_MATCH_USER_BY_ID:
                return UserProviderContract.Users.CONTENT_ITEM_TYPE;
            default:
                return null;
        }
    }

    @Nullable
    @Override
    public Uri insert(@NonNull Uri uri, @Nullable ContentValues values) {
        // 不支持插入操作
        return null;
    }

    @Override
    public int delete(@NonNull Uri uri, @Nullable String selection, @Nullable String[] selectionArgs) {
        // 不支持删除操作
        return 0;
    }

    @Override
    public int update(@NonNull Uri uri, @Nullable ContentValues values, @Nullable String selection,
                      @Nullable String[] selectionArgs) {
        // 不支持更新操作
        return 0;
    }
}

