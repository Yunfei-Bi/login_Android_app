package com.example.login;

import android.app.Application;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;

/**
 * Application 入口：初始化 UserManager 并预置演示数据。
 */
public final class LoginDemoApp extends Application {

    private ScheduledExecutorService executorService;

    @Override
    public void onCreate() {
        super.onCreate();
        executorService = Executors.newSingleThreadScheduledExecutor();
        UserManager.init(this);
        executorService.execute(new Runnable() {
            @Override
            public void run() {
                UserManager.seedDemoData();
            }
        });
    }
}

