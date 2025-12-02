package com.example.login;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;


public class ResetPasswordActivity extends AppCompatActivity {
    private TextInputEditText etPhone;
    private TextInputEditText etCode;
    private TextInputEditText etNewPassword;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reset_password);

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

        UserManager manager = UserManager.getInstance();
        if (!manager.hasPhone(phone)) {
            showToast("手机号未注册，请先注册账号");
            return ;
        }

        if (!UserManager.FIXED_SMS_CODE.equals(code)) {
            showToast("验证码错误");
            return ;
        }

        manager.updaetPasswordByPhone(phone, newPassword);
        showToast("密码重置成功，请使用新密码登录");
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
 