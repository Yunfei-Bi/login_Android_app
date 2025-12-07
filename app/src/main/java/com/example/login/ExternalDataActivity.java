package com.example.login;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.login.data.UserRecord;
import com.example.login.provider.UserDataReader;
import com.example.login.provider.UserProviderContract;

import java.util.List;
import java.util.concurrent.ExecutorService;

/**
 * 演示从其他应用的ContentProvider读取数据的Activity
 */
public class ExternalDataActivity extends AppCompatActivity {

    private EditText authorityEditText;
    private Button queryButton;
    private TextView resultTextView;
    private UserManager userManager;
    private ExecutorService executor;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_external_data);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        userManager = UserManager.getInstance();
        executor = userManager.getDiskExecutor();

        authorityEditText = findViewById(R.id.edit_authority);
        queryButton = findViewById(R.id.btn_query);
        resultTextView = findViewById(R.id.text_result);

        // 默认设置为当前应用的authority，作为示例
        authorityEditText.setText(UserProviderContract.AUTHORITY);
        authorityEditText.setHint("输入ContentProvider的authority，例如：com.example.login.provider");

        queryButton.setOnClickListener(v -> queryExternalData());

        // 添加一个按钮来查询当前应用自己的数据（作为示例）
        Button querySelfButton = findViewById(R.id.btn_query_self);
        if (querySelfButton != null) {
            querySelfButton.setOnClickListener(v -> {
                authorityEditText.setText(UserProviderContract.AUTHORITY);
                queryExternalData();
            });
        }
    }

    private void queryExternalData() {
        String authority = authorityEditText.getText().toString().trim();
        if (TextUtils.isEmpty(authority)) {
            Toast.makeText(this, "请输入authority", Toast.LENGTH_SHORT).show();
            return;
        }

        queryButton.setEnabled(false);
        resultTextView.setText("正在查询...");

        executor.execute(() -> {
            try {
                UserDataReader reader = new UserDataReader(this, authority);
                
                // 检查ContentProvider是否可用
                if (!reader.isProviderAvailable()) {
                    runOnUiThread(() -> {
                        resultTextView.setText("错误：无法访问指定的ContentProvider\n" +
                                "请确保：\n" +
                                "1. 目标应用已安装\n" +
                                "2. authority正确\n" +
                                "3. ContentProvider已正确配置并exported=true");
                        queryButton.setEnabled(true);
                    });
                    return;
                }

                // 查询所有用户
                List<UserRecord> users = reader.getAllUsers();

                runOnUiThread(() -> {
                    if (users.isEmpty()) {
                        resultTextView.setText("查询成功，但没有找到用户数据");
                    } else {
                        StringBuilder sb = new StringBuilder();
                        sb.append("查询成功！找到 ").append(users.size()).append(" 个用户：\n\n");
                        for (UserRecord user : users) {
                            sb.append("ID: ").append(user.getId()).append("\n");
                            sb.append("用户名: ").append(user.getUsername()).append("\n");
                            sb.append("手机号: ").append(user.getPhone()).append("\n");
                            if (user.getAvatarPath() != null) {
                                sb.append("头像: ").append(user.getAvatarPath()).append("\n");
                            }
                            sb.append("---\n");
                        }
                        resultTextView.setText(sb.toString());
                    }
                    queryButton.setEnabled(true);
                });
            } catch (Exception e) {
                runOnUiThread(() -> {
                    resultTextView.setText("查询失败：" + e.getMessage());
                    queryButton.setEnabled(true);
                    e.printStackTrace();
                });
            }
        });
    }
}

