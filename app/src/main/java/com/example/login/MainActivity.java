package com.example.login;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.login.data.UserRecord;
import com.example.login.storage.image.ImageFileManager;
import com.example.login.storage.prefs.PreferencesStore;

import java.io.File;
import java.io.IOException;
import java.util.concurrent.ExecutorService;

public class MainActivity extends AppCompatActivity {

    private TextView welcomeText;
    private TextView statusText;
    private TextView phoneText;
    private ImageView avatarImage;
    private Button switchBackendButton;
    private Button selectAvatarButton;
    private Button saveAvatarButton;
    private UserManager userManager;
    private ExecutorService executor;
    private String currentUsername;

    private ActivityResultLauncher<String> permissionLauncher;
    private ActivityResultLauncher<String> pickImageLauncher;
    private Runnable pendingPermissionCallback;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        userManager = UserManager.getInstance();
        executor = userManager.getDiskExecutor();

        welcomeText = findViewById(R.id.text_welcome);
        statusText = findViewById(R.id.text_status);
        phoneText = findViewById(R.id.text_phone);
        avatarImage = findViewById(R.id.image_avatar);
        switchBackendButton = findViewById(R.id.btn_switch_backend);
        selectAvatarButton = findViewById(R.id.btn_select_avatar);
        saveAvatarButton = findViewById(R.id.btn_save_avatar);

        Button externalDataButton = findViewById(R.id.btn_external_data);
        externalDataButton.setOnClickListener(v -> {
            Intent intent = new Intent(this, ExternalDataActivity.class);
            startActivity(intent);
        });

        Button galleryButton = findViewById(R.id.btn_gallery);
        galleryButton.setOnClickListener(v -> {
            Intent intent = new Intent(this, GalleryActivity.class);
            startActivity(intent);
        });

        Button logoutButton = findViewById(R.id.btn_logout);
        logoutButton.setOnClickListener(v -> {
            // 退出登录时清掉自动登录状态和 token，下次回到登录页不再自动跳转
            PreferencesStore prefs = PreferencesStore.getInstance(this);
            prefs.setAutoLogin(false);
            Intent intent = new Intent(this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish();
        });
        switchBackendButton.setOnClickListener(v -> toggleBackend());
        selectAvatarButton.setOnClickListener(v -> requestGallery());
        saveAvatarButton.setOnClickListener(v -> saveAvatarToStorage());

        registerLaunchers();

        String username = getIntent().getStringExtra(LoginActivity.EXTRA_USERNAME);
        currentUsername = username;
        loadUserProfile(username);
        updateSwitchButtonLabel();
    }

    private void registerLaunchers() {
        pickImageLauncher = registerForActivityResult(
                new ActivityResultContracts.GetContent(),
                this::handlePickedImage
        );
        permissionLauncher = registerForActivityResult(
                new ActivityResultContracts.RequestPermission(),
                granted -> {
                    if (granted && pendingPermissionCallback != null) {
                        pendingPermissionCallback.run();
                    } else if (!granted) {
                        Toast.makeText(this, "权限被拒绝，无法访问存储", Toast.LENGTH_SHORT).show();
                    }
                    pendingPermissionCallback = null;
                }
        );
    }

    private void requestGallery() {
        if (TextUtils.isEmpty(currentUsername)) {
            Toast.makeText(this, "请先用用户名登录以绑定头像", Toast.LENGTH_SHORT).show();
            return;
        }
        requestPermission(requiredImagePermission(), this::openGalleryPicker);
    }

