package com.example.login;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this); // 开启沉浸式/边倒边

        // 作用：把 res/layout/activity_main.xml 这个布局文件设置为当前 Activity 显示的界面。
        setContentView(R.layout.activity_main);

        /*
        findViewById(R.id.main):
        找到布局里 id="main" 的那个 View，一般是根布局（例如 ConstraintLayout / LinearLayout 等）。

        ViewCompat.setOnApplyWindowInsetsListener(..., (v, insets) -> { ... }):
        给这个 View 设置一个监听器，当系统窗口插入（WindowInsets）变化时会回调这里的 Lambda。

        Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars()):
        从 insets 里拿到“系统栏”（状态栏 + 导航栏）的安全区域大小，得到一个 Insets 对象，里面包含 left/top/right/bottom 四个边的数值。

        v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
        把这些数值设置为这个根 View 的 padding，也就是说：
        顶部 padding = 状态栏高度
        底部 padding = 导航栏高度
        左右同理（如果有手势区或侧边栏等）
         */
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        TextView welcomeText = findViewById(R.id.text_welcome);
        String username = getIntent().getStringExtra(LoginActivity.EXTRA_USERNAME);
        if (TextUtils.isEmpty(username)) {
            username = "体验用户";
        }
        welcomeText.setText("欢迎回来, " + username + "!");

        Button logoutButton = findViewById(R.id.btn_logout);
        logoutButton.setOnClickListener(v -> {
            Intent intent = new Intent(this, LoginActivity.class);

            /*
            这行是在启动 LoginActivity 之前，给 Intent 加两个启动标志：
            Intent.FLAG_ACTIVITY_CLEAR_TOP：如果返回栈里已经有 LoginActivity，就把它上面的所有 Activity 全部移除，再重用栈里现有的那个 LoginActivity。
            Intent.FLAG_ACTIVITY_NEW_TASK：让 LoginActivity 以新任务（task）方式启动，通常用在想清空当前栈、重新回到某个入口界面时。
            组合效果：不管当前栈里有多少界面，都会把 LoginActivity 之上的界面清掉，并用一个新的任务来展示 LoginActivity，避免用户按返回时回到旧页面。
             */
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish();
        });
    }
}