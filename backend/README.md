# 「随记」后端 (Spring Boot)

## 环境要求
- JDK 17+
- MySQL 8.x
- Claude API Key

## 运行步骤

1. **建库**：MySQL 中无需手动建库（连接串已带 `createDatabaseIfNotExist=true`），
   或手动执行 `CREATE DATABASE suiji DEFAULT CHARACTER SET utf8mb4;`
   表由 JPA 在首次启动时自动创建（`ddl-auto: update`）。

2. **改配置**：编辑 `src/main/resources/application.yml`，把 `spring.datasource.password`
   改成你的 MySQL 密码。

3. **设置大模型 API Key**（环境变量，勿写进代码）。本项目用 **OpenAI 兼容协议**，
   默认接通义千问，改 `application.yml` 的 `llm.base-url`/`llm.model` 即可切到豆包等：
   - 通义千问取 Key：登录 https://bailian.console.aliyun.com → API-KEY → 创建
   - 豆包取 Key：火山方舟 https://console.volcengine.com/ark → 创建推理接入点 + API Key，
     并把 `llm.model` 改成接入点 ID（ep-xxx）、`llm.base-url` 改成方舟地址（见 application.yml 注释）
   - 设置环境变量：
     - PowerShell：`$env:LLM_API_KEY="你的key"`
     - CMD：`set LLM_API_KEY=你的key`
     - 或在 IntelliJ 运行配置的 Environment variables 里加 `LLM_API_KEY=你的key`

4. **启动**：用 IntelliJ IDEA 打开本目录（识别 `pom.xml`），运行 `SuijiApplication`。
   （命令行需自备 Maven：`mvn spring-boot:run`）

服务默认在 `http://localhost:8081`。

## 接口速测

```bash
# 注册
curl -X POST http://localhost:8081/api/auth/register \
  -H "Content-Type: application/json" \
  -d "{\"username\":\"test\",\"password\":\"123\"}"

# 核心：自然语言解析（X-User-Id 用注册返回的 id）
curl -X POST http://localhost:8081/api/parse \
  -H "Content-Type: application/json" -H "X-User-Id: 1" \
  -d "{\"text\":\"中午吃了碗牛肉面25块，下午跑了3公里，晚上学了2小时英语\"}"

# 查记录
curl "http://localhost:8081/api/records" -H "X-User-Id: 1"

# 今日概览
curl "http://localhost:8081/api/stats/overview" -H "X-User-Id: 1"
```

## 已实现
- 用户注册/登录（简化版，明文密码 + id 作 token）
- `/api/parse` 调用大模型把一句话解析成多条结构化记录并入库 ★核心
- 记录 CRUD
- 今日概览统计

## 待扩展
- 月度收支/分类占比、热量趋势等统计接口
- 口令 BCrypt 加密 + JWT 鉴权
- 健身/学习更细的统计
