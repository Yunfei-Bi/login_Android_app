package com.example.login;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.CheckBox;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.login.data.UserRecord;
import com.example.login.storage.prefs.PreferencesStore;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.textfield.TextInputEditText;

import java.util.UUID;
import java.util.concurrent.ExecutorService;

/**
 * 展示手机号+验证码、用户名+密码 两种登录方式的示例
 */
public class LoginActivity extends AppCompatActivity {
    public static final String EXTRA_USERNAME = "extra_username";

    private TextInputEditText etPhone;
    private TextInputEditText etCode;
    private TextInputEditText etUsername;
    private TextInputEditText etPassword;
    private CheckBox cbRememberUsername;
    private CheckBox cbRememberPassword;
    private CheckBox cbAutoLogin;
    private UserManager userManager;
    private ExecutorService executor;
    private PreferencesStore preferencesStore;
    private boolean restoringPrefs;

    /**
     * protected void onCreate(@Nullable Bundle savedInstanceState) 是 Activity 在创建时系统调用的入口，
     * savedInstanceState 里可能带着上一次被销毁前保存的状态。
     * @param savedInstanceState
     */
    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        // 先调用父类实现，保证 Activity 的基础初始化（窗口创建、主题应用等）正确进行。
        super.onCreate(savedInstanceState);
        // 把 res/layout/activity_login.xml 设置为当前界面。
        setContentView(R.layout.activity_login);
        userManager = UserManager.getInstance();
        executor = userManager.getDiskExecutor();
        preferencesStore = PreferencesStore.getInstance(this);

