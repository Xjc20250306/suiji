# 随记 · AI 自然语言生活记录助手

一款以**自然语言**为核心交互的 Android 生活记录应用。用户用一句话描述当天的事，借助**大语言模型**自动识别其中的消费、饮食、运动、学习等信息，抽取结构化数据并分类入库，再进行统一的可视化与统计分析。

> 示例：输入「中午吃了碗牛肉面25块，下午跑了3公里，晚上学了2小时英语」
> → AI 自动拆解为 **4 条记录**：💰消费25元　🍜饮食650kcal　🏃跑步3km　📚学习120分钟

## ✨ 功能特性

- **一句话记录（核心）**：自然语言 → 多类型结构化记录，自动入库
- **记账**：支出明细 + 分类饼图 + 合计
- **健康**：饮食/运动记录 + 摄入/消耗热量汇总 + **AI 今日健康分析与建议**
- **学习**：学习记录 + 累计时长
- **今日概览 / 历史**：当日四类汇总、最近 7 天每日趋势
- **用户中心**：注册登录、修改昵称/密码、5 套主题色切换

## 🛠 技术栈

| 端 | 技术 |
|----|------|
| 前端 | Android 原生（Java + XML）、Retrofit、MPAndroidChart、Material Design |
| 后端 | Spring Boot 3、Spring Data JPA |
| 数据库 | MySQL 8 |
| 大模型 | OpenAI 兼容协议（默认通义千问 qwen-plus，可切豆包等） |

## 🧱 架构

```
Android (Java+XML)  ──REST/HTTP──▶  Spring Boot  ──JDBC──▶  MySQL
   Retrofit / 图表                  Controller/Service        持久化
                                         └── LlmClient ──▶ 大模型(千问/豆包)
```

## 📁 项目结构

```
.
├── backend/           Spring Boot 后端
│   └── src/main/java/com/suiji/
│       ├── controller/   控制层（Auth/Parse/Record/Stats/Analysis/User）
│       ├── service/      业务层（ParseService / AnalysisService / LlmClient ...）
│       ├── entity/       实体（User / Record）
│       ├── repository/   持久层（JPA）
│       └── dto/          数据传输对象
└── frontend/          Android 前端
    └── app/src/main/
        ├── java/com/suiji/app/   ui / net / model / util
        └── res/                  layout / values / menu
```

## 🚀 运行方式

### 后端（IntelliJ IDEA）
1. 安装并启动 MySQL 8，记下 root 密码。
2. 修改 `backend/src/main/resources/application.yml` 中 `spring.datasource.password` 为你的密码。
3. 设置大模型 API Key 环境变量（不要写进代码）：
   ```
   LLM_API_KEY=你的key      # 通义千问：https://bailian.console.aliyun.com 创建
   ```
4. 运行 `SuijiApplication`，默认端口 `8081`，首次启动自动建库建表。

### 前端（Android Studio）
1. 用 Android Studio 打开 `frontend`，等待 Gradle 同步。
2. 后端地址见 `RetrofitClient.java`：模拟器用 `http://10.0.2.2:8081/`，真机改为电脑局域网 IP。
3. 启动模拟器（API 24+），保持后端运行，Run 'app'。

## 🔒 说明

- 大模型 API Key 通过环境变量注入，**不入库、不入仓**。
- 课程项目为简化采用请求头 `X-User-Id` 传递用户身份、口令明文存储；生产环境应改用 JWT + BCrypt。

## 📄 License

本项目为课程设计作品，仅供学习参考。