    @Nullable
    private String requiredImagePermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            return Manifest.permission.READ_MEDIA_IMAGES;
        }
        return Manifest.permission.READ_EXTERNAL_STORAGE;
    }

    private void openGalleryPicker() {
        pickImageLauncher.launch("image/*");
    }

    private void handlePickedImage(@Nullable Uri uri) {
        if (uri == null || TextUtils.isEmpty(currentUsername)) {
            return;
        }
        executor.execute(() -> {
            String fileName = currentUsername + "_avatar_" + System.currentTimeMillis() + ".jpg";
            String storedUri = ImageFileManager.copyFromUri(this, uri, fileName);
            boolean success = storedUri != null && userManager.updateAvatarPath(currentUsername, storedUri);
            UserRecord record = success ? userManager.findByUsername(currentUsername) : null;
            runOnUiThread(() -> {
                if (success) {
                    bindUserRecord(record);
                    Toast.makeText(this, "已保存头像到图库", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(this, "复制头像失败", Toast.LENGTH_SHORT).show();
                }
            });
        });
    }

    private void saveAvatarToStorage() {
        if (TextUtils.isEmpty(currentUsername)) {
            Toast.makeText(this, "请先登录账号再保存头像", Toast.LENGTH_SHORT).show();
            return;
        }
        requestPermission(writeImagePermission(), () -> {
            Bitmap bitmap = captureCurrentAvatarBitmap();
            if (bitmap == null) {
                Toast.makeText(this, "当前头像不可保存", Toast.LENGTH_SHORT).show();
                return;
            }
            saveAvatarInternal(bitmap);
        });
    }

    private void saveAvatarInternal(Bitmap bitmap) {
        executor.execute(() -> {
            try {
                String fileName = currentUsername + "_export_" + System.currentTimeMillis() + ".jpg";
                String storedUri = ImageFileManager.saveBitmap(this, bitmap, fileName);
                runOnUiThread(() -> {
                    if (storedUri != null) {
                        Toast.makeText(this, "已写入存储卡：" + storedUri, Toast.LENGTH_LONG).show();
                    } else {
                        Toast.makeText(this, "写入存储卡失败", Toast.LENGTH_SHORT).show();
                    }
                });
            } finally {
                bitmap.recycle();
            }
        });
    }

    private void loadUserProfile(@Nullable String username) {
        if (TextUtils.isEmpty(username)) {
            welcomeText.setText("欢迎回来, 体验用户!");
            statusText.setText("当前使用 Room 存储");
            phoneText.setText("手机号：--");
            avatarImage.setImageResource(R.mipmap.ic_launcher_round);
            currentUsername = null;
            return;
        }

        executor.execute(() -> {
            UserRecord record = userManager.findByUsername(username);
            runOnUiThread(() -> bindUserRecord(record));
        });
    }

    private void requestPermission(@Nullable String permission, Runnable onGranted) {
        if (permission == null) {
            onGranted.run();
            return;
        }
        if (ContextCompat.checkSelfPermission(this, permission) == PackageManager.PERMISSION_GRANTED) {
            onGranted.run();
        } else {
            pendingPermissionCallback = onGranted;
            permissionLauncher.launch(permission);
        }
    }

    private void toggleBackend() {
        final UserManager.StorageBackend next = userManager.getCurrentBackend() == UserManager.StorageBackend.ROOM
                ? UserManager.StorageBackend.SQLITE
                : UserManager.StorageBackend.ROOM;
        executor.execute(() -> {
            userManager.switchBackend(next);
            UserRecord record = TextUtils.isEmpty(currentUsername)
                    ? null
                    : userManager.findByUsername(currentUsername);
            runOnUiThread(() -> {
                bindUserRecord(record);
                updateSwitchButtonLabel();
                Toast.makeText(this, "已切换到 " + next.name(), Toast.LENGTH_SHORT).show();
            });
        });
    }

    @Nullable
    private String writeImagePermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            return null;
        }
        return Manifest.permission.WRITE_EXTERNAL_STORAGE;
    }

    private void bindUserRecord(@Nullable UserRecord record) {
        if (record == null) {
            welcomeText.setText("欢迎回来, 体验用户!");
            statusText.setText("未在数据库中找到该账号");
            phoneText.setText("手机号：--");
            avatarImage.setImageResource(R.mipmap.ic_launcher_round);
            return;
        }
        currentUsername = record.getUsername();
        welcomeText.setText("欢迎回来, " + record.getUsername() + "!");
        statusText.setText("当前存储: " + userManager.getCurrentBackend().name());
        phoneText.setText("手机号：" + record.getPhone());
        loadAvatar(record.getAvatarPath());
    }

    private void updateSwitchButtonLabel() {
        if (switchBackendButton == null) {
            return;
        }
        if (userManager.getCurrentBackend() == UserManager.StorageBackend.ROOM) {
            switchBackendButton.setText("切换为 SQLite");
        } else {
            switchBackendButton.setText("切换为 Room");
        }
    }

    private void loadAvatar(@Nullable String path) {
        if (TextUtils.isEmpty(path)) {
            avatarImage.setImageResource(R.mipmap.ic_launcher_round);
            return;
        }
        if (path.startsWith("content://")) {
            try {
                java.io.InputStream inputStream = getContentResolver().openInputStream(Uri.parse(path));
                if (inputStream != null) {
                    android.graphics.Bitmap bitmap = BitmapFactory.decodeStream(inputStream);
                    inputStream.close();
                    if (bitmap != null) {
                        avatarImage.setImageBitmap(bitmap);
                        return;
                    }
                }
            } catch (IOException e) {
                // ignore
            }
        } else {
            File avatarFile = new File(path);
            if (avatarFile.exists()) {
                avatarImage.setImageBitmap(BitmapFactory.decodeFile(avatarFile.getAbsolutePath()));
                return;
            }
        }
        avatarImage.setImageResource(R.mipmap.ic_launcher_round);
    }

    @Nullable
    private Bitmap captureCurrentAvatarBitmap() {
        Drawable drawable = avatarImage.getDrawable();
        if (drawable == null) {
            return null;
        }
        if (drawable instanceof BitmapDrawable) {
            Bitmap raw = ((BitmapDrawable) drawable).getBitmap();
            if (raw == null) {
                return null;
            }
            Bitmap.Config config = raw.getConfig() != null ? raw.getConfig() : Bitmap.Config.ARGB_8888;
            return raw.copy(config, false);
        }
        int width = drawable.getIntrinsicWidth();
        int height = drawable.getIntrinsicHeight();
        if (width <= 0) {
            width = avatarImage.getWidth();
        }
        if (height <= 0) {
            height = avatarImage.getHeight();
        }
        if (width <= 0) {
            width = 256;
        }
        if (height <= 0) {
            height = 256;
        }
        Bitmap bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        drawable.setBounds(0, 0, canvas.getWidth(), canvas.getHeight());
        drawable.draw(canvas);
        return bitmap;
    }
}