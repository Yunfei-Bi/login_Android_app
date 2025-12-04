package com.example.login;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import java.util.concurrent.ExecutorService;

public class RegisterActivity extends AppCompatActivity {

    private TextInputEditText etUsername;
    private TextInputEditText etPhone;
    private TextInputEditText etPassword;
    private TextInputEditText etConfirmPassword;
    private UserManager userManager;
    private ExecutorService executor;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView((R.layout.activity_register));

        userManager = UserManager.getInstance();
        executor = userManager.getDiskExecutor();

        etUsername = findViewById(R.id.et_register_username);
        etPhone = findViewById(R.id.et_register_phone);
        etPassword = findViewById(R.id.et_register_password);
        etConfirmPassword = findViewById(R.id.et_register_confirm_password);
        MaterialButton btnSubmit = findViewById(R.id.btn_register_submit);

        btnSubmit.setOnClickListener(v -> handleRegister());
    }

    private void handleRegister() {
        String username = getTrimmedText(etUsername);
        String phone = getTrimmedText(etPhone);
        String password = getTrimmedText(etPassword);
        String confirmPassword = getTrimmedText(etConfirmPassword);

        if (TextUtils.isEmpty(username) || TextUtils.isEmpty(phone)
                || TextUtils.isEmpty(password) || TextUtils.isEmpty(confirmPassword)) {
            showToast("请填写完整信息");
            return ;
        }

        if (phone.length() != 11) {
            showToast("手机号需为11位");
            return ;
        }

        if (!password.equals(confirmPassword)) {
            showToast("两次输入密码不一致");
            return ;
        }

        executor.execute(() -> {
            UserManager.RegisterResult result = userManager.registerUser(username, password, phone);
            runOnUiThread(() -> handleRegisterResult(result));
        });
    }

    private void handleRegisterResult(UserManager.RegisterResult result) {
        if (result == UserManager.RegisterResult.SUCCESS) {
            showToast("注册成功，请返回登陆");
            finish();
        } else if (result == UserManager.RegisterResult.DUP_USERNAME) {
            showToast("用户名已存在，请换一个");
        } else if (result == UserManager.RegisterResult.DUP_PHONE) {
            showToast("手机号已注册，请直接登录");
        } else {
            showToast("未知错误");
        }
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
