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
4. **自动登录**：勾选"自动登录"后会触发"记住账号"并持久化一个伪 token；下次启动直接跳转主页。

### 项目架构

```
┌─────────────────────────────────────────────────────────────────┐
│                        应用入口层                                 │
│  ┌──────────────────────────────────────────────────────────┐  │
│  │ LoginDemoApp.java                                         │  │
│  │ 数据来源: 系统启动 Application                            │  │
│  │ 处理方法: onCreate() 初始化 UserManager, 预置演示数据        │  │
│  │ 数据流向: → UserManager.init() → UserManager.seedDemoData()│
│  └──────────────────────────────────────────────────────────┘  │
└────────────────────────────┬────────────────────────────────────┘
                             │
                             ▼
┌─────────────────────────────────────────────────────────────────┐
│                          UI 层                                   │
│  ┌──────────────────────────────────────────────────────────┐  │
│  │ LoginActivity.java                                         │  │
│  │ 数据来源: 用户输入(用户名/密码/手机号/验证码)                │  │
│  │          PreferencesStore(记住账号/密码/自动登录)           │  │
│  │ 处理方法: handlePhoneLogin(), handlePasswordLogin()         │  │
│  │          restorePreferences(), persistLoginPreferences()   │  │
│  │ 数据流向: → UserManager.verifyUsernamePassword()          │  │
│  │          → UserManager.findByPhone()                      │  │
│  │          → PreferencesStore (保存登录偏好)                │  │
│  │          → MainActivity (跳转主页)                         │  │
│  └──────────────────────────────────────────────────────────┘  │
│  ┌──────────────────────────────────────────────────────────┐  │
│  │ RegisterActivity.java                                    │  │
│  │ 数据来源: 用户输入(用户名/手机号/密码/确认密码)             │  │
│  │ 处理方法: handleRegister() 验证输入, 调用注册接口           │  │
│  │ 数据流向: → UserManager.registerUser()                   │  │
│  │          → Repository → 数据库 (写入新用户)                │  │
│  └──────────────────────────────────────────────────────────┘  │
│  ┌──────────────────────────────────────────────────────────┐  │
│  │ ResetPasswordActivity.java                               │  │
│  │ 数据来源: 用户输入(手机号/验证码/新密码)                    │  │
│  │ 处理方法: handleReset() 验证手机号和验证码                  │  │
│  │ 数据流向: → UserManager.hasPhone()                        │  │
│  │          → UserManager.updatePasswordByPhone()            │  │
│  │          → Repository → 数据库 (更新密码)                  │  │
│  └──────────────────────────────────────────────────────────┘  │
│  ┌──────────────────────────────────────────────────────────┐  │
│  │ MainActivity.java                                        │  │
│  │ 数据来源: Intent(用户名) / UserManager(用户信息)          │  │
│  │          相册URI / ImageView Bitmap                       │  │
│  │ 处理方法: loadUserProfile(), handlePickedImage()          │  │
│  │          saveAvatarToStorage(), toggleBackend()           │  │
│  │ 数据流向: → UserManager.findByUsername()                 │  │
│  │          → ImageFileManager.copyFromUri() (保存头像)      │  │
│  │          → ImageFileManager.saveBitmap() (导出头像)       │  │
│  │          → UserManager.updateAvatarPath() (更新路径)     │  │
│  │          → UserManager.switchBackend() (切换存储)         │  │
│  └──────────────────────────────────────────────────────────┘  │
│  ┌──────────────────────────────────────────────────────────┐  │
│  │ ExternalDataActivity.java                                │  │
│  │ 数据来源: UserContentProvider (通过 ContentResolver)      │  │
│  │ 处理方法: 查询用户数据, 展示在 RecyclerView                │  │
│  │ 数据流向: → ContentResolver.query()                      │  │
│  │          → UserContentProvider → Room数据库               │  │
│  └──────────────────────────────────────────────────────────┘  │
│  ┌──────────────────────────────────────────────────────────┐  │
│  │ GalleryActivity.java                                     │  │
│  │ 数据来源: GalleryReader (通过 ContentProvider)            │  │
│  │ 处理方法: 读取相册图片, 展示大图                            │  │
│  │ 数据流向: → GalleryReader → 系统相册                      │  │
│  └──────────────────────────────────────────────────────────┘  │
└────────────────────────────┬────────────────────────────────────┘
                             │
                             ▼
┌─────────────────────────────────────────────────────────────────┐
│                      业务逻辑层                                   │
│  ┌──────────────────────────────────────────────────────────┐  │
│  │ UserManager.java                                         │  │
│  │ 数据来源: UI层调用 (用户名/密码/手机号/头像路径)            │  │
│  │ 处理方法: registerUser(), verifyUsernamePassword()        │  │
│  │          verifyPhoneCode(), updatePasswordByPhone()      │  │
│  │          updateAvatarPath(), switchBackend()              │  │
│  │          (所有操作通过单线程执行器执行)                     │  │
│  │ 数据流向: → activeRepository (RoomUserRepository 或      │  │
│  │             LegacyUserRepository)                        │  │
│  │          → 数据库查询/更新操作                              │  │
│  └──────────────────────────────────────────────────────────┘  │
└────────────────────────────┬────────────────────────────────────┘
                             │
                             ▼
┌─────────────────────────────────────────────────────────────────┐
│                      数据访问层                                   │
│  ┌──────────────────────────────────────────────────────────┐  │
│  │ data/UserRepository.java (接口)                          │  │
│  │ 数据来源: UserManager 调用                               │  │
│  │ 处理方法: registerUser(), findByUsername(), findByPhone()│  │
│  │          updatePasswordByPhone(), updateAvatarPath()    │  │
│  │ 数据流向: → 具体实现类 (RoomUserRepository/Legacy...)    │  │
│  └──────────────────────────────────────────────────────────┘  │
│  ┌────────────────────────┐  ┌────────────────────────┐        │
│  │ data/room/             │  │ data/sqlite/           │        │
│  │ RoomUserRepository.java│  │ LegacyUserRepository   │        │
│  │ 数据来源: UserManager  │  │ .java                  │        │
│  │ 处理方法: 通过 UserDao   │  │ 数据来源: UserManager  │        │
│  │          执行 Room 操作 │  │ 处理方法: 通过 SQLite   │        │
│  │ 数据流向: → UserDao     │  │          直接操作数据库 │        │
│  │          → LoginDatabase│  │ 数据流向: → LegacyDao  │        │
│  │          → SQLite DB    │  │          → SQLite DB   │        │
│  └───────────┬────────────┘  └───────────┬────────────┘        │
└──────────────┼────────────────────────────┼─────────────────────┘
               │                            │
               ▼                            ▼
┌──────────────────────────────┐  ┌──────────────────────────────┐
│      Room 存储层              │  │    SQLite 存储层              │
│  ┌────────────────────────┐  │  │  ┌────────────────────────┐  │
│  │ data/room/             │  │  │  │ data/sqlite/          │  │
│  │ UserEntity.java        │  │  │  │ LegacyLoginDbHelper   │  │
│  │ - 数据模型定义          │  │  │  │ - 数据库创建/升级      │  │
│  │ UserDao.java           │  │  │  │ LegacyDao.java        │  │
│  │ - @Query/@Insert/@Update│  │  │  │ - 原生 SQL 操作      │  │
│  │ LoginDatabase.java     │  │  │  │                        │  │
│  │ - Room 数据库实例       │  │  │  │                        │  │
│  │ 数据来源: Repository    │  │  │  │ 数据来源: Repository  │  │
│  │ 处理方法: Room 注解操作  │  │  │  │ 处理方法: SQL 语句     │  │
│  │ 数据流向: → SQLite DB   │  │  │  │ 数据流向: → SQLite DB │  │
│  └───────────┬────────────┘  │  │  └───────────┬───────────┘  │
│              │                │  │              │                │
│              ▼                │  │              ▼                │
│    SQLite Database 文件        │  │    SQLite Database 文件      │
│    (app数据库目录)              │  │    (app数据库目录)              │
└──────────────────────────────┘  └──────────────────────────────┘

┌─────────────────────────────────────────────────────────────────┐
│                      其他存储层                                   │
│  ┌──────────────────────────────────────────────────────────┐  │
│  │ storage/prefs/PreferencesStore.java                      │  │
│  │ 数据来源: LoginActivity (用户勾选/输入)                   │  │
│  │ 处理方法: setRememberUsername(), setLastUsername()        │  │
│  │          setRememberPassword(), setLastPassword()        │  │
│  │          setAutoLogin(), setLoginToken()                 │  │
│  │ 数据流向: → SharedPreferences (XML文件存储)              │  │
│  │          ← SharedPreferences (读取时)                    │  │
│  └──────────────────────────────────────────────────────────┘  │
│  ┌──────────────────────────────────────────────────────────┐  │
│  │ storage/image/ImageFileManager.java                       │  │
│  │ 数据来源: MainActivity (相册URI / Bitmap)                 │  │
│  │ 处理方法: copyFromUri() - 从相册复制图片                   │  │
│  │          saveBitmap() - 保存 Bitmap 到文件                 │  │
│  │ 数据流向: → 外部存储目录                                   │  │
│  │          (Android/data/com.example.login/files/Pictures/)│  │
│  │          → 返回文件路径给调用者                            │  │
│  └──────────────────────────────────────────────────────────┘  │
└─────────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────────┐
│                    ContentProvider 层                             │
│  ┌──────────────────────────────────────────────────────────┐  │
│  │ provider/UserContentProvider.java                         │  │
│  │ 数据来源: ContentResolver.query() (其他应用/本应用调用)    │  │
│  │ 处理方法: query() - 查询用户数据(不含密码)                  │  │
│  │          getType() - 返回 MIME 类型                        │  │
│  │ 数据流向: → LoginDatabase.userDao().getAllUsers()         │  │
│  │          → LoginDatabase.userDao().findById()             │  │
│  │          → 构建 MatrixCursor 返回给调用者                  │  │
│  └──────────────────────────────────────────────────────────┘  │
│  ┌──────────────────────────────────────────────────────────┐  │
│  │ provider/UserProviderContract.java                        │  │
│  │ - 定义 AUTHORITY, URI, 列名常量                            │  │
│  │ provider/GalleryReader.java                               │  │
│  │ - 封装相册数据读取逻辑                                      │  │
│  │ provider/UserDataReader.java                              │  │
│  │ - 封装用户数据读取逻辑                                      │  │
│  └──────────────────────────────────────────────────────────┘  │
└─────────────────────────────────────────────────────────────────┘

完整数据流示例：

1. 用户注册流程:
   用户输入 → RegisterActivity → UserManager.registerUser() 
   → RoomUserRepository.registerUser() → UserDao.insert() 
   → LoginDatabase → SQLite 数据库文件

2. 用户登录流程:
   用户输入 → LoginActivity → UserManager.verifyUsernamePassword()
   → RoomUserRepository.findByUsername() → UserDao.findByUsername()
   → LoginDatabase → SQLite 数据库文件 → 返回 UserRecord
   → PreferencesStore.setLastUsername() → SharedPreferences
   → MainActivity (显示用户信息)

3. 头像保存流程:
   相册选择 → MainActivity.handlePickedImage() 
   → ImageFileManager.copyFromUri() → 外部存储文件
   → UserManager.updateAvatarPath() → RoomUserRepository.updateAvatarPath()
   → UserDao.updateAvatarPath() → 数据库更新头像路径

4. 外部应用读取数据:
   其他应用 → ContentResolver.query(UserProviderContract.USERS_URI)
   → UserContentProvider.query() → LoginDatabase.userDao().getAllUsers()
   → 返回 Cursor (不含密码字段)

文件路径说明：
  所有 Java 文件位于: app/src/main/java/com/example/login/
  - UI 层: LoginActivity.java, RegisterActivity.java, ResetPasswordActivity.java,
          MainActivity.java, ExternalDataActivity.java, GalleryActivity.java
  - 业务层: UserManager.java
  - 数据层: data/UserRepository.java, data/UserRecord.java
  - Room: data/room/UserEntity.java, data/room/UserDao.java,
         data/room/LoginDatabase.java, data/room/RoomUserRepository.java
  - SQLite: data/sqlite/LegacyLoginDbHelper.java, data/sqlite/LegacyDao.java,
           data/sqlite/LegacyUserRepository.java
  - 存储: storage/prefs/PreferencesStore.java, storage/image/ImageFileManager.java
  - Provider: provider/UserContentProvider.java, provider/UserProviderContract.java,
             provider/GalleryReader.java, provider/UserDataReader.java
```

### 关键文件

- `app/build.gradle.kts`：启用 Java 17、Room/SQLite/Preference 依赖。
- `LoginDemoApp.java`：`Application` 入口，初始化 `UserManager` 并预置演示账号。
- `UserManager.java`：集中切换 Room / SQLite 仓库，实现 demo 账号预置。
- `LoginActivity.java`：处理 SharedPreferences、自动登录、两种登录方式。
- `MainActivity.java`：头像展示、外部存储操作、仓库切换。
- `storage/image/ImageFileManager.java`：封装外部目录文件复制/保存逻辑。

### 权限

Manifest 中声明了 `READ_MEDIA_IMAGES`（Android 13+）、`READ/WRITE_EXTERNAL_STORAGE`（Android 12-）等权限。运行时会按需申请，拒绝后相应功能会提示失败，可在系统设置中重新授权。