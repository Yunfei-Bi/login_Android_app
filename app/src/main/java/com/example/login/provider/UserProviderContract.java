package com.example.login.provider;

import android.net.Uri;
import android.provider.BaseColumns;

/**
 * ContentProvider的Contract类，定义URI、列名等常量
 */
public final class UserProviderContract {

    /**
     * ContentProvider的Authority
     */
    public static final String AUTHORITY = "com.example.login.provider";

    /**
     * 基础URI
     */
    public static final Uri BASE_URI = Uri.parse("content://" + AUTHORITY);

    /**
     * 用户表的URI路径
     */
    public static final String PATH_USERS = "users";

    /**
     * 用户表的完整URI
     */
    public static final Uri USERS_URI = BASE_URI.buildUpon().appendPath(PATH_USERS).build();

    /**
     * 用户表的列定义（不包含密码字段）
     */
    public static final class Users implements BaseColumns {
        /**
         * 表名
         */
        public static final String TABLE_NAME = "users";

        /**
         * 用户ID列
         */
        public static final String COLUMN_ID = BaseColumns._ID;

        /**
         * 用户名列
         */
        public static final String COLUMN_USERNAME = "username";

        /**
         * 手机号列
         */
        public static final String COLUMN_PHONE = "phone";

        /**
         * 头像路径列
         */
        public static final String COLUMN_AVATAR_PATH = "avatar_path";

        /**
         * 所有列的数组
         */
        public static final String[] ALL_COLUMNS = {
                COLUMN_ID,
                COLUMN_USERNAME,
                COLUMN_PHONE,
                COLUMN_AVATAR_PATH
        };

        /**
         * MIME类型：多个用户
         */
        public static final String CONTENT_TYPE = "vnd.android.cursor.dir/vnd.com.example.login.user";

        /**
         * MIME类型：单个用户
         */
        public static final String CONTENT_ITEM_TYPE = "vnd.android.cursor.item/vnd.com.example.login.user";

        /**
         * 构建单个用户的URI
         *
         * @param id 用户ID
         * @return 用户URI
         */
        public static Uri buildUserUri(long id) {
            return USERS_URI.buildUpon().appendPath(String.valueOf(id)).build();
        }
    }

    private UserProviderContract() {
        // 防止实例化
    }
}

