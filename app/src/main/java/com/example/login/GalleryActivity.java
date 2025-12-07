package com.example.login;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.login.provider.GalleryReader;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;

/**
 * 通过ContentProvider读取并展示相册照片的Activity
 */
public class GalleryActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private TextView statusText;
    private GalleryReader galleryReader;
    private ExecutorService executor;
    private ImageAdapter adapter;
    private ActivityResultLauncher<String> permissionLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_gallery);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        UserManager userManager = UserManager.getInstance();
        executor = userManager.getDiskExecutor();
        galleryReader = new GalleryReader(this);

        recyclerView = findViewById(R.id.recycler_gallery);
        statusText = findViewById(R.id.text_status);

        // 网格布局，每行显示 3 张图片
        recyclerView.setLayoutManager(new GridLayoutManager(this, 3));
        // 初始化适配器，初始数据为空
        adapter = new ImageAdapter(new ArrayList<>());
        // 绑定适配器到 RecyclerView
        recyclerView.setAdapter(adapter);

        // 注册权限请求
        permissionLauncher = registerForActivityResult(
                // 表示这是一个 单个权限请求。Android 系统会帮你申请权限，并在用户同意或拒绝后返回结果
                new ActivityResultContracts.RequestPermission(),
                // granted 是 Android 系统自动传递给回调的布尔值，你不需要自己定义
                /*
                2️⃣ granted 的来源
                ActivityResultContracts.RequestPermission 会在内部调用系统的 requestPermissions()。
                用户选择允许或拒绝后，系统会把结果传回 Activity。
                框架把这个结果 自动转换成布尔值 granted，然后调用你注册的回调。
                */
                granted -> {
                    if (granted) {
                        loadGalleryImages();
                    } else {
                        statusText.setText("需要读取相册权限才能查看照片");
                        Toast.makeText(this, "权限被拒绝，无法访问相册", Toast.LENGTH_SHORT).show();
                    }
                }
        );

        // 检查权限并加载照片
        checkPermissionAndLoad();
    }

    private void checkPermissionAndLoad() {
        // 调用一个方法 requiredImagePermission()，获取需要的权限字符串
        // 如果方法返回 null，说明不需要额外权限（理论上不常见）
        String permission = requiredImagePermission();
        if (permission == null || ContextCompat.checkSelfPermission(this, permission)
                == PackageManager.PERMISSION_GRANTED) {
            loadGalleryImages();
        } else {
            /*
            你之前写了：

            permissionLauncher = registerForActivityResult(
                    new ActivityResultContracts.RequestPermission(),
                    granted -> { ... }
            );

            permissionLauncher 是 注册返回结果的 Launcher 对象
            它绑定了一个操作（这里是请求权限）和回调（用户选择结果后执行的代码）。

            launch() 的意思是 实际启动操作，把你想要请求的权限告诉框架。
            框架内部会：
            调用系统 API 弹出权限对话框（类似 requestPermissions()）
            等待用户选择允许或拒绝
            将结果自动回调给你之前注册的 lambda（granted -> {...}）
            */
            permissionLauncher.launch(permission);
        }
    }

    private String requiredImagePermission() {
        // ✔ Android 13 以后（API 33+）
        // 访问相册图片使用新的权限：
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            return Manifest.permission.READ_MEDIA_IMAGES;
        }
        // ✔ Android 12 以及更早版本（<= Android 12, API 32）
        // 访问相册使用旧权限：
        return Manifest.permission.READ_EXTERNAL_STORAGE;
    }

    private void loadGalleryImages() {
        statusText.setText("正在加载相册照片...");
        executor.execute(() -> {
            List<GalleryReader.ImageInfo> images = galleryReader.getAllImages();
            runOnUiThread(() -> {
                if (images.isEmpty()) {
                    statusText.setText("相册中没有照片");
                } else {
                    statusText.setText("找到 " + images.size() + " 张照片");
                    adapter.updateImages(images);
                }
            });
        });
    }

    /**
     * RecyclerView适配器
     * 把你的数据（images 列表）加载成界面上的一个个 item（每张照片）。
     */
    private class ImageAdapter extends RecyclerView.Adapter<ImageAdapter.ImageViewHolder> {
        private List<GalleryReader.ImageInfo> images;

        public ImageAdapter(List<GalleryReader.ImageInfo> images) {
            this.images = images;
        }

        public void updateImages(List<GalleryReader.ImageInfo> newImages) {
            this.images = newImages;
            notifyDataSetChanged(); // 调用 notifyDataSetChanged()，通知 RecyclerView 刷新界面
        }

        @NonNull
        @Override
        public ImageViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            /*
            把 XML 布局文件解析并“充气”成真正的 View 对象
            就像你在 XML 中画了一个按钮、一个图片框，但它只是“蓝图（XML 文件）”。
            要想在屏幕上用，就必须把这份蓝图“变成”真正的 View，
            这个过程就叫 inflate（充气，填充）
            */
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_gallery_image, parent, false);
            return new ImageViewHolder(view);
        }

        @Override
        // onBindViewHolder() 的作用是：把对应数据放到对应的 ViewHolder 上
        public void onBindViewHolder(@NonNull ImageViewHolder holder, int position) {
            /*
            把 images 想成一个抽屉柜：
            images = [
                第0格：第一张照片,
                第1格：第二张照片,
                第2格：第三张照片,
                ...
            ]
            images.get(position) 就是在说：
            把抽屉柜里第 position 格的照片取出来
            */
            GalleryReader.ImageInfo imageInfo = images.get(position);
            holder.bind(imageInfo);
        }

        @Override
        public int getItemCount() {
            return images.size();
        }

        class ImageViewHolder extends RecyclerView.ViewHolder {
            private final ImageView imageView;

            public ImageViewHolder(@NonNull View itemView) {
                super(itemView);
                imageView = itemView.findViewById(R.id.image_thumbnail);
            }

            public void bind(GalleryReader.ImageInfo imageInfo) {
                // 异步加载缩略图（防止卡住 UI）
                executor.execute(() -> {
                    // loadThumbnail() → 从相册读图片
                    Bitmap thumbnail = loadThumbnail(imageInfo.getContentUri());
                    runOnUiThread(() -> {
                        if (thumbnail != null) {
                            imageView.setImageBitmap(thumbnail);
                        } else {
                            imageView.setImageResource(R.mipmap.ic_launcher_round);
                        }
                    });
                });

                // 点击查看大图和详情
                // 设置点击事件 → 弹出大图和详细信息
                itemView.setOnClickListener(v -> showImageDetails(imageInfo));
            }

            private Bitmap loadThumbnail(android.net.Uri uri) {
                try {
                    InputStream inputStream = getContentResolver().openInputStream(uri);
                    if (inputStream != null) {
                        // 先只解码尺寸
                        BitmapFactory.Options options = new BitmapFactory.Options();
                        options.inJustDecodeBounds = true;
                        BitmapFactory.decodeStream(inputStream, null, options);
                        inputStream.close();

                        // 计算缩放比例
                        int reqWidth = 300;
                        int reqHeight = 300;
                        options.inSampleSize = calculateInSampleSize(options, reqWidth, reqHeight);

                        // 重新打开流并解码
                        inputStream = getContentResolver().openInputStream(uri);
                        options.inJustDecodeBounds = false;
                        Bitmap bitmap = BitmapFactory.decodeStream(inputStream, null, options);
                        inputStream.close();
                        return bitmap;
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
                return null;
            }

            private int calculateInSampleSize(BitmapFactory.Options options,
                                             int reqWidth, int reqHeight) {
                final int height = options.outHeight;
                final int width = options.outWidth;
                int inSampleSize = 1;

                if (height > reqHeight || width > reqWidth) {
                    final int halfHeight = height / 2;
                    final int halfWidth = width / 2;
                    while ((halfHeight / inSampleSize) >= reqHeight
                            && (halfWidth / inSampleSize) >= reqWidth) {
                        inSampleSize *= 2;
                    }
                }
                return inSampleSize;
            }

            private void showImageDetails(GalleryReader.ImageInfo imageInfo) {
                // 加载完整图片
                executor.execute(() -> {
                    Bitmap fullImage = loadFullImage(imageInfo.getContentUri());
                    runOnUiThread(() -> {
                        AlertDialog.Builder builder = new AlertDialog.Builder(GalleryActivity.this);
                        View dialogView = LayoutInflater.from(GalleryActivity.this)
                                .inflate(R.layout.dialog_image_detail, null);

                        ImageView fullImageView = dialogView.findViewById(R.id.image_full);
                        TextView nameText = dialogView.findViewById(R.id.text_name);
                        TextView sizeText = dialogView.findViewById(R.id.text_size);
                        TextView pathText = dialogView.findViewById(R.id.text_path);
                        TextView uriText = dialogView.findViewById(R.id.text_uri);
                        com.google.android.material.button.MaterialButton openInGalleryButton =
                                dialogView.findViewById(R.id.btn_open_in_gallery);

                        if (fullImage != null) {
                            fullImageView.setImageBitmap(fullImage);
                        }
                        nameText.setText("文件名: " + imageInfo.getDisplayName());
                        sizeText.setText("大小: " + imageInfo.getFormattedSize());
                        pathText.setText("路径: " + (TextUtils.isEmpty(imageInfo.getDataPath())
                                ? "N/A" : imageInfo.getDataPath()));
                        uriText.setText("URI: " + imageInfo.getContentUri().toString());

                        // 设置"在相册应用中打开"按钮的点击事件
                        openInGalleryButton.setOnClickListener(v -> {
                            openImageInGallery(imageInfo);
                        });

                        builder.setView(dialogView);
                        builder.setPositiveButton("确定", null);
                        builder.show();
                    });
                });
            }

            /**
             * 在系统相册应用中打开图片
             */
            private void openImageInGallery(GalleryReader.ImageInfo imageInfo) {
                try {
                    // 使用 ACTION_VIEW 意图打开图片
                    Intent intent = new Intent(Intent.ACTION_VIEW);
                    
                    // 设置图片URI和类型
                    Uri imageUri = imageInfo.getContentUri();
                    intent.setDataAndType(imageUri, imageInfo.getMimeType());
                    
                    // 添加 FLAG_GRANT_READ_URI_PERMISSION 以允许相册应用读取图片
                    intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    
                    // 尝试启动相册应用
                    if (intent.resolveActivity(getPackageManager()) != null) {
                        startActivity(intent);
                    } else {
                        // 如果没有找到相册应用，尝试使用通用的图片查看器
                        Intent fallbackIntent = new Intent(Intent.ACTION_VIEW);
                        fallbackIntent.setDataAndType(imageUri, "image/*");
                        fallbackIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                        fallbackIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                        
                        if (fallbackIntent.resolveActivity(getPackageManager()) != null) {
                            startActivity(fallbackIntent);
                        } else {
                            Toast.makeText(GalleryActivity.this,
                                    "未找到可以打开图片的应用", Toast.LENGTH_SHORT).show();
                        }
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                    Toast.makeText(GalleryActivity.this,
                            "打开相册应用失败: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                }
            }

            private Bitmap loadFullImage(android.net.Uri uri) {
                try {
                    InputStream inputStream = getContentResolver().openInputStream(uri);
                    if (inputStream != null) {
                        Bitmap bitmap = BitmapFactory.decodeStream(inputStream);
                        inputStream.close();
                        return bitmap;
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
                return null;
            }
        }
    }
}

