This is a Kotlin Multiplatform project targeting Desktop (JVM).

* [/composeApp](./composeApp/src) is for code that will be shared across your Compose Multiplatform applications.
  It contains several subfolders:
  - [commonMain](./composeApp/src/commonMain/kotlin) is for code that’s common for all targets.
  - Other folders are for Kotlin code that will be compiled for only the platform indicated in the folder name.
    For example, if you want to use Apple’s CoreCrypto for the iOS part of your Kotlin app,
    the [iosMain](./composeApp/src/iosMain/kotlin) folder would be the right place for such calls.
    Similarly, if you want to edit the Desktop (JVM) specific part, the [jvmMain](./composeApp/src/jvmMain/kotlin)
    folder is the appropriate location.

### Build and Run Desktop (JVM) Application

To build and run the development version of the desktop app, use the run configuration from the run widget
in your IDE’s toolbar or run it directly from the terminal:
- on macOS/Linux
  ```shell
  ./gradlew :composeApp:run
  ```
- on Windows
  ```shell
  .\gradlew.bat :composeApp:run
  ```

---

Learn more about [Kotlin Multiplatform](https://www.jetbrains.com/help/kotlin-multiplatform-dev/get-started.html)…

首次启动会自动创建默认管理员账号：
- 邮箱：admin@wedesktop.com
- 密码：admin123


我想使用Kotlin Multiplatform 架构创作一个项目，它 是一个使用现代技术栈构建的桌面应用程序，采用 Kotlin 语言和 Jetpack Compose UI 框架，支持多平台部署。

功能模块规划：
├── 用户管理模块
│   ├── 用户登录/注册
│   └── 用户偏好设置
├── 数据持久化模块
│   ├── 本地数据库（如 SQLite）
│   └── 配置文件管理
├── 网络请求模块
│   ├── API 客户端
│   └── 数据缓存
├── 日志模块
│   ├── 本地日志记录
│   └── 错误追踪
└── 国际化模块
├── 多语言支持
└── 主题切换

- Fortune calculation features (Tarot cards, Zodiac signs, I Ching/Ba Gua)
- Local database persistence (SQLite via Exposed or SQLDelight)
- Network API integration (Ktor Client)
- Real authentication system



/team 3:executor "使用Kotlin Multiplatform + Compose Desktop 这一套架构，实现桌面客户端（占卜/运势计算应用）
大概想法是有 账户系统（登录 / 注册），
本地数据库（缓存 / 用户配置 / 历史记录），
网络通信（同步用户信息），
日志系统，
运势计算核心（塔罗 + 星座 + 天干地支测算），
UI界面（Compose Desktop）"