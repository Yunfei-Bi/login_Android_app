## android app 上手
一开始用的**android studio**，真恶心啊，动不动电脑就死机
今晚上忍不下去了，换了**mumu模拟器**，切个开发者模式，直接ok了
以后应该不会碰**android studio**了

### 环境配置
- jdk17
- gradle = 8.13.1
- Android sdk (adb = 36.0.0)
- mumu-小米机型，14 Ultra

### 构建指令
'''bash
.\gradlew clean

.\gradlew assembleDebug

.\gradlew installDebug
'''

### 效果展示

![登录页面](image/3a123f6d-d62d-46d4-b0b4-ea25553fee9d.png)

![注册页面](image/9e45f667-aa5e-4699-9b53-6ed2f3da2852.png)

![重置密码](image/d273bdf6-3f74-4668-9c6a-590da047faca.png)

![登录成功主页](image/8bb84b6a-bb4f-4791-a62e-1ad4bccbaa8a.png)

### 存储相关特性（全部 Java 实现）

- **Room 用户库**：`data/room` 下定义 `UserEntity`/`UserDao`/`LoginDatabase`，`RoomUserRepository` 提供注册、密码校验、头像路径更新等 API，`UserManager` 默认使用。
- **原生 SQLite 演示**：`data/sqlite` 下的 `LegacyLoginDbHelper` + `LegacyUserRepository` 复刻同样的 CRUD，在主页点击“切换为 SQLite / 切换为 Room”即可实时对比两种实现。
- **SharedPreferences**：`storage/prefs/PreferencesStore` 维护 `remember_username`、`remember_password`、`auto_login`、`login_token` 等键。登录页提供“记住账号 / 记住密码 / 自动登录”勾选框，自动填充上次账号和密码，并在勾选自动登录时直接跳过登录页（仅 demo 用途，真实项目应避免明文存储密码，建议改为 token 或加密存储）。
- **外部存储读写图片**：主页新增“从相册选择头像”“保存头像到存储卡”按钮。`storage/image/ImageFileManager` 将图片写入 app 专属外部目录 `Android/data/com.example.login/files/Pictures/LoginDemo/`，既能复制相册图片到该目录（B），也能把当前头像另存（A），并把文件路径同步到数据库。

### 主要交互说明

1. **用户管理**：所有界面都通过 `UserManager` 的单线程执行器在后台线程访问数据库，避免 UI 阻塞。
2. **登录流程**：注册成功后可使用用户名/密码或手机号/验证码登录；验证码固定为 `123456`（演示用）。
3. **头像操作**：首次点击“从相册选择头像”“保存头像到存储卡”会提示授予 `READ_MEDIA_IMAGES/READ_EXTERNAL_STORAGE` 或写权限。选择头像后会写入数据库并立即刷新 UI；保存头像会把当前 `ImageView` 内容导出到 `Pictures/LoginDemo/`，可通过 `adb pull /sdcard/Android/data/com.example.login/files/Pictures/LoginDemo` 查看。
4. **自动登录**：勾选“自动登录”后会触发“记住账号”并持久化一个伪 token；下次启动直接跳转主页。

### 关键文件

- `app/build.gradle.kts`：启用 Java 17、Room/SQLite/Preference 依赖。
- `LoginDemoApp.java`：`Application` 入口，初始化 `UserManager` 并预置演示账号。
- `UserManager.java`：集中切换 Room / SQLite 仓库，实现 demo 账号预置。
- `LoginActivity.java`：处理 SharedPreferences、自动登录、两种登录方式。
- `MainActivity.java`：头像展示、外部存储操作、仓库切换。
- `storage/image/ImageFileManager.java`：封装外部目录文件复制/保存逻辑。

### 权限

Manifest 中声明了 `READ_MEDIA_IMAGES`（Android 13+）、`READ/WRITE_EXTERNAL_STORAGE`（Android 12-）等权限。运行时会按需申请，拒绝后相应功能会提示失败，可在系统设置中重新授权。