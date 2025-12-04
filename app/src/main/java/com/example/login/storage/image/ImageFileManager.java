package com.example.login.storage.image;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Environment;

import androidx.annotation.DrawableRes;
import androidx.annotation.Nullable;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * 负责在外部存储卡上读写头像图片文件。
 */
public final class ImageFileManager {

    private static final String SUB_DIR = "LoginDemo";

    private ImageFileManager() {}

    @Nullable
    public static String saveSampleAvatar(Context context, @DrawableRes int drawableRes) {
        Bitmap bitmap = BitmapFactory.decodeResource(context.getResources(), drawableRes);
        if (bitmap == null) {
            return null;
        }
        try {
            File saved = saveBitmapInternal(context, bitmap, "sample_avatar.jpg");
            return saved.getAbsolutePath();
        } catch (IOException e) {
            return null;
        } finally {
            bitmap.recycle();
        }
    }

    @Nullable
    public static String copyFromUri(Context context, Uri uri, String suffix) {
        if (uri == null) {
            return null;
        }
        try {
            File target = createImageFile(context, suffix);
            try (InputStream inputStream = context.getContentResolver().openInputStream(uri);
                 FileOutputStream outputStream = new FileOutputStream(target)) {
                if (inputStream == null) {
                    return null;
                }
                byte[] buffer = new byte[8 * 1024];
                int len;
                while ((len = inputStream.read(buffer)) != -1) {
                    outputStream.write(buffer, 0, len);
                }
                outputStream.flush();
            }
            return target.getAbsolutePath();
        } catch (IOException e) {
            return null;
        }
    }

    @Nullable
    public static String saveBitmap(Context context, Bitmap bitmap, String suffix) {
        try {
            File saved = saveBitmapInternal(context, bitmap, suffix);
            return saved.getAbsolutePath();
        } catch (IOException e) {
            return null;
        }
    }

    private static File saveBitmapInternal(Context context, Bitmap bitmap, String suffix) throws IOException {
        File target = createImageFile(context, suffix);
        try (FileOutputStream outputStream = new FileOutputStream(target)) {
            bitmap.compress(Bitmap.CompressFormat.JPEG, 90, outputStream);
            outputStream.flush();
        }
        return target;
    }

    private static File createImageFile(Context context, String suffix) throws IOException {
        File picturesDir = getPicturesDir(context);
        if (!picturesDir.exists() && !picturesDir.mkdirs()) {
            throw new IOException("无法创建目录: " + picturesDir.getAbsolutePath());
        }
        String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault())
                .format(new Date());
        String fileName = "IMG_" + timeStamp + "_" + suffix;
        return new File(picturesDir, fileName);
    }

    private static File getPicturesDir(Context context) {
        File baseDir = context.getExternalFilesDir(Environment.DIRECTORY_PICTURES);
        if (baseDir == null) {
            baseDir = context.getFilesDir();
        }
        return new File(baseDir, SUB_DIR);
    }

    @Nullable
    public static String getDirectoryDescription(Context context) {
        return getPicturesDir(context).getAbsolutePath();
    }
}
