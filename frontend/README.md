# 「随记」前端 (Android · Java + XML)

## 环境
- Android Studio（最新稳定版）
- JDK 17（Android Studio 自带）
- 一个 Android 模拟器（API 24+）

## 打开与运行
1. Android Studio → **Open** → 选择本 `frontend` 目录（识别为 Gradle 工程）。
   首次打开会自动下载 Gradle 与依赖，请耐心等待。
2. 确保**后端已启动**（见 `../backend/README.md`）。
3. 后端地址在 [`RetrofitClient.java`](app/src/main/java/com/suiji/app/net/RetrofitClient.java) 配置：
   - 模拟器访问本机后端：`http://10.0.2.2:8080/`（默认，无需改）
   - 真机：改成电脑局域网 IP，如 `http://192.168.1.x:8080/`
4. 运行到模拟器/真机。

## 已实现
- 登录 / 注册页（启动页，登录态存 SharedPreferences）
- 底部导航五个 Tab
- **首页**：今日概览 + 自然语言输入 → 调用 `/api/parse` → 展示解析出的多条记录 ★核心
- 网络层 Retrofit + Gson

## 待实现（结构已就绪，按首页模式扩展）
- 记账 / 健康 / 学习 三个 Tab 的列表与图表（MPAndroidChart 依赖已加）
- 「我的」页用户信息与退出登录
- Room 本地缓存（依赖已加，体现双持久化）
- 记录的编辑/删除交互

## 目录
```
app/src/main/
├── java/com/suiji/app/
│   ├── model/   ApiRecord, AuthModels
│   ├── net/     ApiService, RetrofitClient
│   ├── util/    Session
│   └── ui/      LoginActivity, MainActivity, PlaceholderFragment, home/HomeFragment
├── res/layout/  activity_login / activity_main / fragment_home / fragment_placeholder
├── res/menu/    bottom_nav
└── res/values/  strings / colors / themes
```