        initViews(); // initViews(); 调用你自定义的方法来查找控件、设置监听、初始化数据等。
        restorePreferences();
    }

    private void initViews() {
        TabLayout tabLayout = findViewById(R.id.tab_layout);
        android.view.View phoneGroup = findViewById(R.id.group_phone_login);
        android.view.View passwordGroup = findViewById(R.id.group_password_login);
        etPhone = findViewById(R.id.et_phone);
        etCode = findViewById(R.id.et_code);
        etUsername = findViewById(R.id.et_username);
        etPassword = findViewById(R.id.et_password);
        MaterialButton btnSendCode = findViewById(R.id.btn_send_code);
        MaterialButton btnPhoneLogin = findViewById(R.id.btn_phone_login);
        MaterialButton btnPasswordLogin = findViewById(R.id.btn_password_login);
        TextView tvForgotPassword = findViewById(R.id.tv_forgot_password);
        TextView tvGoRegister = findViewById(R.id.tv_go_register);
        cbRememberUsername = findViewById(R.id.cb_remember_username);
        cbRememberPassword = findViewById(R.id.cb_remember_password);
        cbAutoLogin = findViewById(R.id.cb_auto_login);

        cbRememberUsername.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (restoringPrefs) {
                return;
            }
            if (!isChecked && cbAutoLogin.isChecked()) {
                cbAutoLogin.setChecked(false);
            }
        });
        cbRememberPassword.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (restoringPrefs) {
                return;
            }
            // 勾选“记住密码”时必须同时记住账号
            if (isChecked && !cbRememberUsername.isChecked()) {
                cbRememberUsername.setChecked(true);
            }
            // 取消“记住密码”时，同时取消自动登录
            if (!isChecked && cbAutoLogin.isChecked()) {
                cbAutoLogin.setChecked(false);
            }
        });
        cbAutoLogin.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (restoringPrefs) {
                return;
            }
            // 自动登录要求同时记住账号和密码
            if (isChecked) {
                if (!cbRememberUsername.isChecked()) {
                    cbRememberUsername.setChecked(true);
                }
                if (!cbRememberPassword.isChecked()) {
                    cbRememberPassword.setChecked(true);
                }
            }
        });

        // TabLayout 选中事件：切换“手机号登录 / 密码登录”两组表单
        tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                // 第 0 个 Tab 显示“手机号登录”，第 1 个 Tab 显示“用户名密码登录”
                boolean showPhone = tab.getPosition() == 0;
                phoneGroup.setVisibility(showPhone ? android.view.View.VISIBLE : android.view.View.GONE);
                passwordGroup.setVisibility(showPhone ? android.view.View.GONE : android.view.View.VISIBLE);
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {
                // no-op
            }

            @Override
            public void onTabReselected(TabLayout.Tab tab) {
                // no-op
            }
        });

        btnSendCode.setOnClickListener(v -> {
            String phone = getTrimmedText(etPhone);
            if (phone.length() != 11) {
                showToast("请输入11位手机号");
                return ;
            }
            showToast("验证码: " +  UserManager.FIXED_SMS_CODE + "(演示用)");
        });

        btnPhoneLogin.setOnClickListener(v -> handlePhoneLogin());
        btnPasswordLogin.setOnClickListener(v -> handlePasswordLogin());
        tvForgotPassword.setOnClickListener(v ->
                startActivity(new Intent(this, ResetPasswordActivity.class))
        );
        tvGoRegister.setOnClickListener(v ->
                startActivity(new Intent(this, RegisterActivity.class))
        );
    }

    private void handlePhoneLogin() {
        String phone = getTrimmedText(etPhone);
        String code = getTrimmedText(etCode);

        if (TextUtils.isEmpty(phone) || TextUtils.isEmpty(code)) {
            showToast("手机号和验证码都不能为空");
            return;
        }

        executor.execute(() -> {
            UserRecord user = userManager.findByPhone(phone);
            boolean success = user != null && UserManager.FIXED_SMS_CODE.equals(code);
            runOnUiThread(() -> {
                if (success) {
                    showToast("登录成功");
                    persistLoginPreferences(user.getUsername());
                    navigateToHome(user.getUsername());
                } else {
                    showToast("验证码错误或手机号未注册");
                }
            });
        });
    }

    private void handlePasswordLogin() {
        String username = getTrimmedText(etUsername);
        String password = getTrimmedText(etPassword);

        if (TextUtils.isEmpty(username) || TextUtils.isEmpty(password)) {
            showToast("用户名和密码都不能为空");
            return;
        }

        executor.execute(() -> {
            boolean success = userManager.verifyUsernamePassword(username, password);
            runOnUiThread(() -> {
                if (success) {
                    showToast("登录成功");
                    persistLoginPreferences(username);
                    navigateToHome(username);
                } else {
                    showToast("用户名或密码错误");
                }
            });
        });
    }

    private void restorePreferences() {
        restoringPrefs = true;
        boolean remember = preferencesStore.isRememberUsername();
        cbRememberUsername.setChecked(remember);
        if (remember) {
            etUsername.setText(preferencesStore.getLastUsername());
        }
        boolean rememberPassword = preferencesStore.isRememberPassword();
        cbRememberPassword.setChecked(rememberPassword);
        if (rememberPassword) {
            etPassword.setText(preferencesStore.getLastPassword());
        }
        boolean autoLogin = preferencesStore.isAutoLogin();
        cbAutoLogin.setChecked(autoLogin);
        restoringPrefs = false;

        if (autoLogin) {
            String savedUsername = preferencesStore.getLastUsername();
            String token = preferencesStore.getLoginToken();
            if (!TextUtils.isEmpty(savedUsername) && !TextUtils.isEmpty(token)) {
                showToast("检测到自动登录设置，正在跳转...");
                navigateToHome(savedUsername);
            }
        }
    }

    private void persistLoginPreferences(String username) {
        boolean remember = cbRememberUsername.isChecked();
        boolean rememberPassword = cbRememberPassword.isChecked();
        boolean autoLogin = cbAutoLogin.isChecked();
        preferencesStore.setRememberUsername(remember);
        if (remember) {
            preferencesStore.setLastUsername(username);
        }
        preferencesStore.setRememberPassword(rememberPassword);
        if (!rememberPassword) {
            preferencesStore.clearLastPassword();
        } else {
            // 仅在用户名密码登录场景下才有密码可记，这里从输入框读取
            String currentPassword = getTrimmedText(etPassword);
            preferencesStore.setLastPassword(currentPassword);
        }
        preferencesStore.setAutoLogin(autoLogin);
        if (autoLogin) {
            preferencesStore.setLoginToken(UUID.randomUUID().toString());
        }
    }

    private void navigateToHome(String username) {
        Intent intent = new Intent(this, MainActivity.class);
        intent.putExtra(EXTRA_USERNAME, username);
        startActivity(intent);
        finish();
    }

    private static String getTrimmedText(TextInputEditText editText) {
        return editText == null || editText.getText() == null
                ? ""
                : editText.getText().toString().trim();
    }

    private void showToast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }
}
