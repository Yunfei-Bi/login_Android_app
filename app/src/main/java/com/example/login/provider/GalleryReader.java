package com.example.login.provider;

import android.content.ContentResolver;
import android.content.Context;
import android.database.Cursor;
import android.net.Uri;
import android.provider.MediaStore;

import androidx.annotation.NonNull;

import java.util.ArrayList;
import java.util.List;

/**
 * 通过MediaStore ContentProvider读取相册照片的辅助类
 */
public class GalleryReader {

    private final ContentResolver contentResolver;

    public GalleryReader(@NonNull Context context) {
        this.contentResolver = context.getContentResolver();
    }

    /**
     * 获取相册中的所有图片
     *
     * @return 图片信息列表
     */
    @NonNull
    public List<ImageInfo> getAllImages() {
        List<ImageInfo> images = new ArrayList<>();

        // MediaStore Images URI
        Uri uri = MediaStore.Images.Media.EXTERNAL_CONTENT_URI;

        // 查询的列
        String[] projection = {
                MediaStore.Images.Media._ID,
                MediaStore.Images.Media.DISPLAY_NAME,
                MediaStore.Images.Media.DATA,
                MediaStore.Images.Media.SIZE,
                MediaStore.Images.Media.DATE_ADDED,
                MediaStore.Images.Media.MIME_TYPE
        };

        // 排序：按添加时间倒序
        String sortOrder = MediaStore.Images.Media.DATE_ADDED + " DESC";

        try (Cursor cursor = contentResolver.query(
                uri,
                projection,
                null,
                null,
                sortOrder
        )) {
            if (cursor != null) {
                int idColumn = cursor.getColumnIndexOrThrow(MediaStore.Images.Media._ID);
                int nameColumn = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DISPLAY_NAME);
                int dataColumn = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DATA);
                int sizeColumn = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.SIZE);
                int dateColumn = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DATE_ADDED);
                int mimeTypeColumn = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.MIME_TYPE);

                while (cursor.moveToNext()) {
                    long id = cursor.getLong(idColumn);
                    String name = cursor.getString(nameColumn);
                    String data = cursor.getString(dataColumn);
                    long size = cursor.getLong(sizeColumn);
                    long dateAdded = cursor.getLong(dateColumn);
                    String mimeType = cursor.getString(mimeTypeColumn);

                    // 构建Content URI
                    Uri contentUri = Uri.withAppendedPath(
                            MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                            String.valueOf(id)
                    );

                    images.add(new ImageInfo(id, name, contentUri, data, size, dateAdded, mimeType));
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return images;
    }

    /**
     * 获取指定数量的最新图片
     *
     * @param limit 限制数量
     * @return 图片信息列表
     */
    @NonNull
    public List<ImageInfo> getRecentImages(int limit) {
        List<ImageInfo> allImages = getAllImages();
        if (allImages.size() <= limit) {
            return allImages;
        }
        return allImages.subList(0, limit);
    }

    /**
     * 图片信息数据类
     */
    public static class ImageInfo {
        private final long id;
        private final String displayName;
        private final Uri contentUri;
        private final String dataPath;
        private final long size;
        private final long dateAdded;
        private final String mimeType;

        public ImageInfo(long id, String displayName, Uri contentUri, String dataPath,
                        long size, long dateAdded, String mimeType) {
            this.id = id;
            this.displayName = displayName;
            this.contentUri = contentUri;
            this.dataPath = dataPath;
            this.size = size;
            this.dateAdded = dateAdded;
            this.mimeType = mimeType;
        }

        public long getId() {
            return id;
        }

        public String getDisplayName() {
            return displayName;
        }

        public Uri getContentUri() {
            return contentUri;
        }

        public String getDataPath() {
            return dataPath;
        }

        public long getSize() {
            return size;
        }

        public long getDateAdded() {
            return dateAdded;
        }

        public String getMimeType() {
            return mimeType;
        }

        /**
         * 格式化文件大小
         */
        public String getFormattedSize() {
            if (size < 1024) {
                return size + " B";
            } else if (size < 1024 * 1024) {
                return String.format("%.1f KB", size / 1024.0);
            } else {
                return String.format("%.1f MB", size / (1024.0 * 1024.0));
            }
        }
    }
}

