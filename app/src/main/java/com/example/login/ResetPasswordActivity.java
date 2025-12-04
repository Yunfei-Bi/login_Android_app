package com.example.login;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import java.util.concurrent.ExecutorService;


public class ResetPasswordActivity extends AppCompatActivity {
    private TextInputEditText etPhone;
    private TextInputEditText etCode;
    private TextInputEditText etNewPassword;
    private UserManager userManager;
    private ExecutorService executor;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reset_password);

        userManager = UserManager.getInstance();
        executor = userManager.getDiskExecutor();

        etPhone = findViewById(R.id.et_reset_phone);
        etCode = findViewById(R.id.et_reset_code);
        etNewPassword=findViewById(R.id.et_reset_new_password);
        MaterialButton btnSendCode = findViewById(R.id.btn_reset_send_code);
        MaterialButton btnConfirm = findViewById(R.id.btn_reset_confirm);

        btnSendCode.setOnClickListener(v -> {
            String phone = getTrimmedText(etPhone);
            if (phone.length() != 11) {
                showToast("请输入11位手机号");
                return ;
            }
            showToast("验证码: " + UserManager.FIXED_SMS_CODE + "(演示用)");
        });

        btnConfirm.setOnClickListener(v -> handleReset());
    }

    private void handleReset() {
        String phone = getTrimmedText(etPhone);
        String code = getTrimmedText(etCode);
        String newPassword = getTrimmedText(etNewPassword);

        if (TextUtils.isEmpty(phone) || TextUtils.isEmpty(code) || TextUtils.isEmpty(newPassword)) {
            showToast("手机号、验证码、新密码都不能为空");
            return ;
        }

        executor.execute(() -> {
            boolean hasPhone = userManager.hasPhone(phone);
            boolean codeValid = UserManager.FIXED_SMS_CODE.equals(code);
            if (!hasPhone || !codeValid) {
                runOnUiThread(() -> {
                    if (!hasPhone) {
                        showToast("手机号未注册，请先注册账号");
                    } else {
                        showToast("验证码错误");
                    }
                });
                return;
            }
            boolean updated = userManager.updatePasswordByPhone(phone, newPassword);
            runOnUiThread(() -> {
                if (updated) {
                    showToast("密码重置成功，请使用新密码登录");
                    finish();
                } else {
                    showToast("密码重置失败，请稍后再试");
                }
            });
        });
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
 